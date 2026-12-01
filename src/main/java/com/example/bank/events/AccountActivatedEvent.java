package com.example.bank.events;

import com.example.bank.enums.AccountStatus;

public record AccountActivatedEvent(String id, AccountStatus status) {}
