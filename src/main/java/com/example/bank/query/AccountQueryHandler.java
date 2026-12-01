package com.example.bank.query;

import com.example.bank.dto.AccountStatementDTO;
import com.example.bank.entities.Account;
import com.example.bank.entities.AccountOperation;
import com.example.bank.queries.*;
import com.example.bank.repositories.AccountOperationRepository;
import com.example.bank.repositories.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
@RequiredArgsConstructor
public class AccountQueryHandler {

    private final AccountRepository accountRepository;
    private final AccountOperationRepository operationRepository;

    @QueryHandler
    public List<Account> on(GetAllAccountsQuery q) {
        return accountRepository.findAll();
    }

    @QueryHandler
    public AccountStatementDTO on(GetAccountStatementQuery q) {
        Account account = accountRepository.findById(q.accountId()).orElseThrow();
        return new AccountStatementDTO(account, operationRepository.findByAccountIdOrderByIdAsc(q.accountId()));
    }

    // Etat initial du flux temps reel : l'historique existant
    @QueryHandler
    public List<AccountOperation> on(WatchAccountQuery q) {
        return operationRepository.findByAccountIdOrderByIdAsc(q.accountId());
    }
}
