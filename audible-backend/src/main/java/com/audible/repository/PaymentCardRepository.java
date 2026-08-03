package com.audible.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.audible.entity.Customer;
import com.audible.entity.PaymentCard;

public interface PaymentCardRepository extends JpaRepository<PaymentCard, Long> {

    List<PaymentCard> findByCustomer(Customer customer);

    Optional<PaymentCard> findByTokenizedNumber(String tokenizedNumber);
}

