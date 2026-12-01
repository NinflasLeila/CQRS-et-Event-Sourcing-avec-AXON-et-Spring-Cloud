package com.example.bank.aggregates;

import com.example.bank.commands.*;
import com.example.bank.enums.AccountStatus;
import com.example.bank.events.*;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

@Aggregate
public class AccountAggregate {

    @AggregateIdentifier
    private String accountId;
    private double balance;
    private AccountStatus status;

    public AccountAggregate() {}

    // ---------- Fonction de decision ----------
    @CommandHandler
    public AccountAggregate(AddAccountCommand cmd) {
        if (cmd.initialBalance() < 0) throw new IllegalArgumentException("Le solde initial doit etre positif");
        AggregateLifecycle.apply(new AccountCreatedEvent(cmd.id(), cmd.initialBalance(), cmd.currency(), AccountStatus.CREATED));
        AggregateLifecycle.apply(new AccountActivatedEvent(cmd.id(), AccountStatus.ACTIVATED));
    }

    @CommandHandler
    public void handle(CreditAccountCommand cmd) {
        if (status != AccountStatus.ACTIVATED) throw new IllegalStateException("Le compte n'est pas active");
        if (cmd.amount() <= 0) throw new IllegalArgumentException("Montant invalide");
        AggregateLifecycle.apply(new AccountCreditedEvent(cmd.id(), cmd.amount()));
    }

    @CommandHandler
    public void handle(DebitAccountCommand cmd) {
        if (status != AccountStatus.ACTIVATED) throw new IllegalStateException("Le compte n'est pas active");
        if (cmd.amount() <= 0) throw new IllegalArgumentException("Montant invalide");
        if (balance < cmd.amount()) throw new IllegalStateException("Solde insuffisant");
        AggregateLifecycle.apply(new AccountDebitedEvent(cmd.id(), cmd.amount()));
    }

    @CommandHandler
    public void handle(UpdateAccountStatusCommand cmd) {
        if (status == cmd.status()) throw new IllegalStateException("Le compte a deja ce statut");
        AggregateLifecycle.apply(new AccountStatusUpdatedEvent(cmd.id(), cmd.status()));
    }

    // ---------- Fonction d'evolution ----------
    @EventSourcingHandler
    public void on(AccountCreatedEvent e) {
        this.accountId = e.id();
        this.balance = e.initialBalance();
        this.status = e.status();
    }

    @EventSourcingHandler
    public void on(AccountActivatedEvent e) { this.status = e.status(); }

    @EventSourcingHandler
    public void on(AccountCreditedEvent e) { this.balance += e.amount(); }

    @EventSourcingHandler
    public void on(AccountDebitedEvent e) { this.balance -= e.amount(); }

    @EventSourcingHandler
    public void on(AccountStatusUpdatedEvent e) { this.status = e.status(); }
}
