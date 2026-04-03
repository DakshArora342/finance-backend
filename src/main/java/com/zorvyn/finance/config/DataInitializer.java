package com.zorvyn.finance.config;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.zorvyn.finance.entity.FinancialRecord;
import com.zorvyn.finance.entity.User;
import com.zorvyn.finance.enums.Category;
import com.zorvyn.finance.enums.Role;
import com.zorvyn.finance.enums.TransactionType;
import com.zorvyn.finance.enums.UserStatus;
import com.zorvyn.finance.repository.FinancialRecordRepository;
import com.zorvyn.finance.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final FinancialRecordRepository recordRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Create users with different roles
        User admin = User.builder()
                .email("admin@finance.com")
                .password(passwordEncoder.encode("admin123"))
                .fullName("Admin User")
                .role(Role.ADMIN)
                .status(UserStatus.ACTIVE)
                .build();

        User analyst = User.builder()
                .email("analyst@finance.com")
                .password(passwordEncoder.encode("analyst123"))
                .fullName("Analyst User")
                .role(Role.ANALYST)
                .status(UserStatus.ACTIVE)
                .build();

        User viewer = User.builder()
                .email("viewer@finance.com")
                .password(passwordEncoder.encode("viewer123"))
                .fullName("Viewer User")
                .role(Role.VIEWER)
                .status(UserStatus.ACTIVE)
                .build();

        List<User> users = Arrays.asList(admin, analyst, viewer);
        userRepository.saveAll(users);

        // Create sample financial records
        List<FinancialRecord> records = Arrays.asList(
                // Income records
                FinancialRecord.builder()
                        .amount(new BigDecimal("5000.00"))
                        .type(TransactionType.INCOME)
                        .category(Category.SALARY)
                        .date(LocalDate.now().minusDays(5))
                        .description("Monthly salary")
                        .notes("January salary payment")
                        .createdBy(admin)
                        .build(),

                FinancialRecord.builder()
                        .amount(new BigDecimal("1500.00"))
                        .type(TransactionType.INCOME)
                        .category(Category.FREELANCE)
                        .date(LocalDate.now().minusDays(10))
                        .description("Freelance project payment")
                        .notes("Web development project")
                        .createdBy(admin)
                        .build(),

                FinancialRecord.builder()
                        .amount(new BigDecimal("500.00"))
                        .type(TransactionType.INCOME)
                        .category(Category.INVESTMENT)
                        .date(LocalDate.now().minusDays(15))
                        .description("Stock dividend")
                        .notes("Quarterly dividend payment")
                        .createdBy(admin)
                        .build(),

                // Expense records
                FinancialRecord.builder()
                        .amount(new BigDecimal("1200.00"))
                        .type(TransactionType.EXPENSE)
                        .category(Category.RENT)
                        .date(LocalDate.now().minusDays(2))
                        .description("Monthly rent")
                        .notes("January rent payment")
                        .createdBy(admin)
                        .build(),

                FinancialRecord.builder()
                        .amount(new BigDecimal("300.00"))
                        .type(TransactionType.EXPENSE)
                        .category(Category.GROCERIES)
                        .date(LocalDate.now().minusDays(3))
                        .description("Weekly groceries")
                        .notes("Supermarket shopping")
                        .createdBy(admin)
                        .build(),

                FinancialRecord.builder()
                        .amount(new BigDecimal("150.00"))
                        .type(TransactionType.EXPENSE)
                        .category(Category.UTILITIES)
                        .date(LocalDate.now().minusDays(7))
                        .description("Electricity bill")
                        .notes("Monthly electricity payment")
                        .createdBy(admin)
                        .build(),

                FinancialRecord.builder()
                        .amount(new BigDecimal("100.00"))
                        .type(TransactionType.EXPENSE)
                        .category(Category.TRANSPORTATION)
                        .date(LocalDate.now().minusDays(4))
                        .description("Fuel expenses")
                        .notes("Monthly fuel cost")
                        .createdBy(admin)
                        .build(),

                FinancialRecord.builder()
                        .amount(new BigDecimal("200.00"))
                        .type(TransactionType.EXPENSE)
                        .category(Category.ENTERTAINMENT)
                        .date(LocalDate.now().minusDays(6))
                        .description("Movie and dinner")
                        .notes("Weekend entertainment")
                        .createdBy(admin)
                        .build(),

                FinancialRecord.builder()
                        .amount(new BigDecimal("400.00"))
                        .type(TransactionType.EXPENSE)
                        .category(Category.HEALTHCARE)
                        .date(LocalDate.now().minusDays(12))
                        .description("Medical checkup")
                        .notes("Annual health checkup")
                        .createdBy(admin)
                        .build(),

                FinancialRecord.builder()
                        .amount(new BigDecimal("250.00"))
                        .type(TransactionType.EXPENSE)
                        .category(Category.SHOPPING)
                        .date(LocalDate.now().minusDays(8))
                        .description("Clothing purchase")
                        .notes("New clothes shopping")
                        .createdBy(admin)
                        .build()
        );

        recordRepository.saveAll(records);

        log.info("\n========================================");
        log.info("✓ Database initialized with sample data");
        log.info("========================================");
        log.info("\nTest User Credentials:");
        log.info("---------------------");
        log.info("Admin:   admin@finance.com / admin123");
        log.info("Analyst: analyst@finance.com / analyst123");
        log.info("Viewer:  viewer@finance.com / viewer123");
        log.info("\nAccess Swagger UI: http://localhost:8080/swagger-ui.html");
        log.info("========================================\n");

    }
}
