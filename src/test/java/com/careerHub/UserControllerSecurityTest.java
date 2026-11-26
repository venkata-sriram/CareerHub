package com.careerHub;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.careerHub.config.SecurityConfig;
import com.careerHub.entity.User;
import com.careerHub.repository.UserRepository;
import com.careerHub.service.UserService;

@WebMvcTest(
		controllers = com.careerHub.controller.UserController.class,
		properties = "JWT_SECRET=test-only-signing-key-with-at-least-32-bytes")
@EnableWebSecurity
@Import({SecurityConfig.class, UserService.class})
class UserControllerSecurityTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private UserRepository userRepository;

	@Test
	void permitsUnauthenticatedRegistrationEndpoint() throws Exception {
		when(userRepository.existsByEmail("candidate@example.com")).thenReturn(false);
		when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

		mockMvc.perform(post("/api/user")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"name":"Candidate","email":"candidate@example.com","password":"strong-password","role":"JOB_SEEKER"}
						"""))
				.andExpect(status().isOk());
	}

	@Test
	void rejectsAdministratorRegistrationThroughPublicEndpoint() throws Exception {
		mockMvc.perform(post("/api/user")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"name":"Candidate","email":"candidate@example.com","password":"strong-password","role":"ADMIN"}
						"""))
				.andExpect(status().isBadRequest());
	}

	@Test
	void protectsOtherUserPathsAndBusinessEndpoints() throws Exception {
		mockMvc.perform(get("/api/user/admin-tools"))
				.andExpect(status().isUnauthorized());
		mockMvc.perform(get("/api/jobs"))
				.andExpect(status().isUnauthorized());
	}
}
