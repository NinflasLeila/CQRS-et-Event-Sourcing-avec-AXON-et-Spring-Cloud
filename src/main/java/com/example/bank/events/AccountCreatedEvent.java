package com.example.bank.events;

import com.example.bank.enums.AccountStatus;

public record AccountCreatedEvent(String id, double initialBalance, String currency, AccountStatus status) {}
