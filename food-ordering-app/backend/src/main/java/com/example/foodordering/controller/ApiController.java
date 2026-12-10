package com.example.foodordering.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.foodordering.model.FoodOrder;
import com.example.foodordering.model.OrderItem;
import com.example.foodordering.model.Product;
import com.example.foodordering.model.User;
import com.example.foodordering.repository.FoodOrderRepository;
import com.example.foodordering.repository.ProductRepository;
import com.example.foodordering.repository.UserRepository;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class ApiController {

    private final UserRepository users;
    private final ProductRepository products;
    private final FoodOrderRepository orders;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public ApiController(UserRepository users, ProductRepository products, FoodOrderRepository orders) {
        this.users = users;
        this.products = products;
        this.orders = orders;
    }

    private User current(HttpSession session) {
        return (User) session.getAttribute("loggedUser");
    }

    private boolean isAdmin(HttpSession session) {
        User u = current(session);
        return u != null && "ADMIN".equals(u.getRole());
    }

    private Map<String, Object> userDto(User u) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", u.getId());
        m.put("name", u.getName());
        m.put("email", u.getEmail());
        m.put("phone", u.getPhone());
        m.put("role", u.getRole());
        return m;
    }

    private Map<String, Object> productDto(Product p) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", p.getId());
        m.put("name", p.getName());
        m.put("type", p.getType());
        m.put("cost", p.getCost());
        m.put("description", p.getDescription());
        return m;
    }

    private Map<String, Object> orderDto(FoodOrder o) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", o.getId());
        m.put("orderedAt", o.getOrderedAt());
        m.put("total", o.getTotal());
        m.put("status", o.getStatus());
        m.put("customer", userDto(o.getCustomer()));
        m.put("items", o.getItems().stream().map(i -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", i.getId());
            item.put("productName", i.getProductName());
            item.put("quantity", i.getQuantity());
            item.put("unitPrice", i.getUnitPrice());
            item.put("lineTotal", i.getLineTotal());
            return item;
        }).collect(Collectors.toList()));
        return m;
    }

    private ResponseEntity<Map<String, Object>> error(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.of("message", message));
    }

    @GetMapping("/auth/me")
    public ResponseEntity<?> me(HttpSession session) {
        User u = current(session);
        return u == null ? error(HttpStatus.UNAUTHORIZED, "Please sign in.") : ResponseEntity.ok(userDto(u));
    }

    @PostMapping("/auth/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> body) {
        String name = body.getOrDefault("name", "").trim(), email = body.getOrDefault("email", "").trim().toLowerCase();
        String password = body.getOrDefault("password", ""), phone = body.getOrDefault("phone", "");
        if (name.isBlank() || email.isBlank() || password.length() < 6) {
            return error(HttpStatus.BAD_REQUEST, "Enter your name, email and a password of at least 6 characters.");
        }
        if (users.findByEmail(email).isPresent()) {
            return error(HttpStatus.CONFLICT, "That email is already registered.");
        }
        User u = new User(name, email, encoder.encode(password), phone, "CUSTOMER");
        users.save(u);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message", "Account created. Please sign in."));
    }

    @PostMapping("/auth/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body, HttpSession session) {
        String email = body.getOrDefault("email", "").trim().toLowerCase();
        String password = body.getOrDefault("password", "");
        User u = users.findByEmail(email).orElse(null);
        if (u == null || !encoder.matches(password, u.getPassword())) {
            return error(HttpStatus.UNAUTHORIZED, "Incorrect email or password.");
        }
        session.setAttribute("loggedUser", u);
        return ResponseEntity.ok(userDto(u));
    }

    @PostMapping("/auth/logout")
    public ResponseEntity<?> logout(HttpSession session) {
        session.invalidate();
        return ResponseEntity.ok(Map.of("message", "Signed out."));
    }

    @GetMapping("/products")
    public List<Map<String, Object>> getProducts() {
        return products.findAll().stream().map(this::productDto).collect(Collectors.toList());
    }

    @PostMapping("/orders")
    @Transactional
    public ResponseEntity<?> placeOrder(@RequestBody Map<String, Object> body, HttpSession session) {
        User u = current(session);
        if (u == null || "ADMIN".equals(u.getRole())) {
            return error(HttpStatus.UNAUTHORIZED, "Please sign in as a customer.");
        }

        try {
            // New cart format: { "items": [ {"productId": 1, "quantity": 2}, ... ] }
            // Legacy single-item format is also accepted for backward compatibility.
            List<Map<String, Object>> requestedItems = new ArrayList<>();
            Object rawItems = body.get("items");
            if (rawItems instanceof List<?>) {
                for (Object raw : (List<?>) rawItems) {
                    if (!(raw instanceof Map<?, ?>)) {
                        return error(HttpStatus.BAD_REQUEST, "Invalid cart item.");
                    }
                    Map<?, ?> item = (Map<?, ?>) raw;
                    Map<String, Object> normalized = new HashMap<>();
                    normalized.put("productId", item.get("productId"));
                    normalized.put("quantity", item.get("quantity"));
                    requestedItems.add(normalized);
                }
            } else if (body.containsKey("productId")) {
                requestedItems.add(body);
            }

            if (requestedItems.isEmpty()) {
                return error(HttpStatus.BAD_REQUEST, "Your cart is empty.");
            }

            FoodOrder order = new FoodOrder();
            order.setCustomer(u);
            double total = 0.0;

            for (Map<String, Object> requested : requestedItems) {
                Long productId = Long.valueOf(String.valueOf(requested.get("productId")));
                int quantity = Integer.parseInt(String.valueOf(requested.get("quantity")));

                if (quantity < 1 || quantity > 50) {
                    return error(HttpStatus.BAD_REQUEST, "Each item quantity must be between 1 and 50.");
                }

                Product product = products.findById(productId).orElse(null);
                if (product == null) {
                    return error(HttpStatus.NOT_FOUND, "One of the food items in your cart no longer exists.");
                }

                OrderItem item = new OrderItem();
                item.setProductName(product.getName());
                item.setQuantity(quantity);
                item.setUnitPrice(product.getCost());
                item.setLineTotal(product.getCost() * quantity);
                item.setFoodOrder(order);
                order.getItems().add(item);
                total += item.getLineTotal();
            }

            order.setTotal(total);
            FoodOrder saved = orders.save(order);
            return ResponseEntity.status(HttpStatus.CREATED).body(orderDto(saved));
        } catch (NumberFormatException ex) {
            return error(HttpStatus.BAD_REQUEST, "Invalid product or quantity in cart.");
        } catch (Exception ex) {
            return error(HttpStatus.BAD_REQUEST, "Unable to place your order. Please check your cart and try again.");
        }
    }

    @GetMapping("/orders/mine")
    public ResponseEntity<?> myOrders(HttpSession session) {
        User u = current(session);
        if (u == null) {
            return error(HttpStatus.UNAUTHORIZED, "Please sign in.");
        }
        return ResponseEntity.ok(orders.findByCustomerIdOrderByOrderedAtDesc(u.getId()).stream().map(this::orderDto).collect(Collectors.toList()));
    }

    @GetMapping("/orders/{id}")
    public ResponseEntity<?> getOrder(@PathVariable Long id, HttpSession session) {
        User u = current(session);
        if (u == null) {
            return error(HttpStatus.UNAUTHORIZED, "Please sign in.");
        }
        FoodOrder o = orders.findById(id).orElse(null);
        if (o == null) {
            return error(HttpStatus.NOT_FOUND, "Order not found.");
        }
        if (!"ADMIN".equals(u.getRole()) && !o.getCustomer().getId().equals(u.getId())) {
            return error(HttpStatus.FORBIDDEN, "You cannot view this order.");
        }
        return ResponseEntity.ok(orderDto(o));
    }

    @GetMapping("/admin/dashboard")
    public ResponseEntity<?> dashboard(HttpSession session) {
        if (!isAdmin(session)) {
            return error(HttpStatus.FORBIDDEN, "Admin access required.");
        }
        List<User> allUsers = users.findAll();
        List<FoodOrder> allOrders = orders.findAllByOrderByOrderedAtDesc();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("products", products.findAll().stream().map(this::productDto).collect(Collectors.toList()));
        result.put("users", allUsers.stream().filter(u -> "CUSTOMER".equals(u.getRole())).map(this::userDto).collect(Collectors.toList()));
        result.put("orders", allOrders.stream().map(this::orderDto).collect(Collectors.toList()));
        return ResponseEntity.ok(result);
    }

    @PostMapping("/admin/products")
    public ResponseEntity<?> createProduct(@RequestBody Map<String, Object> body, HttpSession session) {
        if (!isAdmin(session)) {
            return error(HttpStatus.FORBIDDEN, "Admin access required.");
        }
        Product p = new Product();
        applyProduct(p, body);
        products.save(p);
        return ResponseEntity.status(HttpStatus.CREATED).body(productDto(p));
    }

    @PutMapping("/admin/products/{id}")
    public ResponseEntity<?> updateProduct(@PathVariable Long id, @RequestBody Map<String, Object> body, HttpSession session) {
        if (!isAdmin(session)) {
            return error(HttpStatus.FORBIDDEN, "Admin access required.");
        }
        Product p = products.findById(id).orElse(null);
        if (p == null) {
            return error(HttpStatus.NOT_FOUND, "Food item not found.");
        }
        applyProduct(p, body);
        products.save(p);
        return ResponseEntity.ok(productDto(p));
    }

    private void applyProduct(Product p, Map<String, Object> body) {
        p.setName(String.valueOf(body.getOrDefault("name", "")).trim());
        p.setType(String.valueOf(body.getOrDefault("type", "")).trim());
        p.setDescription(String.valueOf(body.getOrDefault("description", "")));
        p.setCost(Double.parseDouble(String.valueOf(body.getOrDefault("cost", "0"))));
        if (p.getName() == null || p.getName().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Product name is required"
            );
        }

        if (p.getType() == null || p.getType().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Product category is required"
            );
        }

        if (!Double.isFinite(p.getCost()) || p.getCost() < 1) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Price must be at least 1"
            );
        }
    }

    @DeleteMapping("/admin/products/{id}")
    public ResponseEntity<?> deleteProduct(@PathVariable Long id, HttpSession session) {
        if (!isAdmin(session)) {
            return error(HttpStatus.FORBIDDEN, "Admin access required.");
        }
        if (!products.existsById(id)) {
            return error(HttpStatus.NOT_FOUND, "Food item not found.");
        }
        products.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/admin/orders/{id}/status")
    public ResponseEntity<?> updateOrderStatus(@PathVariable Long id, @RequestBody Map<String, String> body, HttpSession session) {
        if (!isAdmin(session)) {
            return error(HttpStatus.FORBIDDEN, "Admin access required.");
        }
        FoodOrder o = orders.findById(id).orElse(null);
        if (o == null) {
            return error(HttpStatus.NOT_FOUND, "Order not found.");
        }
        String status = body.getOrDefault("status", "");
        if (!List.of("PLACED", "PREPARING", "COMPLETED", "CANCELLED").contains(status)) {
            return error(HttpStatus.BAD_REQUEST, "Invalid order status.");
        }
        o.setStatus(status);
        orders.save(o);
        return ResponseEntity.ok(orderDto(o));
    }
}
