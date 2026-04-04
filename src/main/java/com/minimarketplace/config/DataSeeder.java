package com.minimarketplace.config;

import com.minimarketplace.entity.Category;
import com.minimarketplace.entity.Product;
import com.minimarketplace.entity.Role;
import com.minimarketplace.entity.User;
import com.minimarketplace.enums.RoleName;
import com.minimarketplace.repository.CategoryRepository;
import com.minimarketplace.repository.ProductRepository;
import com.minimarketplace.repository.RoleRepository;
import com.minimarketplace.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Arrays;

/**
 * Data seeder to initialize database with roles and sample users.
 * Runs on application startup.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
        @Transactional
    public void run(String... args) {
        log.info("Starting data seeding...");

        // Seed roles
        seedRoles();

        // Seed sample users
        seedUsers();

        // Seed categories
        seedCategories();

        // Seed sample products
        seedProducts();

        log.info("Data seeding completed.");
    }

    private void seedRoles() {
        if (roleRepository.count() == 0) {
            log.info("Seeding roles...");

            Role adminRole = new Role(RoleName.ADMIN);
            Role sellerRole = new Role(RoleName.SELLER);
            Role buyerRole = new Role(RoleName.BUYER);

            roleRepository.saveAll(Arrays.asList(adminRole, sellerRole, buyerRole));
            log.info("Roles seeded successfully.");
        } else {
            log.info("Roles already exist, skipping seeding.");
        }
    }

    private void seedUsers() {
        if (userRepository.count() == 0) {
            log.info("Seeding sample users...");

            Role adminRole = roleRepository.findByName(RoleName.ADMIN)
                    .orElseThrow(() -> new RuntimeException("Admin role not found"));
            Role sellerRole = roleRepository.findByName(RoleName.SELLER)
                    .orElseThrow(() -> new RuntimeException("Seller role not found"));
            Role buyerRole = roleRepository.findByName(RoleName.BUYER)
                    .orElseThrow(() -> new RuntimeException("Buyer role not found"));

            // Create admin user
            User admin = User.builder()
                    .fullName("Admin User")
                    .email("admin@minimarketplace.com")
                    .password(passwordEncoder.encode("admin123"))
                    .enabled(true)
                    .build();
            admin.addRole(adminRole);
            userRepository.save(admin);

            // Create seller user
            User seller1 = User.builder()
                    .fullName("John Seller")
                    .email("seller@minimarketplace.com")
                    .password(passwordEncoder.encode("seller123"))
                    .enabled(true)
                    .build();
            seller1.addRole(sellerRole);
            userRepository.save(seller1);

            // Create another seller
            User seller2 = User.builder()
                    .fullName("Jane Merchant")
                    .email("jane.merchant@minimarketplace.com")
                    .password(passwordEncoder.encode("seller123"))
                    .enabled(true)
                    .build();
            seller2.addRole(sellerRole);
            userRepository.save(seller2);

            // Create buyer user
            User buyer1 = User.builder()
                    .fullName("Alice Buyer")
                    .email("buyer@minimarketplace.com")
                    .password(passwordEncoder.encode("buyer123"))
                    .enabled(true)
                    .build();
            buyer1.addRole(buyerRole);
            userRepository.save(buyer1);

            // Create another buyer
            User buyer2 = User.builder()
                    .fullName("Bob Customer")
                    .email("bob.customer@minimarketplace.com")
                    .password(passwordEncoder.encode("buyer123"))
                    .enabled(true)
                    .build();
            buyer2.addRole(buyerRole);
            userRepository.save(buyer2);

            log.info("Sample users seeded successfully.");
            log.info("Admin: admin@minimarketplace.com / admin123");
            log.info("Seller: seller@minimarketplace.com / seller123");
            log.info("Buyer: buyer@minimarketplace.com / buyer123");
        } else {
            log.info("Users already exist, skipping seeding.");
        }
    }

    private void seedCategories() {
        if (categoryRepository.count() == 0) {
            log.info("Seeding categories...");

            Category electronics = Category.builder()
                    .name("Electronics")
                    .description("Electronic devices and gadgets")
                    .build();

            Category books = Category.builder()
                    .name("Books")
                    .description("Books of all genres")
                    .build();

            Category clothing = Category.builder()
                    .name("Clothing")
                    .description("Apparel and fashion items")
                    .build();

            categoryRepository.saveAll(Arrays.asList(electronics, books, clothing));
            log.info("Categories seeded successfully.");
        } else {
            log.info("Categories already exist, skipping seeding.");
        }
    }

    private void seedProducts() {
        if (productRepository.count() == 0) {
            log.info("Seeding sample products...");

            User seller = userRepository.findByEmail("seller@minimarketplace.com")
                    .orElseThrow(() -> new RuntimeException("Seller not found"));

            Category electronics = categoryRepository.findByName("Electronics")
                    .orElseThrow(() -> new RuntimeException("Electronics category not found"));

            Category books = categoryRepository.findByName("Books")
                    .orElseThrow(() -> new RuntimeException("Books category not found"));

            Product laptop = Product.builder()
                    .name("Dell Laptop")
                    .description("High-performance laptop for professionals")
                    .price(new BigDecimal("999.99"))
                    .stockQuantity(10)
                    .active(true)
                    .seller(seller)
                    .category(electronics)
                    .build();

            Product phone = Product.builder()
                    .name("Samsung Smartphone")
                    .description("Latest Android smartphone with great features")
                    .price(new BigDecimal("699.99"))
                    .stockQuantity(25)
                    .active(true)
                    .seller(seller)
                    .category(electronics)
                    .build();

            Product book = Product.builder()
                    .name("Spring Boot in Action")
                    .description("Comprehensive guide to Spring Boot development")
                    .price(new BigDecimal("45.99"))
                    .stockQuantity(50)
                    .active(true)
                    .seller(seller)
                    .category(books)
                    .build();

            productRepository.saveAll(Arrays.asList(laptop, phone, book));
            log.info("Sample products seeded successfully.");
        } else {
            log.info("Products already exist, skipping seeding.");
        }
    }
}
