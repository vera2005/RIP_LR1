package com.example.foreverrip.controllers;

import com.example.foreverrip.auth.JwtService;
import com.example.foreverrip.auth.AuthRequest;
import com.example.foreverrip.auth.AuthResponse;
import com.example.foreverrip.repositories.App_User;
import com.example.foreverrip.repositories.User_Repository;
import com.example.foreverrip.auth.UserInfoService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import java.util.Optional;

@RestController
@RequestMapping("/auth")
public class Auth_Controller {
    private final UserInfoService service;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final User_Repository userRepo;

    public Auth_Controller(UserInfoService service, JwtService jwtService, 
                          AuthenticationManager authenticationManager, User_Repository userRepo) {
        this.service = service;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
        this.userRepo = userRepo;
    }

    @PostMapping("/addUser")
    public ResponseEntity<String> addNewUser(@RequestBody App_User userInfo) {
        try {
            // Проверяем, существует ли пользователь с таким логином
            Optional<App_User> existingUser = userRepo.findByLogin(userInfo.getLogin());
            if (existingUser.isPresent()) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body("User with this login already exists");
            }
            
            // Проверяем, существует ли пользователь с таким email
            existingUser = userRepo.findByEmail(userInfo.getEmail());
            if (existingUser.isPresent()) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body("User with this email already exists");
            }
            
            String result = service.addUser(userInfo);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error adding user: " + e.getMessage());
        }
    }

    @PostMapping("/getToken")
    public ResponseEntity<?> authenticateAndGetToken(@RequestBody AuthRequest authRequest) {
        try {
            // Проверяем, существует ли пользователь
            Optional<App_User> user_from_repo = userRepo.findByLogin(authRequest.getLogin());
            if (user_from_repo.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
            }

            // Пытаемся аутентифицировать
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    authRequest.getLogin(),
                    authRequest.getPassword()
                )
            );
            
            SecurityContextHolder.getContext().setAuthentication(authentication);
            String jwt = jwtService.generateToken(authRequest.getLogin());
            
            App_User user = user_from_repo.get();
            AuthResponse user_info = new AuthResponse(
                jwt, 
                user.getUser_id(),
                user.getName(),
                user.getEmail(),
                user.getRoles()
            );
            
            return ResponseEntity.ok(user_info);
            
        } catch (BadCredentialsException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid password");
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("An error occurred: " + ex.getMessage());
        }
    }

    @GetMapping("/user")
    public String HelloUser() {
        String login = SecurityContextHolder.getContext().getAuthentication().getName();
        return "Hello user " + login + "!";
    }

    @GetMapping("/admin")
    public String HelloAdmin() {
        String login = SecurityContextHolder.getContext().getAuthentication().getName();
        return "Hello admin " + login + "!";
    }
}