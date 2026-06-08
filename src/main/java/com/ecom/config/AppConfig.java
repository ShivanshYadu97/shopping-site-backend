package com.ecom.config;

import java.util.Arrays;
import java.util.Collections;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;

import jakarta.servlet.http.HttpServletRequest;

@Configuration
public class AppConfig {
	
	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception{
		
		http.sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS).and()							//No session save, only token
		.authorizeHttpRequests(Authorize->Authorize
				.requestMatchers("/api/admin/**").hasAuthority("ROLE_ADMIN")				//role based auth for backend request
				.requestMatchers("/api/**").authenticated()
				.anyRequest().permitAll())	// api/** → login + JWT chahiye, baaki URLs → public
		.addFilterBefore(new JwtValidator(), BasicAuthenticationFilter.class)											//JWT token pehle validate hoga, phir baaki Spring Security auth chalega
		.csrf().disable()
		.cors().configurationSource(new CorsConfigurationSource() {
			
			@Override
			public CorsConfiguration getCorsConfiguration(HttpServletRequest request) {
				
				CorsConfiguration cfg = new CorsConfiguration();
				
				cfg.setAllowedOrigins(Arrays.asList(			//frontend requests from these origins are allowed only otherwise it will block from other frontends
						"http://localhost:3000",				//React
						"http://localhost:4200"					//Angular
						));
				
				cfg.setAllowedMethods(Collections.singletonList("*"));	// Sabhi HTTP methods allow (GET, POST, PUT, DELETE, PATCH etc.)
				cfg.setAllowCredentials(true);							// Credentials allow karega (cookies, Authorization/JWT header)
				cfg.setAllowedHeaders(Collections.singletonList("*"));	// Sabhi headers allow (Content-Type, Authorization, custom headers)
				cfg.setExposedHeaders(Arrays.asList("Authorization"));	//Frontend ko Authorization header read karne deta hai
				cfg.setMaxAge(3600L);									//Browser 1 ghante tak CORS permission yaad rakhta hai
				
				return cfg;
			}
		})
		.and().httpBasic().and().formLogin();
		
		return http.build();
	}
	
	
	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
	
}
