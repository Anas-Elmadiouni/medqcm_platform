package com.medqcm.backend.config;

import com.medqcm.backend.service.CustomUserDetailsService;
import com.medqcm.backend.service.JwtService;
import io.jsonwebtoken.JwtException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

	private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

	private final JwtService jwtService;
	private final CustomUserDetailsService userDetailsService;

	public JwtAuthenticationFilter(
			JwtService jwtService,
			CustomUserDetailsService userDetailsService) {
		this.jwtService = jwtService;
		this.userDetailsService = userDetailsService;
	}

	@Override
	protected void doFilterInternal(
			HttpServletRequest request,
			HttpServletResponse response,
			FilterChain filterChain) throws ServletException, IOException {
		String authorization = request.getHeader("Authorization");
		if (authorization != null && !authorization.isBlank()) {
			if (!authorization.startsWith("Bearer ") || authorization.length() <= 7) {
				response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Jeton Bearer invalide");
				return;
			}
		}
		if (authorization != null
				&& authorization.startsWith("Bearer ")
				&& SecurityContextHolder.getContext().getAuthentication() == null) {
			String token = authorization.substring(7);
			try {
				String email = jwtService.extractUsername(token);
				UserDetails userDetails = userDetailsService.loadUserByUsername(email);
				if (jwtService.isTokenValid(token, userDetails)) {
					UsernamePasswordAuthenticationToken authentication =
							new UsernamePasswordAuthenticationToken(
									userDetails, null, userDetails.getAuthorities());
					authentication.setDetails(
							new WebAuthenticationDetailsSource().buildDetails(request));
					SecurityContextHolder.getContext().setAuthentication(authentication);
				} else {
					throw new JwtException("JWT subject does not match user or token is expired");
				}
			} catch (Exception exception) {
				exception.printStackTrace();
				SecurityContextHolder.clearContext();
				logger.debug("JWT rejected for request {} {}: {}",
						request.getMethod(), request.getRequestURI(), exception.getMessage());
				response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Jeton JWT invalide ou expiré");
				return;
			}
		}
		filterChain.doFilter(request, response);
	}
}
