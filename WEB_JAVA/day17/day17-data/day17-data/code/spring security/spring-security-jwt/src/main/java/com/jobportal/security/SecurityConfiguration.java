package com.jobportal.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import lombok.RequiredArgsConstructor;

@Configuration // to declare java config class - to supply metadata instruction
@EnableWebSecurity // to enable spring security
@EnableMethodSecurity // to enable method level access control
@RequiredArgsConstructor
public class SecurityConfiguration {
	private final CustomJwtVerificationFilter customJwtVerificationFilter;

	/*
	 * Declare a spring bean - to customize spring security filter chain (entry
	 * point of the Spring Security - before D.S) Method argument - Builder of
	 * Security filter chain
	 */
	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http) {
		// 1. Disable CSRF protection
		http.csrf(csrf -> csrf.disable());
		// 2. Disable HttpSession
		http.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
		// 3.Retain Http Basic Authentication - in its default form
		// http.httpBasic(Customizer.withDefaults());
		// 4. Add authorization rules
		http.authorizeHttpRequests(
				// 5. Configure swagger endpoints - public
				request -> request.requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll()
						// 6. anyone can get company details
						.requestMatchers(HttpMethod.GET, "/companies").permitAll()
						.requestMatchers(HttpMethod.POST, "/users/signup", "/users/signin").permitAll()
						// 7. Admin can add company
						.requestMatchers(HttpMethod.POST, "/companies").hasRole("ADMIN")
						.requestMatchers(HttpMethod.PUT, "/companies").hasRole("COMPANY")
						.requestMatchers(HttpMethod.POST, "/job-applications").hasRole("CANDIDATE")
						// 7. any other remaining request - needs authentication
						.anyRequest().authenticated());
		// 7. any other request - to be authenticated

		// add custom jwt filter before auth filter
		http.addFilterBefore(customJwtVerificationFilter, UsernamePasswordAuthenticationFilter.class);
		return http.build();
	}

	// configure spring sec supplied password encoder as spring bean
	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	/*
	 * Configure spring sec supplied AuthentiocationManger as spring bean
	 */
	@Bean
	AuthenticationManager authenticationManager(AuthenticationConfiguration config) {
		return config.getAuthenticationManager();
	}

}
