package com.audible.repository;

import com.audible.entity.Customer;
import com.audible.entity.LoginAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;

@Repository
public interface LoginAttemptRepository extends JpaRepository<LoginAttempt, Long> {
    List<LoginAttempt> findByCustomerAndSuccessFalseAndAttemptedAtAfter(Customer customer, OffsetDateTime after);

    void deleteByCustomerAndSuccessFalse(Customer customer);
}
