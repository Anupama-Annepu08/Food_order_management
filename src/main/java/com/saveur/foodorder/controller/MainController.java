package com.saveur.foodorder.controller;

import com.saveur.foodorder.model.Order;
import com.saveur.foodorder.model.User;
import com.saveur.foodorder.service.MenuService;
import com.saveur.foodorder.service.OrderService;
import com.saveur.foodorder.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class MainController {

    @Autowired private UserService  userService;
    @Autowired private MenuService  menuService;
    @Autowired private OrderService orderService;

    @GetMapping({"/", "/home"})
    public String home(HttpSession session, Model model) {
        model.addAttribute("user", session.getAttribute("user"));
        return "home";
    }

    @GetMapping("/login")
    public String loginPage(HttpSession session, Model model,
                            @RequestParam(required = false) String error) {
        if (session.getAttribute("user") != null) return "redirect:/home";
        if (error != null) model.addAttribute("error", "Invalid email or password.");
        return "login";
    }

    @PostMapping("/login")
    public String loginSubmit(@RequestParam String username,
                              @RequestParam String password,
                              HttpSession session,
                              RedirectAttributes ra) {
        return userService.authenticate(username, password)
            .map(user -> {
                if (user.getRole() == User.Role.ADMIN) {
                    ra.addAttribute("error", "true");
                    return "redirect:/login";
                }
                session.setAttribute("user", user);
                return "redirect:/home";
            })
            .orElseGet(() -> {
                ra.addAttribute("error", "true");
                return "redirect:/login";
            });
    }

    @GetMapping("/register")
    public String registerPage(HttpSession session) {
        if (session.getAttribute("user") != null) return "redirect:/home";
        return "register";
    }

    @PostMapping("/register")
    public String registerSubmit(@RequestParam String firstName,
                                 @RequestParam String lastName,
                                 @RequestParam String email,
                                 @RequestParam(required = false) String phone,
                                 @RequestParam String password,
                                 @RequestParam String confirmPassword,
                                 HttpSession session, Model model) {
        if (!password.equals(confirmPassword)) {
            model.addAttribute("error", "Passwords do not match.");
            return "register";
        }
        try {
            User user = userService.register(firstName, lastName, email, phone, password);
            session.setAttribute("user", user);
            return "redirect:/home";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "register";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/home";
    }

    @GetMapping("/menu")
    public String menu(Model model, HttpSession session,
                       @RequestParam(defaultValue = "") String search) {
        var items = search.isEmpty() ? menuService.getAllAvailable() : menuService.search(search);
        model.addAttribute("menuItems", items);
        model.addAttribute("search", search);
        model.addAttribute("user", session.getAttribute("user"));
        return "menu";
    }

    @GetMapping("/cart")
    public String cart(HttpSession session, Model model) {
        model.addAttribute("user", session.getAttribute("user"));
        return "cart";
    }

    @PostMapping("/place-order")
    public String placeOrder(
            // FIX: Only accept id+qty from client — price/total are computed server-side
            @RequestParam(required = false) String cartData,
            @RequestParam(required = false) String orderType,
            @RequestParam(required = false) String notes,
            HttpSession session, RedirectAttributes ra) {

        User user = (User) session.getAttribute("user");
        if (user == null) return "redirect:/login";

        try {
            // FIX: No totalAmount param — server calculates it
            Order order = orderService.placeOrder(
                user,
                cartData != null ? cartData : "[]",
                orderType != null ? orderType : "dine",
                notes);
            ra.addFlashAttribute("successMsg", "Order #" + order.getId() + " placed!");
            return "redirect:/orders";
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", "Failed: " + e.getMessage());
            return "redirect:/cart";
        }
    }

    @GetMapping("/orders")
    public String orders(HttpSession session, Model model,
                         @RequestParam(defaultValue = "ALL") String status) {
        User user = (User) session.getAttribute("user");
        if (user == null) return "redirect:/login";
        List<Order> orders = status.equals("ALL")
            ? orderService.getOrdersByUser(user)
            : orderService.getOrdersByUserAndStatus(user, status);
        model.addAttribute("orders", orders);
        model.addAttribute("statusFilter", status);
        model.addAttribute("user", user);
        return "orders";
    }

    @PostMapping("/orders/{id}/cancel")
    public String cancelOrder(@PathVariable Long id, HttpSession session, RedirectAttributes ra) {
        User user = (User) session.getAttribute("user");
        if (user == null) return "redirect:/login";
        try {
            orderService.cancelOrder(id, user);
            ra.addFlashAttribute("successMsg", "Order #" + id + " cancelled.");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/orders";
    }
}
