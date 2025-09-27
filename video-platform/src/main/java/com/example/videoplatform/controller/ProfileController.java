package com.example.videoplatform.controller;

import com.example.videoplatform.model.User;
import com.example.videoplatform.repository.UserRepository;
import com.example.videoplatform.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
public class ProfileController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserService userService;

    @GetMapping("/profile")
    public String showProfilePage(Model model, Principal principal) {
        // Find the user in the database using the email from the Principal
        User user = userRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new IllegalStateException("Logged in user not found in database"));

        // Add the user object to the model to display data in the view
        model.addAttribute("user", user);

        return "profile";
    }

    @PostMapping("/profile/update")
    public String updateProfile(@ModelAttribute("user") User updatedUserData, Principal principal, RedirectAttributes redirectAttributes) {
        // Get the email of the currently logged-in user to ensure they only update their own profile
        String email = principal.getName();

        userService.updateUser(email, updatedUserData);

        redirectAttributes.addFlashAttribute("successMessage", "تم تحديث ملفك الشخصي بنجاح!");

        return "redirect:/profile";
    }

    // A simple home page for logged-in users
    @GetMapping("/")
    public String home() {
        return "index";
    }
}