package com.krishna.fintracker.security;

import com.krishna.fintracker.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

/**
 * UserDetailsService implementation that loads users by their public userId (not email).
 * JWT tokens carry the userId as their subject, not the email, for better security.
 */
@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    /**
     * Loads a user by userId (the JWT subject field).
     *
     * @param userId the public user identifier stored in JWT
     * @return UserDetails with userId as the username principal
     */
    @Override
    public UserDetails loadUserByUsername(String userId) throws UsernameNotFoundException {
        var user = userRepository.findByUserId(userId)
            .orElseThrow(() -> new UsernameNotFoundException("User not found with userId: " + userId));

        return new org.springframework.security.core.userdetails.User(
            user.getUserId(),
            user.getEncryptedPassword(),
            Collections.emptyList()
        );
    }
}
