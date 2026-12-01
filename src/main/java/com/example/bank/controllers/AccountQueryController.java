package com.example.bank.controllers;

import com.example.bank.dto.AccountStatementDTO;
import com.example.bank.entities.Account;
import com.example.bank.entities.AccountOperation;
import com.example.bank.queries.*;
import lombok.RequiredArgsConstructor;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.axonframework.queryhandling.SubscriptionQueryResult;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/query/accounts")
@RequiredArgsConstructor
public class AccountQueryController {

    private final QueryGateway queryGateway;

    @GetMapping("/all")
    public CompletableFuture<List<Account>> all() {
        return queryGateway.query(new GetAllAccountsQuery(), ResponseTypes.multipleInstancesOf(Account.class));
    }

    @GetMapping("/statement/{id}")
    public CompletableFuture<AccountStatementDTO> statement(@PathVariable String id) {
        return queryGateway.query(new GetAccountStatementQuery(id), ResponseTypes.instanceOf(AccountStatementDTO.class));
    }

    // Flux SSE : historique puis nouvelles operations en direct
    @GetMapping(value = "/watch/{id}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<AccountOperation> watch(@PathVariable String id) {
        SubscriptionQueryResult<List<AccountOperation>, AccountOperation> result = queryGateway.subscriptionQuery(
                new WatchAccountQuery(id),
                ResponseTypes.multipleInstancesOf(AccountOperation.class),
                ResponseTypes.instanceOf(AccountOperation.class));
        return result.initialResult()
                .flatMapMany(Flux::fromIterable)
                .concatWith(result.updates())
                .doFinally(s -> result.close());
    }
}
