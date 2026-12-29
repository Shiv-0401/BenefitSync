package com.benefitsync.api.config;

import com.benefitsync.api.model.AppUser;
import com.benefitsync.api.model.Employee;
import com.benefitsync.api.model.Role;
import com.benefitsync.api.repository.AppUserRepository;
import com.benefitsync.api.repository.EmployeeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

/**
 * Creates demo logins at startup, but only when DEMO_ADMIN_PASSWORD /
 * DEMO_EMPLOYEE_PASSWORD are set. Existing users are never changed.
 * Only usernames are logged, never passwords.
 */
@Component
public class DemoUserSeeder implements ApplicationRunner {
    static final int MIN_PASSWORD_LENGTH = 8;
    private static final Logger log = LoggerFactory.getLogger(DemoUserSeeder.class);

    private final AppUserRepository userRepository;
    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminPassword;
    private final String employeePassword;

    public DemoUserSeeder(AppUserRepository userRepository, EmployeeRepository employeeRepository,
                          PasswordEncoder passwordEncoder,
                          @Value("${benefitsync.demo.admin-password:}") String adminPassword,
                          @Value("${benefitsync.demo.employee-password:}") String employeePassword) {
        this.userRepository = userRepository;
        this.employeeRepository = employeeRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminPassword = adminPassword;
        this.employeePassword = employeePassword;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (usable(adminPassword, "DEMO_ADMIN_PASSWORD") && !userRepository.existsByUsername("admin")) {
            userRepository.save(new AppUser("admin", passwordEncoder.encode(adminPassword), Role.ADMIN, null));
            log.info("Created demo login: admin");
        }
        if (usable(employeePassword, "DEMO_EMPLOYEE_PASSWORD")) {
            String hash = passwordEncoder.encode(employeePassword);
            for (Employee employee : employeeRepository.findAll()) {
                String username = (employee.getFirstName() + "." + employee.getLastName()).toLowerCase(Locale.ROOT);
                if (!userRepository.existsByUsername(username) && !userRepository.existsByEmployeeId(employee.getId())) {
                    userRepository.save(new AppUser(username, hash, Role.EMPLOYEE, employee));
                    log.info("Created demo login: {}", username);
                }
            }
        }
    }

    private static boolean usable(String password, String variable) {
        if (password == null || password.isBlank()) {
            return false;
        }
        if (password.length() < MIN_PASSWORD_LENGTH) {
            log.warn("{} is shorter than {} characters; those demo logins were not created.", variable, MIN_PASSWORD_LENGTH);
            return false;
        }
        return true;
    }
}
