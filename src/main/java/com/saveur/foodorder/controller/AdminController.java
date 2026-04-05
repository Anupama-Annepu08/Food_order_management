package com.saveur.foodorder.controller;
import java.util.List;

import com.saveur.foodorder.model.MenuItem;
import com.saveur.foodorder.model.Order;
import com.saveur.foodorder.model.User;
import com.saveur.foodorder.service.MenuService;
import com.saveur.foodorder.service.OrderService;
import com.saveur.foodorder.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired private OrderService orderService;
    @Autowired private MenuService  menuService;
    @Autowired private UserService  userService;

    @GetMapping("/login")
    public String adminLoginPage(HttpSession session,
                                 @RequestParam(required = false) String error,
                                 Model model) {
        if (isAdmin(session)) return "redirect:/admin/dashboard";
        if (error != null) model.addAttribute("error", "Invalid admin credentials.");
        return "admin/login";
    }

    @PostMapping("/login")
    public String adminLoginSubmit(@RequestParam String email,
                                   @RequestParam String password,
                                   HttpSession session,
                                   RedirectAttributes ra) {
        return userService.authenticate(email, password)
            .map(user -> {
                if (user.getRole() != User.Role.ADMIN) {
                    ra.addAttribute("error", "true");
                    return "redirect:/admin/login";
                }
                session.setAttribute("user", user);
                return "redirect:/admin/dashboard";
            })
            .orElseGet(() -> {
                ra.addAttribute("error", "true");
                return "redirect:/admin/login";
            });
    }

    @GetMapping("/logout")
    public String adminLogout(HttpSession session) {
        session.invalidate();
        return "redirect:/admin/login";
    }

    @GetMapping({"", "/dashboard"})
    public String dashboard(HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/admin/login";
        model.addAttribute("totalOrders",     orderService.getAllOrders().size());
        model.addAttribute("pendingOrders",   orderService.countPending());
        model.addAttribute("preparingOrders", orderService.countByStatus(Order.Status.PREPARING));
        model.addAttribute("deliveredOrders", orderService.countByStatus(Order.Status.DELIVERED));
        model.addAttribute("revenue",         formatRevenue(orderService.todayRevenue()));
        model.addAttribute("recentOrders",    orderService.getAllOrders().stream().limit(8).toList());
        model.addAttribute("mostSold",        orderService.getMostSoldItems(5));
        model.addAttribute("adminUser",       session.getAttribute("user"));
        return "admin/dashboard";
    }

    @GetMapping("/orders")
    public String allOrders(HttpSession session, Model model,
                            @RequestParam(defaultValue = "") String search,
                            @RequestParam(defaultValue = "ALL") String status,
                            @RequestParam(defaultValue = "0") int page) {
        if (!isAdmin(session)) return "redirect:/admin/login";
        Page<Order> ordersPage = orderService.getOrdersPage(search, status, page, 10);
        model.addAttribute("ordersPage", ordersPage);
        model.addAttribute("search",      search);
        model.addAttribute("status",      status);
        model.addAttribute("currentPage", page);
        model.addAttribute("adminUser",   session.getAttribute("user"));
        return "admin/orders";
    }

    @PostMapping("/orders/{id}/status")
    public String updateStatusForm(@PathVariable Long id,
                                   @RequestParam String status,
                                   HttpSession session,
                                   RedirectAttributes ra) {
        if (!isAdmin(session)) return "redirect:/admin/login";
        try {
            orderService.updateStatus(id, status);
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/orders";
    }

    @PostMapping("/orders/{id}/status/ajax")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> updateStatusAjax(@PathVariable Long id,
                                                                  @RequestParam String status,
                                                                  HttpSession session) {
        if (!isAdmin(session)) return ResponseEntity.status(403).body(Map.of("error", "Forbidden"));
        try {
            Order updated = orderService.updateStatus(id, status);
            return ResponseEntity.ok(Map.of("id", updated.getId(), "status", updated.getStatus().name()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/menu")
    public String menuManagement(HttpSession session, Model model,
                                 @RequestParam(defaultValue = "") String search,
                                 @RequestParam(defaultValue = "all") String cat) {
        if (!isAdmin(session)) return "redirect:/admin/login";

        List<MenuItem> items;
        String categoryParam = cat.equals("all") ? null : cat;
        if (!search.isEmpty()) {
            items = menuService.searchByNameAndCategory(search, categoryParam);
        } else if (categoryParam != null) {
            items = menuService.getAll().stream()
                .filter(i -> i.getCategory().equalsIgnoreCase(categoryParam)).toList();
        } else {
            items = menuService.getAll();
        }

        model.addAttribute("menuItems", items);
        model.addAttribute("search",    search);
        model.addAttribute("cat",       cat);
        model.addAttribute("newItem",   new MenuItem());
        model.addAttribute("adminUser", session.getAttribute("user"));
        return "admin/menu";
    }

    @PostMapping("/menu/add")
    public String addMenuItem(HttpSession session,
                              @RequestParam String name,
                              @RequestParam String description,
                              @RequestParam Double price,
                              @RequestParam String category,
                              @RequestParam String emoji,
                              @RequestParam(defaultValue = "false") boolean veg,
                              @RequestParam(defaultValue = "20") int prepTime,
                              RedirectAttributes ra) {
        if (!isAdmin(session)) return "redirect:/admin/login";
        try {
            MenuItem item = new MenuItem();
            item.setName(name);
            item.setDescription(description);
            item.setPrice(price);
            item.setCategory(category);
            item.setEmoji(emoji.isEmpty() ? "🍽️" : emoji);
            item.setVeg(veg);
            item.setPrepTime(prepTime);
            item.setRating(4.5);
            item.setReviews(0);
            item.setAvailable(true);
            String label = switch (category) {
                case "main" -> "Main Course";
                case "app"  -> "Appetizer";
                case "bev"  -> "Beverage";
                case "des"  -> "Dessert";
                default     -> "Other";
            };
            item.setCategoryLabel(label);
            item.setCategoryClass(category);
            menuService.save(item);
            ra.addFlashAttribute("success", "Item '" + name + "' added successfully!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Failed to add item: " + e.getMessage());
        }
        return "redirect:/admin/menu";
    }

    @GetMapping("/menu/{id}/edit")
    public String editMenuItemPage(HttpSession session, @PathVariable Long id, Model model) {
        if (!isAdmin(session)) return "redirect:/admin/login";
        MenuItem item = menuService.getById(id)
            .orElseThrow(() -> new IllegalArgumentException("Item not found"));
        model.addAttribute("editItem",  item);
        model.addAttribute("menuItems", menuService.getAll());
        model.addAttribute("adminUser", session.getAttribute("user"));
        return "admin/menu";
    }

    @PostMapping("/menu/{id}/edit")
    public String editMenuItem(HttpSession session, @PathVariable Long id,
                               @RequestParam String name,
                               @RequestParam String description,
                               @RequestParam Double price,
                               @RequestParam String category,
                               @RequestParam String emoji,
                               @RequestParam(defaultValue = "false") boolean veg,
                               @RequestParam(defaultValue = "20") int prepTime,
                               RedirectAttributes ra) {
        if (!isAdmin(session)) return "redirect:/admin/login";
        try {
            MenuItem item = menuService.getById(id)
                .orElseThrow(() -> new IllegalArgumentException("Item not found"));
            item.setName(name);
            item.setDescription(description);
            item.setPrice(price);
            item.setCategory(category);
            item.setEmoji(emoji.isEmpty() ? item.getEmoji() : emoji);
            item.setVeg(veg);
            item.setPrepTime(prepTime);
            String label = switch (category) {
                case "main" -> "Main Course";
                case "app"  -> "Appetizer";
                case "bev"  -> "Beverage";
                case "des"  -> "Dessert";
                default     -> "Other";
            };
            item.setCategoryLabel(label);
            item.setCategoryClass(category);
            menuService.save(item);
            ra.addFlashAttribute("success", "Item updated successfully!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Update failed: " + e.getMessage());
        }
        return "redirect:/admin/menu";
    }

    @PostMapping("/menu/{id}/toggle")
    public String toggleAvailabilityForm(@PathVariable Long id, HttpSession session) {
        if (!isAdmin(session)) return "redirect:/admin/login";
        try { menuService.toggleAvailability(id); } catch (Exception ignored) {}
        return "redirect:/admin/menu";
    }

    @PostMapping("/menu/{id}/toggle/ajax")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> toggleAvailabilityAjax(@PathVariable Long id,
                                                                        HttpSession session) {
        if (!isAdmin(session)) return ResponseEntity.status(403).body(Map.of("error", "Forbidden"));
        try {
            MenuItem item = menuService.toggleAvailability(id);
            return ResponseEntity.ok(Map.of("id", item.getId(), "available", item.isAvailable()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/menu/{id}/delete")
    public String deleteMenuItem(HttpSession session, @PathVariable Long id, RedirectAttributes ra) {
        if (!isAdmin(session)) return "redirect:/admin/login";
        try {
            menuService.delete(id);
            ra.addFlashAttribute("success", "Item deleted.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Delete failed: " + e.getMessage());
        }
        return "redirect:/admin/menu";
    }

    private boolean isAdmin(HttpSession session) {
        User user = (User) session.getAttribute("user");
        return user != null && user.getRole() == User.Role.ADMIN;
    }

    private String formatRevenue(double rev) {
        if (rev >= 100_000) return String.format("%.1fL", rev / 100_000);
        if (rev >= 1_000)   return String.format("%.1fK", rev / 1_000);
        return String.valueOf((int) rev);
    }
}