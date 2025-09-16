package com.alabelewe.Auth.Server.security;


import com.alabelewe.Auth.Server.model.User;
import com.alabelewe.Auth.Server.repository.UserRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import static org.springframework.security.config.Customizer.withDefaults;

@EnableWebSecurity
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(authorize -> authorize
                        // Allow anyone to access the public endpoint, login page, and register page
                        // .requestMatchers("/public/**", "/register", "/login").permitAll()
                        // Require authentication for all other requests
                        .anyRequest().authenticated()
                )
                .formLogin(withDefaults()); // Enable default form-based login

        return http.build();
    }

    @Bean
    UserDetailsService userDetailsService(UserRepository userRepository) {
        return userRepository::findByUsername;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public ApplicationRunner applicationRunner(PasswordEncoder passwordEncoder, UserRepository userRepository) {
        return args -> {
            userRepository.save(new User("admin", passwordEncoder.encode("password"), "ROLE_ADMIN"));
            userRepository.save(new User("user", passwordEncoder.encode("password"), "ROLE_USER"));
        };
    }
}
