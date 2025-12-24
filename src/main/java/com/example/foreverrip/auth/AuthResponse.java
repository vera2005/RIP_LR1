package com.example.foreverrip.auth;

public class AuthResponse {
    private String token;
    private Long userId;
    private String name;
    private String email;
    private String roles;
    
    public AuthResponse(String token, Long userId, String name, String email, String roles) {
        this.token = token;
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.roles = roles;
    }
    
    // Геттеры и сеттеры
    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getRoles() { return roles; }
    public void setRoles(String roles) { this.roles = roles; }
}