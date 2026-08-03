package com.audible.service.impl;

import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import com.audible.dto.AuthResponseDto;
import com.audible.dto.ChangePasswordRequest;
import com.audible.dto.CustomerDto;
import com.audible.dto.ForgotPasswordRequest;
import com.audible.dto.LoginRequest;
import com.audible.dto.RegisterRequest;
import com.audible.entity.Customer;
import com.audible.entity.LoginAttempt;
import com.audible.repository.CustomerRepository;
import com.audible.repository.LoginAttemptRepository;
import com.audible.service.CustomerService;

import java.time.OffsetDateTime;
import java.util.List;

import com.audible.exception.AudibleException;

@Service
@Transactional
public class CustomerServiceImpl implements CustomerService {

    private static final Logger log = LoggerFactory.getLogger(CustomerServiceImpl.class);

    @Autowired
    private CustomerRepository customerRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private LoginAttemptRepository loginAttemptRepository;

    @Override
    public CustomerDto register(RegisterRequest request) throws AudibleException {
        Assert.notNull(request, "Register request must not be null");

        // Verify passwords match
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new AudibleException("error.password.mismatch");
        }

        if (customerRepository.existsByUsername(request.getUsername())) {
            throw new AudibleException("error.duplicate.username");
        }
        if (customerRepository.existsByEmail(request.getEmail())) {
            throw new AudibleException("error.duplicate.email");
        }

        Customer customer = new Customer();
        customer.setFullName(request.getFullName());
        customer.setEmail(request.getEmail());
        customer.setUsername(request.getUsername());
        customer.setPasswordHash(passwordEncoder.encode(request.getPassword()));

        Customer saved = customerRepository.save(customer);
        log.info("Customer {} registered successfully", saved.getId());
        return modelMapper.map(saved, CustomerDto.class);
    }

    @Override
    public AuthResponseDto login(LoginRequest request) throws AudibleException {
        Assert.notNull(request, "Login request must not be null");

        // Find customer
        Customer customer = customerRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new AudibleException("error.invalid.credentials"));

        // CHECK CIRCUIT BREAKER - Count failed attempts in last 1 minute
        OffsetDateTime oneMinuteAgo = OffsetDateTime.now().minusMinutes(1);
        List<LoginAttempt> recentFailedAttempts = loginAttemptRepository
                .findByCustomerAndSuccessFalseAndAttemptedAtAfter(customer, oneMinuteAgo);

        if (recentFailedAttempts.size() >= 3) {
            // Find the latest failed attempt to calculate cooldown
            LoginAttempt latestFailed = recentFailedAttempts.stream()
                    .max(java.util.Comparator.comparing(LoginAttempt::getAttemptedAt))
                    .orElseThrow();

            long secondsLeft = java.time.temporal.ChronoUnit.SECONDS.between(
                    OffsetDateTime.now(),
                    latestFailed.getAttemptedAt().plusMinutes(1));

            if (secondsLeft > 0) {
                AuthResponseDto response = new AuthResponseDto();
                response.setCircuitBreakerOpen(true);
                response.setCooldownSecondsLeft((int) secondsLeft);
                throw new AudibleException("error.account.locked");
            }
        }

        // Verify password
        if (!passwordEncoder.matches(request.getPassword(), customer.getPasswordHash())) {
            // LOG FAILED ATTEMPT
            LoginAttempt failedAttempt = new LoginAttempt();
            failedAttempt.setCustomer(customer);
            failedAttempt.setSuccess(false);
            failedAttempt.setAttemptedAt(OffsetDateTime.now());
            loginAttemptRepository.save(failedAttempt);

            throw new AudibleException("error.invalid.credentials");
        }

        // LOG SUCCESSFUL ATTEMPT
        LoginAttempt successAttempt = new LoginAttempt();
        successAttempt.setCustomer(customer);
        successAttempt.setSuccess(true);
        successAttempt.setAttemptedAt(OffsetDateTime.now());
        loginAttemptRepository.save(successAttempt);

        // Clear old failed attempts on successful login
        loginAttemptRepository.deleteByCustomerAndSuccessFalse(customer);

        // Return success response
        AuthResponseDto response = new AuthResponseDto();
        response.setCustomer(modelMapper.map(customer, CustomerDto.class));
        response.setToken("demo-token-" + customer.getId());
        response.setCircuitBreakerOpen(false);
        response.setCooldownSecondsLeft(0);
        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerDto viewProfile(Long customerId) throws AudibleException {
        return customerRepository.findById(customerId)
                .map(entity -> modelMapper.map(entity, CustomerDto.class))
                .orElseThrow(() -> new AudibleException("error.customer.notfound"));
    }

    @Override
    public void changePassword(ChangePasswordRequest request) throws AudibleException {
        Assert.notNull(request, "Change password request must not be null");
        Customer customer = customerRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new AudibleException("error.customer.notfound"));

        // Verify old password
        if (!passwordEncoder.matches(request.getOldPassword(), customer.getPasswordHash())) {
            throw new AudibleException("error.old.password.incorrect");
        }

        // Verify confirm password
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new AudibleException("error.password.mismatch");
        }

        // Verify new password is different from old
        if (passwordEncoder.matches(request.getNewPassword(), customer.getPasswordHash())) {
            throw new AudibleException("error.password.mismatch");
        }

        customer.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        customerRepository.save(customer);
        log.info("Password changed for customer {}", customer.getId());
    }

    @Override
    public void forgotPassword(ForgotPasswordRequest request) throws AudibleException {
        Assert.notNull(request, "Forgot password request must not be null");
        Customer customer = customerRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new AudibleException("error.customer.notfound"));
        customer.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        customerRepository.save(customer);
        log.info("Customer {} reset password via forgot password flow", customer.getId());
    }
}
