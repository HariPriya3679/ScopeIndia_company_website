package com.example.scopeIndia.Controller;

import com.example.scopeIndia.Config.UserInfoDetails;
import com.example.scopeIndia.Model.ContactForm;
import com.example.scopeIndia.Model.Courses;
import com.example.scopeIndia.Model.EnrolledCourses;
import com.example.scopeIndia.Model.Student;
import com.example.scopeIndia.Repository.ContactRepository;
import com.example.scopeIndia.Repository.CourseRepository;
import com.example.scopeIndia.Repository.EnrolledCoursesRepository;
import com.example.scopeIndia.Repository.UserRepository;
import com.example.scopeIndia.Service.Userservice;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.*;

@Controller
public class StudentController {

    @Autowired
    private final Userservice userservice;
    @Autowired
    private final UserRepository userRepository;
    @Autowired
    private final CourseRepository courseRepository;

    @Autowired
    EnrolledCoursesRepository enrolledCoursesRepository;


    @Autowired
    JavaMailSender javaMailSender;

    @Autowired
    JavaMailSender mailSender;
    @Autowired
    ContactRepository contactRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public StudentController(Userservice userservice, UserRepository userRepository, CourseRepository courseRepository) {
        this.userservice = userservice;
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
    }

    @GetMapping("/")
    public String home() {
        return "user/home";
    }

