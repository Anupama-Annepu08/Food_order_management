package com.saveur.foodorder.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.saveur.foodorder.model.MenuItem;
import com.saveur.foodorder.model.Order;
import com.saveur.foodorder.model.OrderItem;
import com.saveur.foodorder.model.User;
import com.saveur.foodorder.repository.MenuItemRepository;
import com.saveur.foodorder.repository.OrderRepository;
import com.saveur.foodorder.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    @Autowired private OrderRepository    orderRepo;
    @Autowired private MenuItemRepository menuRepo;
    @Autowired private UserRepository     userRepo;

    private final ObjectMapper mapper = new ObjectMapper();

    /**
     * FIX: totalAmount is now computed SERVER-SIDE by looking up real prices from the DB.
     * The client only sends item IDs + quantities; prices are never trusted from the client.
     */
    public Order placeOrder(User user, String cartJson, String orderType,
                            String notes) {
        // FIX: Always reload user from DB — never trust session-cached entity for security
        User freshUser = userRepo.findById(user.getId())
            .orElseThrow(() -> new IllegalArgumentException("User session invalid. Please log in again."));

        List<OrderItem> items = parseAndPriceCartJson(cartJson);

        if (items.isEmpty()) {
            throw new IllegalArgumentException("Cart is empty or contains invalid items.");
        }

        // FIX: Calculate total server-side from actual DB prices
        double serverTotal = items.stream()
            .mapToDouble(i -> i.getPrice() * i.getQuantity())
            .sum();
        // Add GST (5%) and delivery fee if applicable
        double deliveryFee = "delivery".equalsIgnoreCase(orderType) ? 40.0 : 0.0;
        double gst = Math.round(serverTotal * 0.05 * 100.0) / 100.0;
        double totalAmount = serverTotal + gst + deliveryFee;

        Order order = new Order();
        order.setUser(freshUser);
        order.setOrderType(orderType != null ? orderType.toUpperCase() : "DINE_IN");
        order.setTotalAmount(totalAmount);
        order.setNotes(notes);
        order.setStatus(Order.Status.PENDING);
        order.setItems(items);
        items.forEach(i -> i.setOrder(order));

        return orderRepo.save(order);
    }

    /**
     * FIX: Parses cart JSON (only IDs + qty from client), looks up real prices from DB.
     * Throws IllegalArgumentException if JSON is malformed or items are not found.
     */
    private List<OrderItem> parseAndPriceCartJson(String cartJson) {
        List<OrderItem> items = new ArrayList<>();
        try {
            List<Map<String, Object>> cartList = mapper.readValue(
                cartJson, new TypeReference<List<Map<String, Object>>>() {});

            for (Map<String, Object> entry : cartList) {
                Number idNum = (Number) entry.get("id");
                Number qtyNum = (Number) entry.getOrDefault("qty", 1);

                if (idNum == null) continue;

                Long menuItemId = idNum.longValue();
                int qty = Math.max(1, qtyNum.intValue());

                // FIX: Look up real price from DB — client-submitted price is ignored
                Optional<MenuItem> menuItem = menuRepo.findById(menuItemId);
                if (menuItem.isEmpty() || !menuItem.get().isAvailable()) {
                    log.warn("Cart contained unavailable/unknown item id={}", menuItemId);
                    continue;
                }

                MenuItem m = menuItem.get();
                OrderItem item = new OrderItem();
                item.setName(m.getName());
                item.setCategory(m.getCategory());
                item.setPrice(m.getPrice());  // always DB price
                item.setQuantity(qty);
                items.add(item);
            }
        } catch (Exception e) {
            // FIX: Log the error properly and throw — don't silently return empty list
            log.error("Failed to parse cart JSON: {}", e.getMessage());
            throw new IllegalArgumentException("Invalid cart data. Please refresh and try again.");
        }
        return items;
    }

    public List<Order> getOrdersByUser(User user) {
        return orderRepo.findByUserOrderByCreatedAtDesc(user);
    }

    public List<Order> getOrdersByUserAndStatus(User user, String status) {
        try {
            Order.Status s = Order.Status.valueOf(status.toUpperCase());
            return orderRepo.findByUserAndStatusOrderByCreatedAtDesc(user, s);
        } catch (IllegalArgumentException e) {
            return orderRepo.findByUserOrderByCreatedAtDesc(user);
        }
    }

    public List<Order> getAllOrders() {
        return orderRepo.findAllByOrderByCreatedAtDesc();
    }

    public Page<Order> getOrdersPage(String search, String status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        boolean hasSearch = search != null && !search.trim().isEmpty();
        boolean hasStatus = status != null && !status.trim().isEmpty() && !status.equals("ALL");

        if (hasSearch && hasStatus) {
            try {
                Order.Status s = Order.Status.valueOf(status.toUpperCase());
                return orderRepo.searchByCustomerAndStatus(search.trim(), s, pageable);
            } catch (IllegalArgumentException e) {
                return orderRepo.searchByCustomer(search.trim(), pageable);
            }
        } else if (hasSearch) {
            return orderRepo.searchByCustomer(search.trim(), pageable);
        } else if (hasStatus) {
            try {
                Order.Status s = Order.Status.valueOf(status.toUpperCase());
                return orderRepo.findByStatusOrderByCreatedAtDesc(s, pageable);
            } catch (IllegalArgumentException e) {
                return orderRepo.findAllByOrderByCreatedAtDesc(pageable);
            }
        } else {
            return orderRepo.findAllByOrderByCreatedAtDesc(pageable);
        }
    }

    public Optional<Order> getById(Long id) { return orderRepo.findById(id); }

    public Order updateStatus(Long orderId, String statusStr) {
        Order order = orderRepo.findById(orderId)
            .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));
        try {
            order.setStatus(Order.Status.valueOf(statusStr.toUpperCase()));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid status: " + statusStr);
        }
        return orderRepo.save(order);
    }

    public Order cancelOrder(Long orderId, User user) {
        Order order = orderRepo.findById(orderId)
            .orElseThrow(() -> new IllegalArgumentException("Order not found"));

        // FIX: Always reload user from DB to avoid stale session entity
        User freshUser = userRepo.findById(user.getId())
            .orElseThrow(() -> new IllegalArgumentException("User session invalid."));

        if (!order.getUser().getId().equals(freshUser.getId())) {
            throw new IllegalArgumentException("Not your order");
        }
        if (order.getStatus() != Order.Status.PENDING) {
            throw new IllegalStateException("Only PENDING orders can be cancelled");
        }
        order.setStatus(Order.Status.CANCELLED);
        return orderRepo.save(order);
    }

    public long countPending() { return orderRepo.countByStatus(Order.Status.PENDING); }
    public long countByStatus(Order.Status status) { return orderRepo.countByStatus(status); }

    // FIX: Return primitive double with safe default — no null risk
    public double todayRevenue() {
        LocalDateTime start = LocalDate.now().atStartOfDay();
        Double rev = orderRepo.getTodayRevenue(start, start.plusDays(1));
        return rev != null ? rev : 0.0;
    }

    public List<Map<String, Object>> getMostSoldItems(int limit) {
        List<Object[]> raw = orderRepo.findMostSoldItems(PageRequest.of(0, limit));
        List<Map<String, Object>> result = new ArrayList<>();
        for (Object[] row : raw) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("name",  row[0]);
            m.put("total", row[1]);
            result.add(m);
        }
        return result;
    }
}
