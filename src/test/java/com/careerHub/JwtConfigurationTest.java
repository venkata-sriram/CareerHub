package com.careerHub;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;

import javax.crypto.SecretKey;

import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtException;

import com.careerHub.config.SecurityConfig;

class JwtConfigurationTest {

	private static final String TEST_SECRET = "test-only-signing-key-that-is-at-least-32-bytes";

	@Test
	void decoderValidatesSignatureAndExpiration() {
		SecurityConfig config = new SecurityConfig();
		SecretKey key = config.jwtSecretKey(TEST_SECRET);
		JwtEncoder encoder = config.jwtEncoder(key);
		JwtDecoder decoder = config.jwtDecoder(key);
		Instant now = Instant.now();

		String validToken = encoder.encode(JwtEncoderParameters.from(JwtClaimsSet.builder()
				.subject("candidate@example.com")
				.issuedAt(now)
				.expiresAt(now.plusSeconds(60))
				.build())).getTokenValue();
		assertEquals("candidate@example.com", decoder.decode(validToken).getSubject());

		String[] tokenParts = validToken.split("\\.");
		tokenParts[2] = "invalid-signature";
		assertThrows(JwtException.class, () -> decoder.decode(String.join(".", tokenParts)));

		String expiredToken = encoder.encode(JwtEncoderParameters.from(JwtClaimsSet.builder()
				.subject("candidate@example.com")
				.issuedAt(now.minusSeconds(120))
				.expiresAt(now.minusSeconds(60))
				.build())).getTokenValue();
		assertThrows(JwtException.class, () -> decoder.decode(expiredToken));
	}
}
