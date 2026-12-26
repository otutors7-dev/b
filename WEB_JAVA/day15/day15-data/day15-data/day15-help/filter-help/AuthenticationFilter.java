package com.healthcare.filters;

import java.io.IOException;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebFilter(urlPatterns = { "/patient_dashboard", "/appointments", "/logout" })
public class AuthenticationFilter implements Filter {

	public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
			throws IOException, ServletException {

		HttpServletRequest request = (HttpServletRequest) req;
		HttpServletResponse response = (HttpServletResponse) res;
		System.out.println("in do filter " + request.getRequestURI());
		/*
		 * WC rets existing HttpSession or null .
		 */
		HttpSession session = request.getSession(false);
		
		boolean isLoggedIn = (session != null && session.getAttribute("user_details") != null);

		// User not logged in -> redirect to login
		if (!isLoggedIn) {
			response.sendRedirect(request.getContextPath());
			return;
		}
		chain.doFilter(req, res);
	}
}
