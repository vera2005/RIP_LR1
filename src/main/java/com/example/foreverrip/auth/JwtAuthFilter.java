package com.example.foreverrip.auth;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    public JwtAuthFilter(JwtService jwtService, UserDetailsService userDetailsService) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
        System.out.println("DEBUG: JwtAuthFilter created");
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {
        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        final String userLogin;

        System.out.println("=== JWT FILTER DEBUG ===");
        System.out.println("Request URI: " + request.getRequestURI());
        System.out.println("Authorization Header: " + authHeader);

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            System.out.println("DEBUG: No Bearer token found. Skipping filter.");
            filterChain.doFilter(request, response);
            return;
        }

        jwt = authHeader.substring(7);
        System.out.println("DEBUG: JWT Token: " + jwt.substring(0, Math.min(jwt.length(), 50)) + "...");
        
        try {
            userLogin = jwtService.extractUsername(jwt);
            System.out.println("DEBUG: Extracted username: " + userLogin);
        } catch (Exception e) {
            System.out.println("ERROR: Failed to extract username from token: " + e.getMessage());
            filterChain.doFilter(request, response);
            return;
        }

        if (userLogin != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            System.out.println("DEBUG: User not authenticated yet. Loading user details...");
            
            try {
                UserDetails userDetails = this.userDetailsService.loadUserByUsername(userLogin);
                System.out.println("DEBUG: UserDetails loaded: " + userDetails.getUsername());
                
                if (jwtService.validateToken(jwt, userDetails)) {
                    System.out.println("DEBUG: Token is valid.");
                    
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities()
                    );
                    authToken.setDetails(
                            new WebAuthenticationDetailsSource().buildDetails(request)
                    );
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                    System.out.println("DEBUG: Authentication set in SecurityContext for user: " + userLogin);
                } else {
                    System.out.println("DEBUG: Token validation failed.");
                }
            } catch (Exception e) {
                System.out.println("ERROR: Failed to load user details: " + e.getMessage());
            }
        } else {
            System.out.println("DEBUG: User already authenticated or username is null.");
        }
        
        System.out.println("=== END JWT FILTER DEBUG ===");
        filterChain.doFilter(request, response);
    }
}