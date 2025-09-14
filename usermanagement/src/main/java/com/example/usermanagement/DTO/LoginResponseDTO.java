package com.example.usermanagement.DTO;

import java.util.Set;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LoginResponseDTO {
	
	private String token;
	private UserDTO user;
}
