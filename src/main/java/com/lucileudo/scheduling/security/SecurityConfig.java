package com.lucileudo.scheduling.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.lucileudo.scheduling.user.UserRepository;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	public UserDetailsService userDetailsService(UserRepository userRepository) {
		return email -> userRepository.findByEmail(email)
				.orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado"));
	}

	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http, JwtAuthFilter jwtAuthFilter) throws Exception {

		http.csrf(csrf -> csrf.disable())
				.sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.authorizeHttpRequests(auth -> auth
						.requestMatchers("/auth/**","/error", "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html")
						.permitAll().requestMatchers(HttpMethod.POST, "/services/**").hasRole("ADMIN")
						.requestMatchers(HttpMethod.PUT, "/services/**").hasRole("ADMIN")
						.requestMatchers(HttpMethod.DELETE, "/services/**").hasRole("ADMIN")
						.requestMatchers("/professionals/*/working-hours/**").hasAnyRole("ADMIN", "BARBER")
						.requestMatchers(HttpMethod.POST, "/professionals/**").hasRole("ADMIN")
						.requestMatchers(HttpMethod.PUT, "/professionals/**").hasRole("ADMIN")
						.requestMatchers(HttpMethod.DELETE, "/professionals/**").hasAnyRole("ADMIN")
						.requestMatchers(HttpMethod.POST, "/appointments").hasRole("CUSTOMER")
						.requestMatchers("/appointments/me").hasRole("CUSTOMER")
						.requestMatchers("/appointments/professional").hasRole("BARBER")
						.requestMatchers(HttpMethod.PATCH, "/appointments/*/cancel").hasAnyRole("CUSTOMER", "ADMIN")
						.requestMatchers(HttpMethod.PATCH, "/appointments/*/confirm", "/appointments/*/complete")
						.hasAnyRole("BARBER", "ADMIN").anyRequest().authenticated())
				.exceptionHandling(e -> e.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
				.addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

		return http.build();
	}
}
