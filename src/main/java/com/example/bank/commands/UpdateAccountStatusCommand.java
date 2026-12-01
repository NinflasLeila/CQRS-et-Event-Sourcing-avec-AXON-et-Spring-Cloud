package com.example.bank.commands;

import com.example.bank.enums.AccountStatus;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record UpdateAccountStatusCommand(@TargetAggregateIdentifier String id, AccountStatus status) {}
