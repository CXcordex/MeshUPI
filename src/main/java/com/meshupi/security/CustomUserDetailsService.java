package com.meshupi.security;

import com.meshupi.model.User;
import com.meshupi.model.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByVpa(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with VPA: " + username));

        return new org.springframework.security.core.userdetails.User(
                user.getVpa(),
                user.getPassword(),
                new ArrayList<>() // Empty authorities for now
        );
    }
}
