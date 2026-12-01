package com.example.bank.controllers;

import com.example.bank.commands.*;
import com.example.bank.dto.Requests;
import lombok.RequiredArgsConstructor;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/commands/accounts")
@RequiredArgsConstructor
public class AccountCommandController {

    private final CommandGateway commandGateway;

    @PostMapping("/add")
    public CompletableFuture<String> add(@RequestBody Requests.AddAccount r) {
        return commandGateway.send(new AddAccountCommand(UUID.randomUUID().toString(), r.initialBalance(), r.currency()));
    }

    @PostMapping("/credit")
    public CompletableFuture<String> credit(@RequestBody Requests.Operation r) {
        return commandGateway.send(new CreditAccountCommand(r.accountId(), r.amount()));
    }

    @PostMapping("/debit")
    public CompletableFuture<String> debit(@RequestBody Requests.Operation r) {
        return commandGateway.send(new DebitAccountCommand(r.accountId(), r.amount()));
    }

    @PutMapping("/updateStatus")
    public CompletableFuture<String> updateStatus(@RequestBody Requests.UpdateStatus r) {
        return commandGateway.send(new UpdateAccountStatusCommand(r.accountId(), r.status()));
    }
}
