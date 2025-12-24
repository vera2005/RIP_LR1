package com.example.foreverrip.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface User_Repository extends JpaRepository<App_User, Long> {
    Optional<App_User> findByLogin(String login);
    Optional<App_User> findByEmail(String email);
}