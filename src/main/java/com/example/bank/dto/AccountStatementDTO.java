package com.example.bank.dto;

import com.example.bank.entities.Account;
import com.example.bank.entities.AccountOperation;
import java.util.List;

public record AccountStatementDTO(Account account, List<AccountOperation> operations) {}
