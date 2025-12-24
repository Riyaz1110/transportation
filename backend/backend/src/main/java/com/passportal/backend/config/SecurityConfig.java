package com.passportal.backend.config;

import com.passportal.backend.repository.StudentRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(StudentRepository studentRepository) {
        return studentId -> {
            // First, try to find a student
            var student = studentRepository.findByStudentId(studentId);
            if (student.isPresent()) {
                var s = student.get();
                return User.withUsername(s.getStudentId())
                        .password(s.getPassword())
                        .roles("STUDENT")
                        .build();
            }

            // If not a student, check if it's the admin
            if ("admin".equals(studentId)) {
                return User.withUsername("admin")
                        .password(passwordEncoder().encode("admin123"))
                        .roles("ADMIN")
                        .build();
            }

            throw new UsernameNotFoundException("User not found: " + studentId);
        };
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable()) // Disable CSRF
                .headers(headers -> // Allow H2 console frames
                        headers.frameOptions(frameOptions -> frameOptions.sameOrigin())
                )
                .authorizeHttpRequests(auth -> auth
                        // Allow registration and H2 console
                        .requestMatchers("/api/auth/register", "/h2-console/**").permitAll()
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        // Secure the student endpoints
                        .requestMatchers("/api/student/status", "/api/student/apply").hasRole("STUDENT")
                        .anyRequest().authenticated()
                )
                .httpBasic(Customizer.withDefaults()); // Use default settings for HTTP Basic

        return http.build();
    }
}