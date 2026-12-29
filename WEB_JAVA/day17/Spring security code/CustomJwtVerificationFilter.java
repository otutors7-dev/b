package com.jobportal.security;

import java.io.IOException;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

//1. creates a class
//2. Configure it as spring bean
@Component
@RequiredArgsConstructor
@Slf4j
public class CustomJwtVerificationFilter extends OncePerRequestFilter {
	private final JwtUtils jwtUtils;

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		try {
			/*
			 * 1. Check for request header - Authorization - Extract JWT if it exists
			 */
			String headerValue = request.getHeader("Authorization");
			if (headerValue != null && headerValue.startsWith("Bearer ")) {

				String jwt = headerValue.substring(7);
				log.info("found JWT {} ", jwt);
				/*
				 * 2. validate JWT - - extract payload -> Claims
				 */
				Claims payload = jwtUtils.verifyJwt(jwt);
				log.info("valid jwt !");

				/*
				 * 3. Create fully populated auth token - Principal - user id - credentials -
				 * null - Collection<GrantedAuthority>
				 */
				// extract the custom claims
				Long id = payload.get("user_id", Long.class);
				String role = payload.get("user_role", String.class);
				UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(id, null,
						List.of(new SimpleGrantedAuthority(role)));
				/*
				 * Store this auth token object - under sec ctx holder
				 */
				SecurityContextHolder.getContext().setAuthentication(token);

				log.info("stored auth obj under sec ctx holder");
				// simply continue with the filter chain
				log.info("flow conitnues....");
			}
			filterChain.doFilter(request, response);
		} catch (Exception e) {
			log.info(" invalid JWT {} ", e);
			// invalid JWT
			// abort further processing & send auth failed response to the client
			response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
			response.getWriter().write("Authentication Failed !!!!!");
			return;//aborting request processing & sending err resp to the client

		}

	}

}
