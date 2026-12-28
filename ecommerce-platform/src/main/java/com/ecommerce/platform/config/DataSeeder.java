package com.ecommerce.platform.config;

import com.ecommerce.platform.entity.Category;
import com.ecommerce.platform.entity.Product;
import com.ecommerce.platform.entity.Role;
import com.ecommerce.platform.entity.User;
import com.ecommerce.platform.repository.CategoryRepository;
import com.ecommerce.platform.repository.ProductRepository;
import com.ecommerce.platform.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/** Creates a default admin and some demo catalogue data on first start. */
@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository, CategoryRepository categoryRepository,
                      ProductRepository productRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (!userRepository.existsByEmail("admin@shop.com")) {
            userRepository.save(new User("Admin", "admin@shop.com",
                    passwordEncoder.encode("Admin@123"), Role.ADMIN));
        }

        if (categoryRepository.count() == 0) {
            Category electronics = categoryRepository.save(new Category("Electronics", "Gadgets and accessories"));
            Category books = categoryRepository.save(new Category("Books", "Textbooks and novels"));
            Category clothing = categoryRepository.save(new Category("Clothing", "Everyday wear"));

            productRepository.save(new Product("Wireless Mouse", "2.4 GHz wireless optical mouse",
                    new BigDecimal("799.00"), 50, electronics));
            productRepository.save(new Product("Mechanical Keyboard", "Blue-switch mechanical keyboard",
                    new BigDecimal("2499.00"), 25, electronics));
            productRepository.save(new Product("Java: The Complete Reference", "Herbert Schildt",
                    new BigDecimal("899.00"), 40, books));
            productRepository.save(new Product("Cotton T-Shirt", "100% cotton, regular fit",
                    new BigDecimal("499.00"), 100, clothing));
        }
    }
}
