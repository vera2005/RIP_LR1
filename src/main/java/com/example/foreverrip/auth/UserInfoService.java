package com.example.foreverrip.auth;

import com.example.foreverrip.repositories.App_User;
import com.example.foreverrip.repositories.User_Repository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserInfoService implements UserDetailsService {
    private final User_Repository repository;
    private final PasswordEncoder encoder;

    public UserInfoService(User_Repository repository, PasswordEncoder encoder) {
        this.repository = repository;
        this.encoder = encoder;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        System.out.println("DEBUG: Loading user by username: " + username);
        
        Optional<App_User> userDetail = repository.findByLogin(username);
        
        if (userDetail.isEmpty()) {
            System.out.println("ERROR: User not found with username: " + username);
            throw new UsernameNotFoundException("User not found: " + username);
        }

        App_User user = userDetail.get();
        System.out.println("DEBUG: Found user: " + user.getLogin() + ", ID: " + user.getUser_id());
        
        return new UserInfoDetails(user);
    }

    public String addUser(App_User userInfo) {
        // Устанавливаем роль по умолчанию, если не задана
        if (userInfo.getRoles() == null || userInfo.getRoles().isEmpty()) {
            userInfo.setRoles("USER");
        }
        
        // Кодируем пароль
        userInfo.setPassword(encoder.encode(userInfo.getPassword()));
        repository.save(userInfo);
        return "User Added Successfully";
    }
}