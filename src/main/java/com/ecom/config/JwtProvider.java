package com.ecom.config;

import java.util.Collection;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;

import javax.crypto.SecretKey;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtProvider {
	
	SecretKey key = Keys.hmacShaKeyFor(JwtConstant.SECRET_KEY.getBytes());
	
	public String generateToken(Authentication auth) {
		String jwt = Jwts.builder()
				.setIssuedAt(new Date())
				.setExpiration(new Date(new Date().getTime()+846000000))
				.claim("email", auth.getName())	
				.claim("authorities", populateAuthorities(auth.getAuthorities()))	
				.signWith(key).compact();	
		
		return jwt;
	}
	
	public String getEmailFormToken(String jwt) {
		jwt = jwt.substring(7);
		
//		Claims claims = Jwts.parserBuilder()
//				.setSigningKey(key)
//				.build()
//				.parseClaimsJwt(jwt)
//				.getBody();				//it will be in object format
		
		Claims claims = Jwts.parserBuilder()
				.setSigningKey(key)
				.build()
				.parseClaimsJws(jwt)
				.getBody();				//it will be in object format
		
		String email = String.valueOf(claims.get("email"));
		
		return email;
	}
	
	
	public String populateAuthorities(Collection<? extends GrantedAuthority> collection) {
	    Set<String> auths = new HashSet<>();

	    for (GrantedAuthority authority : collection) {
	        auths.add(authority.getAuthority());
	    }

	    return String.join(",", auths);
	}

}
