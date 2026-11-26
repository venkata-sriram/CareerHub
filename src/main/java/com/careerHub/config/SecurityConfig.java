package com.careerHub.config;

import java.nio.charset.StandardCharsets;
import java.util.List;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;


@Configuration

	public class SecurityConfig{
		
		@Bean
		public PasswordEncoder passwordEncoder()
		{
			return new BCryptPasswordEncoder();
		}
		
		@Bean
		public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception
		{
			http
			.csrf(csrf->csrf.disable())
			.cors(cors->{})
			.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
			.authorizeHttpRequests(auth ->auth
		    .requestMatchers(HttpMethod.POST, "/api/user", "/api/user/login").permitAll()
		    .requestMatchers(HttpMethod.GET,"/api/company/**").authenticated()
		    .requestMatchers(HttpMethod.POST,"/api/company/**").hasRole("EMPLOYER")
		    .requestMatchers(HttpMethod.PUT,"/api/company/**").hasRole("ADMIN")
		    .requestMatchers(HttpMethod.DELETE,"/api/company/**").hasRole("ADMIN")
		    .requestMatchers("/api/company/**").hasRole("ADMIN")
		    .requestMatchers(HttpMethod.POST,"/api/jobs").hasRole("EMPLOYER")
		    .requestMatchers(HttpMethod.PUT,"/api/jobs/**").hasRole("EMPLOYER")
		    .requestMatchers(HttpMethod.DELETE,"/api/jobs/**").hasRole("EMPLOYER")
		    .requestMatchers(HttpMethod.POST, "/api/application").hasRole("JOB_SEEKER")
		    .requestMatchers(HttpMethod.GET,"/api/application/employer").hasRole("EMPLOYER")
		    .requestMatchers(HttpMethod.PUT, "/api/application/*/status").hasRole("EMPLOYER")
		    
		    
		    
		    .anyRequest().authenticated()
		    
		    )
			.oauth2ResourceServer(oauth2 -> 
		    oauth2.jwt(jwt -> {
		    	JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
		    	converter.setJwtGrantedAuthoritiesConverter(new RoleConverter());
		    	jwt.jwtAuthenticationConverter(converter);
		    })
		);
			
			return http.build();
		}
		
		@Bean
		public SecretKey jwtSecretKey(@Value("${app.jwt.secret}") String jwtSecret) {
			byte[] keyBytes = jwtSecret.getBytes(StandardCharsets.UTF_8);
			if (keyBytes.length < 32) {
				throw new IllegalArgumentException("JWT_SECRET must be at least 32 bytes");
			}
			return new SecretKeySpec(keyBytes, "HmacSHA256");
		}

		@Bean
		public JwtEncoder jwtEncoder(SecretKey jwtSecretKey) {
			return NimbusJwtEncoder.withSecretKey(jwtSecretKey).build();
		}

		@Bean
		public JwtDecoder jwtDecoder(SecretKey jwtSecretKey) {
			return NimbusJwtDecoder.withSecretKey(jwtSecretKey).build();
		}
		
		
		
		@Bean 
		public CorsConfigurationSource corsConfigurationSource()
		{
			CorsConfiguration configuration = new CorsConfiguration();
			
			configuration.setAllowedOrigins(
					List.of("http://localhost:5173","http://localhost:3000"));
			configuration.setAllowedMethods(
					List.of("GET","POST","PUT","DELETE","OPTIONS"));
			configuration.setAllowedHeaders(
					List.of("*"));
			
			UrlBasedCorsConfigurationSource source =  new UrlBasedCorsConfigurationSource();
			
			source.registerCorsConfiguration("/**",configuration);
			
			return source;
			
			
		}
	}

