package com.audible.service;

import com.audible.dto.AuthResponseDto;
import com.audible.dto.ChangePasswordRequest;
import com.audible.dto.CustomerDto;
import com.audible.dto.ForgotPasswordRequest;
import com.audible.dto.LoginRequest;
import com.audible.dto.RegisterRequest;
import com.audible.exception.AudibleException;

public interface CustomerService {

    CustomerDto register(RegisterRequest request)throws AudibleException;

    AuthResponseDto login(LoginRequest request)throws AudibleException;

    CustomerDto viewProfile(Long customerId)throws AudibleException;

    void changePassword(ChangePasswordRequest request)throws AudibleException;

    void forgotPassword(ForgotPasswordRequest request)throws AudibleException;
}

