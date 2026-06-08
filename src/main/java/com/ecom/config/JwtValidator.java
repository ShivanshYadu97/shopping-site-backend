package com.ecom.config;

import java.io.IOException;
import java.util.List;

import javax.crypto.SecretKey;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class JwtValidator extends OncePerRequestFilter {

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		
		
		String jwt = request.getHeader(JwtConstant.JWT_HEADER);					//takes JWT token from Header (header ex.- Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...)
		
		if(jwt!=null){
			jwt = jwt.substring(7);		//it removes bearer keyword
			try {
				SecretKey key = Keys.hmacShaKeyFor(JwtConstant.SECRET_KEY.getBytes());
				
//				Claims claims = Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJwt(jwt).getBody();	//JWT verify karke uska data (claims) extract kiya ja raha hai
				Claims claims=Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(jwt).getBody();
				
				
				String email = String.valueOf(claims.get("email"));												//from claim it takes email
				
				String authorities = String.valueOf(claims.get("authorities"));
				
				List<GrantedAuthority> auths = AuthorityUtils.commaSeparatedStringToAuthorityList(authorities); //authorities converted in granted authorities
				Authentication authentication = new UsernamePasswordAuthenticationToken(email, null , auths); //null is password here 
				
				SecurityContextHolder.getContext().setAuthentication(authentication);
				
				
			} catch (Exception e) {
				throw new BadCredentialsException("Invalid token... from jwt validator");
			}
		}
		
		filterChain.doFilter(request, response); 	//Security filter bolta hai: “ab next step chalao”
		
	}

}
