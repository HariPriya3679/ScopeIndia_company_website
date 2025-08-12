package com.example.scopeIndia.Repository;

import com.example.scopeIndia.Model.ContactForm;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContactRepository extends JpaRepository<ContactForm, Long> {

}
