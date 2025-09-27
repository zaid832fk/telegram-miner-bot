package com.example.videoplatform.service;

import com.example.videoplatform.model.User;
import com.example.videoplatform.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public User registerNewUser(User user) {
        // Prevent duplicate registration
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            // In a real application, you'd throw a custom exception
            throw new IllegalStateException("There is already an account with that email address: " + user.getEmail());
        }

        // Encode the password before saving it to the database
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // Set a default role for new users
        user.setRole("ROLE_USER");

        return userRepository.save(user);
    }

    public User updateUser(String email, User updatedUserData) {
        // Find the existing user by email
        User existingUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));

        // Update the fields that are allowed to be changed
        existingUser.setFullName(updatedUserData.getFullName());
        existingUser.setPhoneNumber(updatedUserData.getPhoneNumber());

        // We are not updating email, password, or role here for security reasons.
        // That would require a separate, more secure process.

        return userRepository.save(existingUser);
    }
}