package com.example.usermanagement.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.usermanagement.DTO.LoginRequestDTO;
import com.example.usermanagement.DTO.LoginResponseDTO;
import com.example.usermanagement.DTO.RegisterRequestDTO;
import com.example.usermanagement.DTO.UserDTO;
import com.example.usermanagement.Entity.User;
import com.example.usermanagement.Repository.UserRepository;
import com.example.usermanagement.Service.AuthenticationService;
import com.example.usermanagement.Service.CustomUserDetailsService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
	
	@Autowired
	private AuthenticationService authenticationService;
	
	@Autowired
	private UserRepository userRepository;
	
	@PostMapping("/registernormaluser")
	public ResponseEntity<UserDTO> registerNormalUser(@RequestBody RegisterRequestDTO registerRequestDTO){
		
		return ResponseEntity.ok(authenticationService.registerNormalUser(registerRequestDTO));
	}
	
	@PostMapping("/login")
	public ResponseEntity<UserDTO> login(@RequestBody LoginRequestDTO loginRequestDTO){
		
		LoginResponseDTO loginResponse = authenticationService.login(loginRequestDTO);
		
		ResponseCookie cookie = ResponseCookie.from("JWT", loginResponse.getToken())
		        .httpOnly(true)
		        .secure(true)  // Use only in HTTPS
		        .path("/")
		        .maxAge(24 * 60 * 60)  // 24 hours
		        .sameSite("Strict")
		        .build();
		
		return ResponseEntity.ok()
		        .header(HttpHeaders.SET_COOKIE, cookie.toString())
		        .body(loginResponse.getUser());
	}
	
	@PostMapping("/logout")
	public ResponseEntity<String> logout(){
		return authenticationService.logout();
	}
	
	@GetMapping("/me")
	public ResponseEntity<?> getCurrentUserProfile(Authentication authentication) {
		// The Authentication object is automatically populated by Spring Security
		if (authentication == null) {
			System.out.println("Hottie");
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("not auth");
		}

		// Get username/email from the authentication object
		String username = authentication.getName();

		// Use the username to fetch user details from your service or repository
		User userDetails = userRepository.findByUsername(username)
			     .orElseThrow();

		return ResponseEntity.ok(convertToUserDTO(userDetails));
	}
	
	public UserDTO convertToUserDTO(User user) {
		UserDTO userDTO = new UserDTO();
		userDTO.setId(user.getId());
		userDTO.setUsername(user.getUsername());
		userDTO.setEmail(user.getEmail());
		return userDTO;
	}
	
}
