package com.example.foodordering.controller;

import com.example.foodordering.model.*;
import com.example.foodordering.repository.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.ArrayList;
import java.util.List;

@Controller
public class WebController {
    private final UserRepository users;
    private final ProductRepository products;
    private final FoodOrderRepository orders;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public WebController(UserRepository users, ProductRepository products, FoodOrderRepository orders) {
        this.users=users; this.products=products; this.orders=orders;
    }

    private User current(HttpSession session) { return (User) session.getAttribute("loggedUser"); }
    private boolean admin(HttpSession s) { return current(s)!=null && "ADMIN".equals(current(s).getRole()); }

    @GetMapping("/") public String home(HttpSession session, Model model) {
        model.addAttribute("loggedUser", current(session));
        return "index";
    }

    @GetMapping("/register") public String registerPage() { return "register"; }
    @PostMapping("/register") public String register(@RequestParam String name, @RequestParam String email,
            @RequestParam String password, @RequestParam(required=false) String phone, RedirectAttributes ra) {
        if (users.findByEmail(email).isPresent()) {
            ra.addFlashAttribute("error", "That email is already registered.");
            return "redirect:/register";
        }
        users.save(new User(name, email, encoder.encode(password), phone, "CUSTOMER"));
        ra.addFlashAttribute("success", "Registration successful. Please log in.");
        return "redirect:/login";
    }

    @GetMapping("/login") public String loginPage() { return "login"; }
    @PostMapping("/login") public String login(@RequestParam String email, @RequestParam String password,
            HttpSession session, RedirectAttributes ra) {
        User user = users.findByEmail(email).orElse(null);
        if (user == null || !encoder.matches(password, user.getPassword())) {
            ra.addFlashAttribute("error", "Invalid email or password.");
            return "redirect:/login";
        }
        session.setAttribute("loggedUser", user);
        return "redirect:" + ("ADMIN".equals(user.getRole()) ? "/admin" : "/menu");
    }

    @GetMapping("/logout") public String logout(HttpSession session) {
        session.invalidate(); return "redirect:/";
    }

    @GetMapping("/menu") public String menu(Model model, HttpSession session) {
        if (current(session)==null) return "redirect:/login";
        model.addAttribute("products", products.findAll());
        model.addAttribute("loggedUser", current(session));
        return "menu";
    }

    @PostMapping("/order") public String placeOrder(@RequestParam Long productId, @RequestParam int quantity,
            HttpSession session, RedirectAttributes ra) {
        User user=current(session);
        if (user==null || "ADMIN".equals(user.getRole())) return "redirect:/login";
        Product p=products.findById(productId).orElse(null);
        if (p==null || quantity<1 || quantity>50) {
            ra.addFlashAttribute("error", "Choose a valid product and quantity (1–50).");
            return "redirect:/menu";
        }
        FoodOrder order=new FoodOrder(); order.setCustomer(user);
        OrderItem item=new OrderItem(); item.setProductName(p.getName()); item.setQuantity(quantity);
        item.setUnitPrice(p.getCost()); item.setLineTotal(p.getCost()*quantity); item.setFoodOrder(order);
        order.getItems().add(item); order.setTotal(item.getLineTotal());
        orders.save(order);
        return "redirect:/orders/" + order.getId();
    }

    @GetMapping("/my-orders") public String myOrders(HttpSession session, Model model) {
        User user=current(session); if(user==null) return "redirect:/login";
        model.addAttribute("orders", orders.findByCustomerIdOrderByOrderedAtDesc(user.getId()));
        return "orders";
    }

    @GetMapping("/orders/{id}") public String bill(@PathVariable Long id, HttpSession session, Model model) {
        User user=current(session); if(user==null) return "redirect:/login";
        FoodOrder order=orders.findById(id).orElse(null);
        if(order==null || (!"ADMIN".equals(user.getRole()) && !order.getCustomer().getId().equals(user.getId())))
            return "redirect:/my-orders";
        model.addAttribute("order", order); return "bill";
    }

    @GetMapping("/admin") public String admin(Model model, HttpSession session) {
        if(!admin(session)) return "redirect:/login";
        model.addAttribute("products", products.findAll());
        model.addAttribute("users", users.findAll());
        model.addAttribute("orders", orders.findAllByOrderByOrderedAtDesc());
        return "admin";
    }

    @GetMapping("/admin/products/new") public String newProduct(HttpSession s) {
        return admin(s) ? "product-form" : "redirect:/login";
    }
    @PostMapping("/admin/products/save") public String saveProduct(@RequestParam(required=false) Long id,
            @RequestParam String name, @RequestParam String type, @RequestParam double cost,
            @RequestParam(required=false) String description, HttpSession s, RedirectAttributes ra) {
        if(!admin(s)) return "redirect:/login";
        Product p=(id==null) ? new Product() : products.findById(id).orElse(new Product());
        p.setName(name); p.setType(type); p.setCost(cost); p.setDescription(description);
        products.save(p); ra.addFlashAttribute("success", "Food item saved.");
        return "redirect:/admin";
    }
    @GetMapping("/admin/products/{id}/edit") public String editProduct(@PathVariable Long id, HttpSession s, Model m) {
        if(!admin(s)) return "redirect:/login";
        m.addAttribute("product", products.findById(id).orElseThrow()); return "product-form";
    }
    @PostMapping("/admin/products/{id}/delete") public String deleteProduct(@PathVariable Long id, HttpSession s) {
        if(!admin(s)) return "redirect:/login";
        products.deleteById(id); return "redirect:/admin";
    }
    @PostMapping("/admin/orders/{id}/status") public String updateStatus(@PathVariable Long id,
            @RequestParam String status, HttpSession s) {
        if(!admin(s)) return "redirect:/login";
        FoodOrder o=orders.findById(id).orElseThrow();
        if(List.of("PLACED","PREPARING","COMPLETED","CANCELLED").contains(status)) o.setStatus(status);
        orders.save(o); return "redirect:/admin";
    }
}
