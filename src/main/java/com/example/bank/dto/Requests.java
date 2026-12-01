package com.example.bank.dto;

import com.example.bank.enums.AccountStatus;

public class Requests {
    public record AddAccount(double initialBalance, String currency) {}
    public record Operation(String accountId, double amount) {}
    public record UpdateStatus(String accountId, AccountStatus status) {}
}
