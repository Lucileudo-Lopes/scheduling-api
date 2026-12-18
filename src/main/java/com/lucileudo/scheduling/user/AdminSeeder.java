package com.lucileudo.scheduling.user;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminSeeder implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(AdminSeeder.class);

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final String adminEmail;
	private final String adminPassword;

	public AdminSeeder(UserRepository userRepository, PasswordEncoder passwordEncoder,
			@Value("${admin.email:}") String adminEmail, @Value("${admin.password:}") String adminPassword) {

		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.adminEmail = adminEmail;
		this.adminPassword = adminPassword;
	}

	@Override
	public void run(ApplicationArguments args) {
		if (adminEmail.isBlank() || adminPassword.isBlank()) {
			log.warn("ADMIN_EMAIL/ADMIN_PASSWORD não definidos: nenhum administrador criado");
			return;
		}

		if (userRepository.existsByEmail(adminEmail)) {
			return;
		}

		userRepository.save(new User("Administrador", adminEmail, passwordEncoder.encode(adminPassword), Role.ADMIN));
		log.info("Administrador criado: {}", adminEmail);

	}

}
