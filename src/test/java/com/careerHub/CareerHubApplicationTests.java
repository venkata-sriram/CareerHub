package com.careerHub;

import static org.junit.jupiter.api.Assertions.assertThrows;

import com.careerHub.config.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "JWT_SECRET=test-only-signing-key-that-is-at-least-32-bytes")
class CareerHubApplicationTests {

	@Test
	void contextLoads() {
	}

	@Test
	void rejectsJwtSecretsShorterThan32Bytes() {
		assertThrows(IllegalArgumentException.class,
				() -> new SecurityConfig().jwtSecretKey("too-short"));
	}

}
