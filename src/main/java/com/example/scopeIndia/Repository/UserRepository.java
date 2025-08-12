package com.example.scopeIndia.Repository;

import com.example.scopeIndia.Model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
@Repository
public interface UserRepository extends JpaRepository<Student,Long> {
    Optional<Student> findByEmailAddress(String emailAddress);
    Student findByVerificationCode(String verificationCode);


    boolean existsByEmailAddress(String emailAddress);
}




