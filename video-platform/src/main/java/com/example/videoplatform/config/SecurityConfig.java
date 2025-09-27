package com.example.videoplatform.config;

import com.example.videoplatform.service.CustomUserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private CustomUserDetailsService customUserDetailsService;

    @Bean
    public PasswordEncoder passwordEncoder() {
        // We use BCrypt for strong, salted password hashing.
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(authorize -> authorize
                // Allow access to static resources (CSS, JS) and public pages
                .requestMatchers("/css/**", "/js/**", "/images/**", "/", "/register", "/login", "/h2-console/**").permitAll()
                // All other requests must be authenticated
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                // Specify the path to our custom login page
                .loginPage("/login")
                // Specify the URL to submit the login form to
                .loginProcessingUrl("/login")
                // Specify the URL to redirect to on successful login
                .defaultSuccessUrl("/profile", true)
                // Allow everyone to access the login page
                .permitAll()
            )
            .logout(logout -> logout
                // Specify the URL to trigger logout
                .logoutRequestMatcher(new AntPathRequestMatcher("/logout"))
                // Specify the URL to redirect to after logout
                .logoutSuccessUrl("/login?logout")
                // Invalidate the session
                .invalidateHttpSession(true)
                // Delete cookies
                .deleteCookies("JSESSIONID")
                // Allow anyone to log out
                .permitAll()
            )
            // Required for H2 console to work with Spring Security
            .csrf(csrf -> csrf.ignoringRequestMatchers(new AntPathRequestMatcher("/h2-console/**")))
            .headers(headers -> headers.frameOptions(frameOptions -> frameOptions.sameOrigin()));

        return http.build();
    }
}