package com.example.scopeIndia.Repository;

import com.example.scopeIndia.DTO.ContactForm;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContactRepository extends JpaRepository<ContactForm, Long> {

}
