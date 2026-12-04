package com.medqcm.backend.controller;

import com.medqcm.backend.dto.AuthRequest;
import com.medqcm.backend.dto.AuthResponse;
import com.medqcm.backend.dto.RegisterRequest;
import com.medqcm.backend.entity.Role;
import com.medqcm.backend.entity.User;
import com.medqcm.backend.repository.UserRepository;
import com.medqcm.backend.service.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final AuthenticationManager authenticationManager;
	private final JwtService jwtService;

	public AuthController(
			UserRepository userRepository,
			PasswordEncoder passwordEncoder,
			AuthenticationManager authenticationManager,
			JwtService jwtService) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.authenticationManager = authenticationManager;
		this.jwtService = jwtService;
	}

	@PostMapping("/register")
	public AuthResponse register(@RequestBody RegisterRequest request) {
		if (userRepository.existsByEmail(request.email())) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette adresse e-mail est déjà utilisée");
		}
		User user = User.builder()
				.nomComplet(request.nomComplet())
				.email(request.email())
				.password(passwordEncoder.encode(request.password()))
				.role(Role.ETUDIANT)
				.anneeEtude(request.anneeEtude())
				.build();
		user = userRepository.save(user);
		UserDetails userDetails = org.springframework.security.core.userdetails.User
				.withUsername(user.getEmail())
				.password(user.getPassword())
				.authorities("ROLE_" + user.getRole().name())
				.build();
		return toAuthResponse(user, jwtService.generateToken(userDetails));
	}

	@PostMapping("/login")
	public AuthResponse login(@RequestBody AuthRequest request) {
		Authentication authentication = authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(request.email(), request.password()));
		User user = userRepository.findByEmail(authentication.getName())
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.UNAUTHORIZED, "Identifiants invalides"));
		return toAuthResponse(user, jwtService.generateToken((UserDetails) authentication.getPrincipal()));
	}

	private AuthResponse toAuthResponse(User user, String token) {
		return new AuthResponse(
				token,
				user.getId(),
				user.getNomComplet(),
				user.getEmail(),
				user.getRole().name(),
				user.getAnneeEtude());
	}
}
