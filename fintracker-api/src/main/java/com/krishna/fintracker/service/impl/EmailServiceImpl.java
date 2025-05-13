package com.krishna.fintracker.service.impl;

import com.krishna.fintracker.entity.User;
import com.krishna.fintracker.service.EmailService;
import freemarker.template.Configuration;
import freemarker.template.Template;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.ui.freemarker.FreeMarkerTemplateUtils;

import java.nio.charset.StandardCharsets;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;
    private final Configuration freemarkerConfig;

    @Value("${app.email.sender-address}")
    private String senderAddress;

    @Value("${app.email.verification-subject}")
    private String verificationSubject;

    @Value("${app.email.password-reset-subject}")
    private String passwordResetSubject;

    @Override
    @Async
    public void sendVerificationEmail(User user, String verificationUrl) {
        try {
            Map<String, Object> model = Map.of(
                "firstName", user.getFirstName(),
                "verificationUrl", verificationUrl
            );
            String content = renderTemplate("email-verification.ftl", model);
            sendEmail(user.getEmail(), verificationSubject, content);
            log.info("Verification email sent to: {}", user.getEmail());
        } catch (Exception e) {
            log.error("Failed to send verification email to {}: {}", user.getEmail(), e.getMessage());
        }
    }

    @Override
    @Async
    public void sendPasswordResetEmail(User user, String resetUrl) {
        try {
            Map<String, Object> model = Map.of(
                "firstName", user.getFirstName(),
                "resetUrl", resetUrl
            );
            String content = renderTemplate("password-reset.ftl", model);
            sendEmail(user.getEmail(), passwordResetSubject, content);
            log.info("Password reset email sent to: {}", user.getEmail());
        } catch (Exception e) {
            log.error("Failed to send password reset email to {}: {}", user.getEmail(), e.getMessage());
        }
    }

    private void sendEmail(String to, String subject, String content) throws Exception {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, StandardCharsets.UTF_8.name());
        helper.setFrom(senderAddress, "FinTracker");
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(content, true);
        mailSender.send(message);
    }

    private String renderTemplate(String templateName, Map<String, Object> model) throws Exception {
        Template template = freemarkerConfig.getTemplate(templateName);
        return FreeMarkerTemplateUtils.processTemplateIntoString(template, model);
    }
}
