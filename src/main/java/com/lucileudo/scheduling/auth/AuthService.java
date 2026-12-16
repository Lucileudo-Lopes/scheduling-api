package com.lucileudo.scheduling.auth;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.lucileudo.scheduling.exceptions.ConflictException;
import com.lucileudo.scheduling.security.JwtService;
import com.lucileudo.scheduling.user.Role;
import com.lucileudo.scheduling.user.User;
import com.lucileudo.scheduling.user.UserRepository;
import com.lucileudo.scheduling.user.UserResponse;

import jakarta.transaction.Transactional;

@Service
public class AuthService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtService jwtService;

	public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.jwtService = jwtService;
	}

	@Transactional
	public UserResponse register(RegisterRequest request) {

		if (userRepository.existsByEmail(request.email())) {
			throw new ConflictException("E-mail já cadastrado");
		}

		User user = new User(request.name(), request.email(), passwordEncoder.encode(request.password()),
				Role.CUSTOMER);
		return UserResponse.from(userRepository.save(user));
	}

	public TokenResponse login(LoginRequest request) {

		User user = userRepository.findByEmail(request.email())
				.orElseThrow(() -> new BadCredentialsException("E-mail ou senha inválidos"));

		if (!passwordEncoder.matches(request.password(), user.getPassword())) {
			throw new BadCredentialsException("E-mail ou senha inválidos");
		}

		return new TokenResponse(jwtService.generateToken(user), user.getRole().name());
	}
}
