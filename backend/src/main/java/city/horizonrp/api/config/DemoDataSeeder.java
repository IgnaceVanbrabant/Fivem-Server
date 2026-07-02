package city.horizonrp.api.config;

import city.horizonrp.api.domain.Role;
import city.horizonrp.api.domain.User;
import city.horizonrp.api.repository.RoleRepository;
import city.horizonrp.api.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * DEV/DEMO ONLY: seeds two accounts so the showcase can be clicked through
 * immediately. Only active under the "dev" profile — never in production.
 *
 *   user  demo_user  / DemoUser123!
 *   staff demo_staff / DemoStaff123!
 */
@Configuration
@Profile("dev")
public class DemoDataSeeder {

    private static final Logger log = LoggerFactory.getLogger(DemoDataSeeder.class);

    @Bean
    CommandLineRunner seedDemoAccounts(UserRepository users, RoleRepository roles, PasswordEncoder encoder) {
        return args -> {
            if (users.existsByUsernameIgnoreCase("demo_user")) {
                return;
            }
            Role userRole = roles.findByName(Role.USER).orElseThrow();
            Role staffRole = roles.findByName(Role.STAFF).orElseThrow();

            User user = new User();
            user.setUsername("demo_user");
            user.setEmail("demo.user@example.com");
            user.setPasswordHash(encoder.encode("DemoUser123!"));
            user.getRoles().add(userRole);
            users.save(user);

            User staff = new User();
            staff.setUsername("demo_staff");
            staff.setEmail("demo.staff@example.com");
            staff.setPasswordHash(encoder.encode("DemoStaff123!"));
            staff.getRoles().add(userRole);
            staff.getRoles().add(staffRole);
            users.save(staff);

            log.info("Seeded demo accounts demo_user / demo_staff (dev profile only)");
        };
    }
}
