package com.krishna.fintracker.repository;

import com.krishna.fintracker.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    Optional<User> findByUserId(String userId);

    Optional<User> findByEmailVerificationToken(String token);

    boolean existsByEmail(String email);
}
