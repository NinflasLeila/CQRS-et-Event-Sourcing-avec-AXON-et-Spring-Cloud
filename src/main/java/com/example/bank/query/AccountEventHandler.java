package com.example.bank.query;

import com.example.bank.entities.Account;
import com.example.bank.entities.AccountOperation;
import com.example.bank.enums.OperationType;
import com.example.bank.events.*;
import com.example.bank.queries.WatchAccountQuery;
import com.example.bank.repositories.AccountOperationRepository;
import com.example.bank.repositories.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.springframework.stereotype.Component;
import java.util.Date;

@Component
@RequiredArgsConstructor
public class AccountEventHandler {

    private final AccountRepository accountRepository;
    private final AccountOperationRepository operationRepository;
    private final QueryUpdateEmitter queryUpdateEmitter;

    @EventHandler
    public void on(AccountCreatedEvent e) {
        accountRepository.save(new Account(e.id(), e.initialBalance(), e.currency(), e.status()));
    }

    @EventHandler
    public void on(AccountActivatedEvent e) {
        Account a = accountRepository.findById(e.id()).orElseThrow();
        a.setStatus(e.status());
        accountRepository.save(a);
    }

    @EventHandler
    public void on(AccountStatusUpdatedEvent e) {
        Account a = accountRepository.findById(e.id()).orElseThrow();
        a.setStatus(e.status());
        accountRepository.save(a);
    }

    @EventHandler
    public void on(AccountCreditedEvent e) {
        Account a = accountRepository.findById(e.id()).orElseThrow();
        a.setBalance(a.getBalance() + e.amount());
        accountRepository.save(a);
        pushOperation(e.id(), e.amount(), OperationType.CREDIT);
    }

    @EventHandler
    public void on(AccountDebitedEvent e) {
        Account a = accountRepository.findById(e.id()).orElseThrow();
        a.setBalance(a.getBalance() - e.amount());
        accountRepository.save(a);
        pushOperation(e.id(), e.amount(), OperationType.DEBIT);
    }

    private void pushOperation(String accountId, double amount, OperationType type) {
        AccountOperation op = operationRepository.save(new AccountOperation(null, new Date(), amount, type, accountId));
        // Temps reel : on pousse l'operation vers les clients qui "watch" ce compte
        queryUpdateEmitter.emit(WatchAccountQuery.class, q -> q.accountId().equals(accountId), op);
    }
}
