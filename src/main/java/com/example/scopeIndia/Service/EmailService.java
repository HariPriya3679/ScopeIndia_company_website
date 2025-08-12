package com.example.scopeIndia.Service;

import com.example.scopeIndia.DTO.ContactForm;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    public void sendContactEmail(ContactForm form,Model model) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            String from="hariacd8@gmail.com";
            helper.setFrom(from);
            helper.setTo(form.getEmail());
            helper.setSubject(form.getSubject());
            helper.setText(form.getMessage() , true);
            mailSender.send(message);
            System.out.println("email serndc");
            model.addAttribute("send", "email sent");
        } catch (MessagingException e) {
            model.addAttribute("error", "email not sent");
            System.out.println("not send" + e.getMessage());
        }
}}
