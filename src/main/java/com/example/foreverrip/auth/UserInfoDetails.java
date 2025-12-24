package com.example.foreverrip.auth;

import com.example.foreverrip.repositories.App_User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

public class UserInfoDetails implements UserDetails {
    private String username;
    private String password;
    private List<GrantedAuthority> authorities;

    public UserInfoDetails(App_User userInfo) {
        this.username = userInfo.getLogin();
        this.password = userInfo.getPassword();
        
        // Преобразуем строку ролей в список GrantedAuthority
        String roles = userInfo.getRoles();
        if (roles == null || roles.isEmpty()) {
            roles = "USER";
        }
        
        this.authorities = Arrays.stream(roles.split(","))
                .map(role -> role.trim())
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList());
        
        System.out.println("DEBUG: Created UserInfoDetails for " + username + " with roles: " + roles);
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}