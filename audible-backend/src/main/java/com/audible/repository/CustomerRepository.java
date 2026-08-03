package com.audible.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.audible.entity.Customer;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Optional<Customer> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);
}

