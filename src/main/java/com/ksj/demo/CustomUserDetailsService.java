package com.ksj.demo;

import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;
    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {
        return userRepository.findByUsername(username)
            .map(u -> {
                String role = (u.getRole() == null) ? "ROLE_USER" : u.getRole();
                String roleWithoutPrefix = role.startsWith("ROLE_") ? role.substring(5) : role;
                return org.springframework.security.core.userdetails.User.builder()
                    .username(u.getUsername())
                    .password(u.getPassword())
                    .roles(roleWithoutPrefix)
                    .build();
            })
            .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    }
}

