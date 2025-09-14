package com.example.usermanagement.Service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.usermanagement.DTO.ChangePasswordDTO;
import com.example.usermanagement.DTO.UserDTO;
import com.example.usermanagement.Entity.User;
import com.example.usermanagement.Repository.UserRepository;

@Service
public class UserService {
	
	@Autowired
	private UserRepository userRepository;
	
	@Autowired
	private PasswordEncoder passwordEncoder;

	public UserDTO getUserById(Long id) {
		User user = userRepository.findById(id)
				.orElseThrow(()->new RuntimeException("User not found"));
		
		return convertToDTO(user);
	}
	
	public UserDTO getUserByUsername(String username) {
		User user = userRepository.findByUsername(username)
				.orElseThrow(()->new RuntimeException("User not found"));
		
		return convertToDTO(user);
		
	}
	
	public List<UserDTO> getAllUsers(){
		List<User> listOfUsers = userRepository.findAll();
		return listOfUsers.stream()
				.map(this::convertToDTO)
				.collect(Collectors.toList());		
	}
	
	public UserDTO changePassword(Long id, ChangePasswordDTO changePasswordDTO) {
		User user = userRepository.findById(id)
				.orElseThrow(()->new RuntimeException("User not found"));
		
		if(!passwordEncoder.matches(changePasswordDTO.getCurrentPassword(), user.getPassword())) {
			throw new RuntimeException("Current password is incorrect");
		}
		
		if(!changePasswordDTO.getNewPassword().equals(changePasswordDTO.getConfirmPassword())) {
			throw new RuntimeException("New passwords do not match");
		}
		
		 user.setPassword(passwordEncoder.encode(changePasswordDTO.getNewPassword()));
	     User savedUser = userRepository.save(user);
		
		return convertToDTO(savedUser);
	}
	
	public UserDTO updateUser(Long id, UserDTO userDTO) {
		User user = userRepository.findById(id)
				.orElseThrow(()->new RuntimeException("User not found"));
		
		user.setUsername(userDTO.getUsername());
		user.setEmail(userDTO.getEmail());
		User savedUser = userRepository.save(user);
		
		return convertToDTO(savedUser);
	}
	
	public void deleteUser(Long id) {
		userRepository.deleteById(id);
	} 
	
	public UserDTO convertToDTO(User user) {
		UserDTO userDTO = new UserDTO();
		BeanUtils.copyProperties(user, userDTO);
		
		return userDTO;
	}
	
}