    @GetMapping("/sessionStore")
    public String sessionStore(HttpSession session) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserInfoDetails) {
            UserInfoDetails userDetails = (UserInfoDetails) authentication.getPrincipal();
            session.setAttribute("userEmail", userDetails.getUsername());
        }

        return "redirect:/reset-password";
    }
    @GetMapping("/coursesView")
    public String viewCoursesPage(){
        return "user/courses";
    }
    @GetMapping("/about")
    public String viewAboutPage(){
        return "user/about1";
    }

    @GetMapping("/java")
    public String viewJavaPage(){
        return "user/python";
    }
    @GetMapping("/python")
    public String viewPythonPage(){
        return "user/python";
    }
    @GetMapping("/php")
    public String viewPhpPage(){
        return "user/php";
    }
    @GetMapping("/dotNet")
    public String viewdotNetPage(){
        return "user/DotNet";
    }
    @GetMapping("/mern")
    public String viewMernPage(){
        return "user/mern";
    }
    @GetMapping("/mean")
    public String viewMeanPage(){
        return "user/python";
    }
    @GetMapping("/flutter")
    public String viewFlutterPage(){
        return "user/python";
    }
    @GetMapping("/webDesigning")
    public String viewwebDesigningPage(){
        return "user/python";
    }
    @GetMapping("/uiDesigning")
    public String viewUiPage() {
        return "user/python";
    }






    @GetMapping("/reset-password")
    public String showResetPassForm(Model model, HttpSession session) {
        String studentEmail = (String) session.getAttribute("userEmail");

        if (studentEmail == null) {
            return "redirect:/login";
        }

        Optional<Student> student = userservice.getUserByEmail(studentEmail);
        if (student.isPresent()) {
            Student student1 = student.get();
            Boolean resetPassword = student1.isResetPassword();
            if (resetPassword) {
                System.out.println("redirecting to dashboard");
                return "redirect:/dashboard";

            } else {
                model.addAttribute("student", student1);
                System.out.println("redirecting to reset password");
                return "user/reset_password";
            }
        }

        return "/";
    }


    @PostMapping("/reset-password")
    public String handleResetPassword(
            @RequestParam("studentId") Long id,
            @RequestParam("password") String password,
            Model model) {
        userservice.updatePasswordById(id,password);
        Optional<Student> student=userservice.getUserById(id);
        if(student.isPresent()){
            Student student1= student.get();
            student1.setResetPassword(true);
            userRepository.save(student1);
        }

        model.addAttribute("message", "Password successfully updated");

        return "redirect:/dashboard";
    }

    @GetMapping("/courses/signup/{courseId}")
    public String signupCourse(@PathVariable("courseId") Long courseId, HttpSession httpSession,Model model) {
        String email = (String) httpSession.getAttribute("userEmail");
        Optional<Student> student = userservice.getUserByEmail(email);
        Optional<Courses> course = courseRepository.findById(courseId);
        if (student.isPresent() && course.isPresent()) {
            boolean exists = enrolledCoursesRepository.existsByStudentAndCourses(student.get(), course.get());
            if(!exists) {
                userservice.enrollStudentInCourse(student.get(), course.get());
            }
        }
        return "redirect:/dashboard";
    }


    @GetMapping("/dashboard")
    public String Dashboard(Model model, HttpSession session) {
        String email = (String) session.getAttribute("userEmail");
        if (email == null) {
            return "redirect:/";
        }
        Optional<Student> studentOptional = userservice.getUserByEmail(email);
        if (studentOptional.isPresent()) {
            String photo= Base64.getEncoder().encodeToString(studentOptional.get().getAvatar());
            Long id=studentOptional.get().getId();
            List<EnrolledCourses> enrollments = userservice.getEnrolledCoursesById(id);
            for (EnrolledCourses enrollment : enrollments) {
                Student student1 = enrollment.getStudent();
                Courses course1 = enrollment.getCourses();

                System.out.println("Student Name: " + student1.getFirstName());
                System.out.println("Course Title: " + course1.getCourseName());
                System.out.println("Enrolled on: " + enrollment.getDateEntrolled());
            }
            model.addAttribute("enrolledCourses", enrollments);
            model.addAttribute("studentDetails", studentOptional.get());
            model.addAttribute("photo",photo);
        } else {
            model.addAttribute("error", "user not found");
            return "error";
        }
        return "user/Dashboard";
    }

    @GetMapping("/register")
    public String createUserViewPage(Model model) {
        model.addAttribute("student", new Student());
        return "user/Registration";
    }

    @PostMapping("/register")
    public String createUser(@Valid @ModelAttribute("student") Student student,
                             BindingResult bindingResult,
                             @RequestParam("avatarFile") MultipartFile file,
                             HttpServletRequest request,
                             Model model) {

        if (bindingResult.hasErrors()) {
            System.out.println("Validation Errors: " + bindingResult.getAllErrors());
            return "user/Registration";
        }

        try {
            if (!file.isEmpty()) {
                student.setAvatar(file.getBytes());
                System.out.println("File uploaded: " + file.getOriginalFilename());
            } else {

                Optional<Student> existing = userservice.findById(student.getId());
                if (existing.isPresent()) {
                    student.setAvatar(existing.get().getAvatar());
                }
                System.out.println("No file uploaded.");
            }

            userservice.createAccount(student, getSiteUrl(request));
            System.out.println("Account created successfully and email sent.");
            return "redirect:/login";

        } catch (MessagingException | IOException e) {
            e.printStackTrace();
            model.addAttribute("errorMessage", "Failed to register: " + e.getMessage());
            return "user/Registration";
        }
    }
        @GetMapping("/login")
        public String loginview(){
        return "user/login";
        }


        @GetMapping("sendTempPassword")
        public String sendTempPassword(@RequestParam("email")String email, RedirectAttributes redirectAttributes,Model model){
            // generata a temporay password and send it via email
            Optional<Student> optionalStudent = userRepository.findByEmailAddress(email);
            if(optionalStudent.isPresent()) {
                Student student = optionalStudent.get();
                String from = "hariacd8@gmail.com";
                String alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
                StringBuilder sb = new StringBuilder();
                Random random = new Random();
                int length = 5;
                for(int i = 0; i < length; i++) {
                            int index = random.nextInt(alphabet.length());
                            char randomChar = alphabet.charAt(index);
                            sb.append(randomChar);
                        }
                String otp = sb.toString();
                SimpleMailMessage message = new SimpleMailMessage();
                message.setFrom(from);
                message.setTo(student.getEmailAddress());
                message.setText(otp);
                javaMailSender.send(message);
                System.out.println("email send");
                student.setPassword(passwordEncoder.encode(otp));
                student.setEnabled(true);
                student.setResetPassword(false);
                System.out.println(student.isResetPassword());
                userRepository.save(student);
                redirectAttributes.addAttribute("Message","Temporary password has been send to your registered Email");

                return "user/login";
            }else{
                redirectAttributes.addAttribute("errorMessage","Invalid User");
                return "user/login";
            }
        }


    @RequestMapping("/verify")
    public String verify(@RequestParam("code") String code, Model model) {
        if (userservice.verify(code)) {
            return "redirect:/";
        } else {
            model.addAttribute("message", "Verification failed. Invalid or expired code.");
            return "user/error";  // create a custom error page
        }
    }

    private String getSiteUrl(HttpServletRequest request) {
        String siteUrl = request.getRequestURL().toString();
        return siteUrl.replace(request.getServletPath(), "");
    }


