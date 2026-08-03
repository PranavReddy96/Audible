package com.audible.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.audible.entity.Customer;
import com.audible.entity.LibraryEntry;

public interface LibraryEntryRepository extends JpaRepository<LibraryEntry, Long> {

    List<LibraryEntry> findByCustomer(Customer customer);
}

