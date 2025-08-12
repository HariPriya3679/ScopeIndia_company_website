package com.example.scopeIndia.Controller;

import com.example.scopeIndia.DTO.ContactForm;
import com.example.scopeIndia.Repository.ContactRepository;
import com.example.scopeIndia.Service.EmailService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class ContactController {



    }
//        if (result.hasErrors()) {
//            result.getFieldErrors().forEach(error -> {
//                System.out.println("Field: " + error.getField());
//                System.out.println("Rejected Value: " + error.getRejectedValue());
//                System.out.println("Error Message: " + error.getDefaultMessage());
//                System.out.println("------");
//            });
//            return "user/contact";
//        }

//        emailService.sendContactEmail(form,model);
//        model.addAttribute("message", "Your message has been sent successfully!");

//        return "user/home";
//    }

//}
