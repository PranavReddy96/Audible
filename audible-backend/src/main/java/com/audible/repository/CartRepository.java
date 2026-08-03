package com.audible.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.audible.entity.Cart;
import com.audible.entity.Customer;

public interface CartRepository extends JpaRepository<Cart, Long> {

    Optional<Cart> findByCustomer(Customer customer);
}

