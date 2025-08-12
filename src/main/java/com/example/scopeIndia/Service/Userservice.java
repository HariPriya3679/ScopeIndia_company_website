package com.example.scopeIndia.Service;

import com.example.scopeIndia.Model.Courses;
import com.example.scopeIndia.Model.EnrolledCourses;
import com.example.scopeIndia.Model.Student;
import com.example.scopeIndia.Repository.EnrolledCoursesRepository;
import com.example.scopeIndia.Repository.UserRepository;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;

import java.io.UnsupportedEncodingException;
import java.util.*;

@Service
public class Userservice {
    @Autowired
    JavaMailSender javaMailSender;

    @Autowired
    UserRepository userRepository;

   @Autowired
    EnrolledCoursesRepository enrolledCoursesRepository;

    private final PasswordEncoder passwordEncoder;


    @Autowired
    public Userservice(JavaMailSender javaMailSender,
                       UserRepository userRepository,
                       PasswordEncoder passwordEncoder) {
        this.javaMailSender = javaMailSender;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Student sendOtp(Student student, String otp, Model model) {
        if (student != null) {
            student.setOtp(new Random(5).toString());
            String from = "hariacd8@gmail.com";
            String to = student.getEmailAddress();
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(from);
            message.setTo(to);
            message.setText(otp.toString());
            javaMailSender.send(message);
            System.out.println("otp send");


        } else {
            model.addAttribute("error", "Email not found");
            System.out.println("email not found");
        }
        return student;
    }


    public Student createAccount(Student student, String siteUrl) throws MessagingException, UnsupportedEncodingException {
        // Encode password
//        student.setPassword(passwordEncoder.encode(student.getPassword()));
        student.setEnabled(false);

        // Generate and set verification code
        String verificationCode = UUID.randomUUID().toString();
        student.setVerificationCode(verificationCode);



        // Send verification email
        sendVerificationEmail(student, siteUrl);
        return userRepository.save(student);
    }

    private void sendVerificationEmail(Student student, String siteUrl) throws MessagingException, UnsupportedEncodingException {
        String recipientEmail = student.getEmailAddress();
        String senderEmail = "hariacd8@gmail.com";  // Replace with your actual sender email
        String senderName = "Scope India";
        String subject = "Verify Your Registration";

        // Email content
        String content = "Dear [[name]],<br>"
                + "Please click the link below to verify your email address:<br>"
                + "<h3><a href=\"[[url]]\" target=\"_blank\">VERIFY</a></h3>"
                + "Thank you,<br>Scope India Team";

        // Replace placeholders
        content = content.replace("[[name]]", student.getFirstName()); // Make sure `getName()` exists
        String verificationUrl = siteUrl + "/verify?code=" + student.getVerificationCode();
        content = content.replace("[[url]]", verificationUrl);

        // Prepare message
        MimeMessage message = javaMailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true);

        helper.setFrom(senderEmail, senderName);
        helper.setTo(recipientEmail);
        helper.setSubject(subject);
        helper.setText(content, true); // true = HTML

        // Send email
        javaMailSender.send(message);
        System.out.println("Verification email sent to: " + recipientEmail);
    }

    public boolean verify(String verificationCode) {
        Student student = userRepository.findByVerificationCode(verificationCode);

        if (student == null || student.isEnabled()) {
            return false;
        }
        student.setVerificationCode(null);
        student.setEnabled(true);
        userRepository.save(student);
        return true;
    }
    public void updatePasswordById(Long id,String password) {
        Student student = userRepository.findById(id).orElseThrow();
        student.setPassword(passwordEncoder.encode(password));
        userRepository.save(student);
    }

    public Optional<Student> getUserByEmail(String emailAddress) {
        return userRepository.findByEmailAddress(emailAddress);
    }

    public Student courseUpdated(String emailAddress, Student studentdata) {
//        Optional<Student> optionalStudent = userRepository.findByEmailAddress(emailAddress);

        if (userRepository.existsByEmailAddress(emailAddress)) {
            studentdata.setEmailAddress(emailAddress);
            return userRepository.save(studentdata);

        }
        return null;
    }


    public Optional<Student> getCourseById(Long courseId) {
       return userRepository.findById(courseId);

    }
    public void enrollStudentInCourse(Student student, Courses course) {
//        boolean alreadyEnrolled = enrolledCoursesRepository.existsByStudentAndCourses(student,course);
//        if (!alreadyEnrolled) {
            EnrolledCourses enrollment = new EnrolledCourses();
            enrollment.setStudent(student);
            enrollment.setCourses(course);
            enrolledCoursesRepository.save(enrollment);
//        }
    }

    public List<EnrolledCourses> getEnrolledCourses() {
        return enrolledCoursesRepository.findAll();
    }



    public List<EnrolledCourses> getEnrolledCoursesById(Long id) {
        return enrolledCoursesRepository.findAllByStudentId(id);
    }


    public Optional<Student> findById(Long id) {
        return userRepository.findById(id);

    }

    public Optional<Student> getUserById(Long id) {
      return  userRepository.findById(id);

    }



    public void updateStudent(Long id, Student updatedStudent) {
        Optional<Student> existingStudentOpt = userRepository.findById(id);

        if (existingStudentOpt.isPresent()) {
            Student existing = existingStudentOpt.get();

//            existing.setFirstName(updatedStudent.getFirstName());
//            existing.setLastName(updatedStudent.getLastName());
//            existing.setGender(updatedStudent.getGender());
//            existing.setDob(updatedStudent.getDob());
//            existing.setEmailAddress(updatedStudent.getEmailAddress());
//            existing.setPhoneNumber(updatedStudent.getPhoneNumber());
//            existing.setCountry(updatedStudent.getCountry());
//            existing.setState(updatedStudent.getState());
//            existing.setCity(updatedStudent.getCity());
//            existing.setHobbies(updatedStudent.getHobbies());
//
            if (updatedStudent.getAvatar() != null && updatedStudent.getAvatar().length > 0) {
                existing.setAvatar(updatedStudent.getAvatar());
            }

            userRepository.save(existing);
        } else {
            throw new RuntimeException("Student not found with ID: " + id);
        }
    }

    public Student ups(@Valid Student updatedStudent, Long id) {
        if(userRepository.existsById(id)){
            updatedStudent.setId(id);
            return userRepository.save(updatedStudent);
        }

        return updatedStudent;
    }
}


