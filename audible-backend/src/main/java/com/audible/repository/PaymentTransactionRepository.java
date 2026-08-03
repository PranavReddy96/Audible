package com.audible.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.audible.entity.Customer;
import com.audible.entity.PaymentTransaction;

public interface PaymentTransactionRepository extends JpaRepository<PaymentTransaction, Long> {

    List<PaymentTransaction> findByCustomer(Customer customer);
}

