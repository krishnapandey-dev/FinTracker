package com.krishna.fintracker.service;

import com.krishna.fintracker.entity.User;
import org.springframework.scheduling.annotation.Async;

public interface EmailService {

    @Async
    void sendVerificationEmail(User user, String verificationUrl);

    @Async
    void sendPasswordResetEmail(User user, String resetUrl);
}
