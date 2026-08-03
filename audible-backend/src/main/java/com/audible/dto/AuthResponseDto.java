package com.audible.dto;

public class AuthResponseDto {
    private String token;
    private CustomerDto customer;
    private boolean circuitBreakerOpen;
    private long cooldownSecondsLeft;

    public AuthResponseDto() {
    }

    public AuthResponseDto(String token, CustomerDto customer, boolean circuitBreakerOpen, long cooldownSecondsLeft) {
        this.token = token;
        this.customer = customer;
        this.circuitBreakerOpen = circuitBreakerOpen;
        this.cooldownSecondsLeft = cooldownSecondsLeft;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public CustomerDto getCustomer() {
        return customer;
    }

    public void setCustomer(CustomerDto customer) {
        this.customer = customer;
    }

    public boolean isCircuitBreakerOpen() {
        return circuitBreakerOpen;
    }

    public void setCircuitBreakerOpen(boolean circuitBreakerOpen) {
        this.circuitBreakerOpen = circuitBreakerOpen;
    }

    public long getCooldownSecondsLeft() {
        return cooldownSecondsLeft;
    }

    public void setCooldownSecondsLeft(long cooldownSecondsLeft) {
        this.cooldownSecondsLeft = cooldownSecondsLeft;
    }
}