@GetMapping("/changePassword")
public String showChangePasswordPage(@RequestParam("id") Long id, Model model) {
    Optional<Student> studentOpt = userservice.getUserById(id);
    if (studentOpt.isPresent()) {
        model.addAttribute("student", studentOpt.get());
        return "user/reset_password";
    } else {
        return "error";
    }}

    @GetMapping("/viewProfile/{id}")
    public String viewEditForm(@PathVariable Long id,Model model){
        Optional<Student> student=userservice.getUserById(id);
        if(student.isPresent()) {
            System.out.println("isPresent");
            Student studentLogged=student.get();
            model.addAttribute("student",studentLogged);
            return "user/EditForm";
        }
        return "/";
    }

   @GetMapping("/logout/{id}")
    public String logout(@PathVariable Long id,HttpSession session){
       System.out.println("logging out");
        Optional<Student> student=userservice.getUserById(id);
       if(student.isPresent()){
           session.invalidate();
        }
       return "user/login";

    }
    @PostMapping("/updateStudent/{id}")
    public String updateStudent(@PathVariable Long id,
                                @Valid @ModelAttribute("student") Student updatedStudent,
                                BindingResult bindingResult,
                                @RequestParam("avatarFile") MultipartFile file,
                                HttpServletRequest request,
                                Model model) {
        if (bindingResult.hasErrors()) {
            System.out.println("Validation Errors: " + bindingResult.getAllErrors());
            return "user/Registration";
        }

        try {
            if (!file.isEmpty()) {
                updatedStudent.setAvatar(file.getBytes());
                System.out.println("File uploaded: " + file.getOriginalFilename());
            } else {

                Optional<Student> existing = userservice.findById(updatedStudent.getId());
                if (existing.isPresent()) {
                    updatedStudent.setAvatar(existing.get().getAvatar());

                }

            }

            userservice.ups(updatedStudent,id);
            System.out.println("..");
            return "redirect:/";

        } catch (IOException e) {
            e.printStackTrace();
            model.addAttribute("errorMessage", "Failed to register: " + e.getMessage());
            return "user/dashboard";
        }
    }
    @GetMapping("/contact")
    public String showContactForm(Model model) {
        model.addAttribute("contactForm", new ContactForm());
        return "user/contact";
    }

    @PostMapping("/contact")
    public String handleContactSubmission(@ModelAttribute("contactForm") @Valid ContactForm form, BindingResult result,Model model) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            String to="hariacd8@gmail.com";
            helper.setFrom(to);
            helper.setTo(form.getEmail());
            helper.setSubject(form.getSubject());
            helper.setText(form.getMessage() , true);
            mailSender.send(message);
            System.out.println("email snd");
            model.addAttribute("send", "email sent");
            contactRepository.save(form);
        } catch (MessagingException e) {
            model.addAttribute("error", "email not sent");
            System.out.println(e.getMessage());
        }
        return "user/home";
    }

    }







