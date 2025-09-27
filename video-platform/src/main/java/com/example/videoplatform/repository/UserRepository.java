package com.example.videoplatform.repository;

import com.example.videoplatform.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Spring Data JPA will automatically implement this method for us.
    // It's used to find a user by their email address.
    Optional<User> findByEmail(String email);

}