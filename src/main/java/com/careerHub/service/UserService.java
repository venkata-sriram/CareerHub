package com.careerHub.service;

import java.time.Instant;
import java.util.Locale;
import java.util.Set;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import com.careerHub.dto.LoginRequest;
import com.careerHub.dto.LoginResponse;
import com.careerHub.dto.UserRequest;
import com.careerHub.dto.UserResponse;
import com.careerHub.entity.User;
import com.careerHub.exception.RegistrationRoleNotAllowedException;
import com.careerHub.exception.UserAlreadyExistsException;
import com.careerHub.repository.UserRepository;

@Service
public class UserService {

	private static final Set<String> PUBLIC_REGISTRATION_ROLES = Set.of("JOB_SEEKER", "EMPLOYER");
	
	private  final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtEncoder jwtEncoder;
	
	public UserService(UserRepository userRepository,PasswordEncoder passwordEncoder,JwtEncoder jwtEncoder)
	{
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.jwtEncoder =jwtEncoder;
	}
	
	
	
	public UserResponse createUser(UserRequest request)
	{
		String role = request.getRole() == null
				? ""
				: request.getRole().trim().toUpperCase(Locale.ROOT);
		if (!PUBLIC_REGISTRATION_ROLES.contains(role)) {
			throw new RegistrationRoleNotAllowedException(
					"Public registration is limited to job seekers and employers");
		}
		if (userRepository.existsByEmail(request.getEmail())) {
			throw new UserAlreadyExistsException("An account with this email already exists");
		}

		User user = new User();
		user.setEmail(request.getEmail());
		user.setPassword(passwordEncoder.encode(request.getPassword()));
		user.setName(request.getName());
		user.setRole(role);
		
		User savedUser = userRepository.save(user);
		
		return userToResponse(savedUser);
	}
	
	
	
	public LoginResponse login(LoginRequest request)
	{
		User user = userRepository.findByEmail(request.getEmail())
				.orElseThrow(() -> new BadCredentialsException("Invalid email or password"));
		
		if(!passwordEncoder.matches(request.getPassword(),user.getPassword()))
		{
			throw new BadCredentialsException("Invalid email or password");
		}
		Instant now = Instant.now();
		
		JwtClaimsSet claims = JwtClaimsSet.builder()
		.subject(user.getEmail())
		.claim("role",user.getRole())
		.issuedAt(now)
		.expiresAt(now.plusSeconds(3600))
		.build();
		
		String token = jwtEncoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();
		
		LoginResponse response = new LoginResponse();
		
		response.setName(user.getName());
		response.setId(user.getId());
		response.setEmail(user.getEmail());
		response.setRole(user.getRole());
		response.setToken(token);
		
		return response;
		}
	
	
	public UserResponse userToResponse(User user)
	{
		UserResponse response = new UserResponse();
		
		response.setId(user.getId());
		response.setName(user.getName());
		response.setEmail(user.getEmail());
		response.setRole(user.getRole());
		
		return response;
		
	}
	
}
