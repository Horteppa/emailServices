package com.sty.svc.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

@Service
public class MailServiceImpl implements MailService {

    private final JavaMailSender mailSender;
    private final String fromAddress;
    private final String toAddress;
    private final String ccAddresses;

    public MailServiceImpl(
            JavaMailSender mailSender,
            @Value("${app.mail.from}") String fromAddress,
            @Value("${app.mail.to}") String toAddress,
            @Value("${app.mail.cc:}") String ccAddresses
    ) {
        this.mailSender = mailSender;
        this.fromAddress = fromAddress;
        this.toAddress = toAddress;
        this.ccAddresses = ccAddresses;
    }

    @Override
    public String sendEmail() {
        String body = renderTemplate(
                "templates/basic-email.html",
                Map.of(
                        "name", "Customer",
                        "message", "Thanks for trying Satya Service. Your account is ready.",
                        "signature", "Satya Service Team"
                )
        );

        MimeMessage message = mailSender.createMimeMessage();
        try {
            MimeMessageHelper helper = new MimeMessageHelper(message, "UTF-8");
            helper.setFrom(fromAddress);
            helper.setTo(toAddress);
            helper.setSubject("Welcome to Satya Service");
            if (ccAddresses != null && !ccAddresses.isBlank()) {
                helper.setCc(splitAddresses(ccAddresses));
            }
            helper.setText(body, true);
            mailSender.send(message);
            return "{\"status\":\"sent\"}";
        } catch (MessagingException ex) {
            return "{\"status\":\"failed\",\"error\":\"" + ex.getMessage() + "\"}";
        }
    }

    private String renderTemplate(String resourcePath, Map<String, String> tokens) {
        ClassPathResource resource = new ClassPathResource(resourcePath);
        try {
            String template = new String(resource.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            String rendered = template;
            for (Map.Entry<String, String> entry : new HashMap<>(tokens).entrySet()) {
                rendered = rendered.replace("{{" + entry.getKey() + "}}", entry.getValue());
            }
            return rendered;
        } catch (IOException ex) {
            throw new IllegalStateException("Unable to load email template: " + resourcePath, ex);
        }
    }

    private String[] splitAddresses(String addresses) {
        return addresses.split("\\s*,\\s*");
    }
}
