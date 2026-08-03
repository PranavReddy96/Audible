package com.audible.controller;

import com.audible.dto.AuthResponseDto;
import com.audible.dto.ChangePasswordRequest;
import com.audible.dto.CustomerDto;
import com.audible.dto.ForgotPasswordRequest;
import com.audible.dto.LoginRequest;
import com.audible.dto.RegisterRequest;
import com.audible.exception.AudibleException;
import com.audible.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.beans.factory.annotation.Autowired;

@RestController
@RequestMapping("/customer")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    @PostMapping("/register")
    public ResponseEntity<CustomerDto> register(@Valid @RequestBody RegisterRequest request) throws AudibleException {
        return ResponseEntity.ok(customerService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDto> login(@Valid @RequestBody LoginRequest request) throws AudibleException {
        return ResponseEntity.ok(customerService.login(request));
    }

    @GetMapping("/view-profile/{customerId}")
    public ResponseEntity<CustomerDto> viewProfile(@PathVariable Long customerId) throws AudibleException {
        return ResponseEntity.ok(customerService.viewProfile(customerId));
    }

    @PutMapping("/change-password")
    public ResponseEntity<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request) throws AudibleException {
        customerService.changePassword(request);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/forgot-password")
    public ResponseEntity<Void> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) throws AudibleException {
        customerService.forgotPassword(request);
        return ResponseEntity.ok().build();
    }
}

