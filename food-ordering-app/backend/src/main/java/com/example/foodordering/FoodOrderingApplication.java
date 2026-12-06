package com.example.foodordering;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import com.example.foodordering.model.Product;
import com.example.foodordering.model.User;
import com.example.foodordering.repository.ProductRepository;
import com.example.foodordering.repository.UserRepository;

@SpringBootApplication
public class FoodOrderingApplication {

    public static void main(String[] args) {
        SpringApplication.run(FoodOrderingApplication.class, args);
    }

    @Bean
    CommandLineRunner seedData(UserRepository users, ProductRepository products) {
        return args -> {
            BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
            if (users.findByEmail("admin@food.com").isEmpty()) {
                User admin = new User();
                admin.setName("Administrator");
                admin.setEmail("admin@food.com");
                admin.setPassword(encoder.encode("admin123"));
                admin.setRole("ADMIN");
                users.save(admin);
            }
            if (products.count() == 0) {
                products.save(new Product("Veg Burger", "Fast Food", 99.0, "Fresh vegetable patty burger"));
                products.save(new Product("Paneer Pizza", "Pizza", 249.0, "Pizza topped with paneer and vegetables"));
                products.save(new Product("Masala Dosa", "South Indian", 89.0, "Crispy dosa with potato masala"));
                products.save(new Product("Veg Biryani", "Rice", 179.0, "Aromatic vegetable biryani"));
            }
        };
    }
}
