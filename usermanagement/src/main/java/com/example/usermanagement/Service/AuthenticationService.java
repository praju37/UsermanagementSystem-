package com.example.usermanagement.Service;

import java.util.HashSet;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.usermanagement.DTO.LoginRequestDTO;
import com.example.usermanagement.DTO.LoginResponseDTO;
import com.example.usermanagement.DTO.RegisterRequestDTO;
import com.example.usermanagement.DTO.UserDTO;
import com.example.usermanagement.Entity.User;
import com.example.usermanagement.JWT.JwtService;
import com.example.usermanagement.Repository.UserRepository;

@Service
public class AuthenticationService {

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private AuthenticationManager authenticationManager;
	
	@Autowired
	private JwtService jwtService;
	
	public UserDTO registerNormalUser(RegisterRequestDTO registerRequestDTO) {

		if (userRepository.findByUsername(registerRequestDTO.getUsername()).isPresent()) {
			throw new RuntimeException("User is already registered");
		}

		Set<String> roles = new HashSet();
		roles.add("ROLE_USER");

		User user = new User();
		user.setUsername(registerRequestDTO.getUsername());
		user.setEmail(registerRequestDTO.getEmail());
		user.setPassword(passwordEncoder.encode(registerRequestDTO.getPassword()));
		user.setRoles(roles);

		User savedUser = userRepository.save(user);

		return convertToUserDTO(savedUser);
	}
	
	public UserDTO registerAdminUser(RegisterRequestDTO registerRequestDTO) {

		if (userRepository.findByUsername(registerRequestDTO.getUsername()).isPresent()) {
			throw new RuntimeException("User is already registered");
		}

		Set<String> roles = new HashSet();
		roles.add("ROLE_ADMIN");
		roles.add("ROLE_USER");

		User user = new User();
		user.setUsername(registerRequestDTO.getUsername());
		user.setEmail(registerRequestDTO.getEmail());
		user.setPassword(passwordEncoder.encode(registerRequestDTO.getPassword()));
		user.setRoles(roles);

		User savedUser = userRepository.save(user);

		return convertToUserDTO(savedUser);
	}
	
	public LoginResponseDTO login(LoginRequestDTO loginRequestDTO) {
		User user = userRepository.findByUsername(loginRequestDTO.getUsername())
				.orElseThrow(()->new RuntimeException("User not found"));
		
		authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
												loginRequestDTO.getUsername(),
												loginRequestDTO.getPassword()));
		
		String token = jwtService.generateToken(user);
		
		return LoginResponseDTO.builder()
				.token(token)
				.user(convertToUserDTO(user))
				.build();
	}
	
	public ResponseEntity<String> logout() {
		// Create an expired cookie to invalidate the JWT
	    ResponseCookie cookie = ResponseCookie.from("JWT", "")
	        .httpOnly(true)
	        .secure(true)  // Ensure secure cookie for HTTPS
	        .path("/")     // Apply to entire application path
	        .maxAge(0)     // Immediately expire the cookie
	        .sameSite("Strict")  // Add SameSite protection
	        .build();

	    return ResponseEntity.ok()
	        .header(HttpHeaders.SET_COOKIE, cookie.toString())
	        .body("Logged out successfully");
	}

	public UserDTO convertToUserDTO(User user) {
		UserDTO userDTO = new UserDTO();
		userDTO.setUsername(user.getUsername());
		userDTO.setEmail(user.getEmail());

		return userDTO;
	}
}
