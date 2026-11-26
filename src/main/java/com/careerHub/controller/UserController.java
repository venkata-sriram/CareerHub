package com.careerHub.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;

import com.careerHub.dto.LoginRequest;
import com.careerHub.dto.LoginResponse;
import com.careerHub.dto.UserRequest;
import com.careerHub.dto.UserResponse;
import com.careerHub.service.UserService;

@RestController
@RequestMapping("/api/user")
public class UserController {

	
	private  final UserService  userService;
	
	public UserController(UserService  userService)
	{
		this. userService= userService;
	}
	
	
	@PostMapping 
	public UserResponse createUser(@Valid @RequestBody UserRequest request)
	{
		return userService.createUser(request);
	}
	
	@PostMapping("/login")
	public LoginResponse login(@Valid @RequestBody LoginRequest request)
	{
		return userService.login(request);
	}
	
}
