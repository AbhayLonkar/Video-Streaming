
package com.abhay.videostreaming.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final String adminUsername;
    private final String adminPassword;
    private final PasswordEncoder passwordEncoder;

    public CustomUserDetailsService(
            @Value("${app.admin.username}") String adminUsername,
            @Value("${app.admin.password}") String adminPassword,
            PasswordEncoder passwordEncoder) {

        this.adminUsername = adminUsername;
        this.adminPassword = adminPassword;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        if (!adminUsername.equals(username)) {
            throw new UsernameNotFoundException("Admin not found");
        }

        return User.builder()
                .username(adminUsername)
                .password(passwordEncoder.encode(
                        adminPassword))
                .roles("ADMIN")
                .build();
    }
}
