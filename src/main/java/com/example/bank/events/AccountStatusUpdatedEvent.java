package com.example.bank.events;

import com.example.bank.enums.AccountStatus;

public record AccountStatusUpdatedEvent(String id, AccountStatus status) {}
