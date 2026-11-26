package com.careerHub;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;

import com.careerHub.dto.LoginRequest;
import com.careerHub.dto.LoginResponse;
import com.careerHub.dto.UserRequest;
import com.careerHub.dto.UserResponse;
import com.careerHub.entity.User;
import com.careerHub.exception.RegistrationRoleNotAllowedException;
import com.careerHub.repository.UserRepository;
import com.careerHub.service.UserService;

import static org.mockito.Mockito.mock;

class UserServiceTest {

	private UserRepository userRepository;
	private JwtEncoder jwtEncoder;
	private UserService userService;
	private BCryptPasswordEncoder passwordEncoder;

	@BeforeEach
	void setUp() {
		userRepository = mock(UserRepository.class);
		jwtEncoder = mock(JwtEncoder.class);
		passwordEncoder = new BCryptPasswordEncoder();
		userService = new UserService(userRepository, passwordEncoder, jwtEncoder);
	}

	@Test
	void registersEmployerWithHashedPassword() {
		UserRequest request = new UserRequest();
		request.setName("CareerHub Employer");
		request.setEmail("employer@example.com");
		request.setPassword("strong-password");
		request.setRole("employer");

		when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
		when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

		UserResponse response = userService.createUser(request);

		assertEquals("EMPLOYER", response.getRole());
		verify(userRepository).save(org.mockito.ArgumentMatchers.argThat(user ->
				"EMPLOYER".equals(user.getRole())
						&& passwordEncoder.matches(request.getPassword(), user.getPassword())));
	}

	@Test
	void registersJobSeeker() {
		UserRequest request = new UserRequest();
		request.setName("CareerHub Candidate");
		request.setEmail("candidate@example.com");
		request.setPassword("strong-password");
		request.setRole("JOB_SEEKER");
		when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
		when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

		assertEquals("JOB_SEEKER", userService.createUser(request).getRole());
	}

	@Test
	void rejectsAdministratorAndUnknownRegistrationRoles() {
		for (String role : new String[] {"ADMIN", "INVALID"}) {
			UserRequest request = new UserRequest();
			request.setName("User");
			request.setEmail("user@example.com");
			request.setPassword("strong-password");
			request.setRole(role);

			assertThrows(RegistrationRoleNotAllowedException.class,
					() -> userService.createUser(request));
		}
		verify(userRepository, never()).save(any(User.class));
	}

	@Test
	void authenticatesWithPasswordAndReturnsJwt() {
		User user = new User();
		user.setId(7L);
		user.setName("CareerHub Candidate");
		user.setEmail("candidate@example.com");
		user.setPassword(passwordEncoder.encode("strong-password"));
		user.setRole("JOB_SEEKER");
		when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
		when(jwtEncoder.encode(any(JwtEncoderParameters.class))).thenReturn(
				Jwt.withTokenValue("test-token").header("alg", "HS256")
						.claim("sub", user.getEmail()).build());
		LoginRequest request = new LoginRequest();
		request.setEmail(user.getEmail());
		request.setPassword("strong-password");

		LoginResponse response = userService.login(request);

		assertEquals("test-token", response.getToken());
		assertEquals("JOB_SEEKER", response.getRole());
	}

	@Test
	void usesSameAuthenticationErrorForUnknownEmailAndWrongPassword() {
		LoginRequest request = new LoginRequest();
		request.setEmail("candidate@example.com");
		request.setPassword("wrong-password");
		when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.empty());

		BadCredentialsException error = assertThrows(BadCredentialsException.class,
				() -> userService.login(request));

		assertEquals("Invalid email or password", error.getMessage());

		User user = new User();
		user.setEmail(request.getEmail());
		user.setPassword(passwordEncoder.encode("actual-password"));
		when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.of(user));
		BadCredentialsException wrongPassword = assertThrows(BadCredentialsException.class,
				() -> userService.login(request));
		assertEquals(error.getMessage(), wrongPassword.getMessage());
	}
}
