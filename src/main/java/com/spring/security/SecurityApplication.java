package com.spring.security;

import com.spring.security.model.User;
import com.spring.security.model.Role;
import com.spring.security.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
@RequiredArgsConstructor
public class SecurityApplication {

	private final UserService userService;

	public static void main(String[] args) {
		SpringApplication.run(SecurityApplication.class, args);
	}

	@Bean
	public CommandLineRunner initData() {
		return args -> {

			try {
				// Create default admin user if not exists
				if (!userService.existsByUsername("admin")) {
					User admin = new User();
					admin.setUsername("admin");
					admin.setEmail("admin@example.com");
					admin.setPassword("admin123");
					admin.setFirstName("System");
					admin.setLastName("Administrator");
					admin.setPhoneNumber("+1-555-0001");
					admin.setEnabled(true);
					admin.addRole(Role.ADMIN);
					admin.addRole(Role.USER);

					userService.createUser(admin);
				}

				// Create default regular user if not exists
				if (!userService.existsByUsername("user")) {
					User user = new User();
					user.setUsername("user");
					user.setEmail("user@example.com");
					user.setPassword("user123");
					user.setFirstName("Regular");
					user.setLastName("User");
					user.setPhoneNumber("+1-555-0002");
					user.setEnabled(true);
					user.addRole(Role.USER);

					userService.createUser(user);

				}

				// Create demo users for testing
				createDemoUsersIfNeeded();



			} catch (Exception e) {

			}
		};
	}

	private void createDemoUsersIfNeeded() {
		String[] firstNames = {"John", "Jane", "Bob", "Alice", "Charlie"};
		String[] lastNames = {"Doe", "Smith", "Johnson", "Williams", "Brown"};

		for (int i = 0; i < 5; i++) {
			String username = "demo" + (i + 1);
			if (!userService.existsByUsername(username)) {
				User demoUser = new User();
				demoUser.setUsername(username);
				demoUser.setEmail(username + "@example.com");
				demoUser.setPassword("demo123");
				demoUser.setFirstName(firstNames[i]);
				demoUser.setLastName(lastNames[i]);
				demoUser.setPhoneNumber("+1-555-000" + (i + 3));
				demoUser.setEnabled(i % 2 == 0); // Alternate enabled/disabled
				demoUser.addRole(Role.USER);

				if (i == 0) {
					demoUser.addRole(Role.MODERATOR);
				}

				try {
					userService.createUser(demoUser);

				} catch (Exception e) {

				}
			}
		}
	}
}