# Bank Account - Event Sourcing & CQRS avec Axon

Application de gestion de comptes bancaires qui implémente les patterns **Event Sourcing** et **CQRS** avec Spring Boot, Axon Framework et Axon Server.

Fonctionnalités : création de compte (activé automatiquement), crédit, débit, changement de statut, relevé des opérations et suivi en temps réel (SSE).

## Technologies

Java 21, Spring Boot 3.3, Axon Framework 4.10, PostgreSQL, Axon Server, Project Reactor, SpringDoc (Swagger UI), Lombok.

## Architecture

- **Côté commande** : `AccountCommandController` -> `CommandGateway` -> `AccountAggregate`.
  L'agrégat vérifie les règles métier (solde initial positif, compte activé, solde suffisant), puis émet des événements stockés dans l'Event Store.
- **Côté lecture** : `AccountEventHandler` projette les événements dans PostgreSQL (`Account`, `AccountOperation`).
  `AccountQueryController` -> `QueryGateway` -> `AccountQueryHandler`.
- **Temps réel** : `QueryUpdateEmitter` pousse chaque crédit/débit vers un `Flux` SSE.
- **Axon Server** : Event Store et bus de commandes/requêtes centralisé (gRPC).

```
src/main/java/com/example/bank
|-- aggregates/    AccountAggregate
|-- commands/      commandes
|-- events/        événements
|-- controllers/   AccountCommandController, AccountQueryController
|-- query/         AccountEventHandler, AccountQueryHandler
|-- queries/       requêtes
|-- entities/      Account, AccountOperation
|-- repositories/  Spring Data JPA
|-- dto/ enums/
```

## Lancer le projet

```bash
docker compose up -d     # PostgreSQL (5432), PgAdmin (5050), Axon Server (8024 / 8124)
mvn spring-boot:run
```

- Swagger UI : http://localhost:8080/swagger-ui.html
- Dashboard Axon Server : http://localhost:8024
- PgAdmin : http://localhost:5050 (admin@admin.com / admin)

## Endpoints

| Méthode | URL | Description |
|---|---|---|
| POST | `/commands/accounts/add` | Créer un compte |
| POST | `/commands/accounts/credit` | Créditer |
| POST | `/commands/accounts/debit` | Débiter |
| PUT | `/commands/accounts/updateStatus` | Changer le statut |
| GET | `/query/accounts/all` | Lister les comptes |
| GET | `/query/accounts/statement/{id}` | Relevé d'un compte |
| GET | `/query/accounts/watch/{id}` | Flux SSE temps réel |

## Exemple

```bash
# Créer un compte (notez l'id retourné)
curl -X POST localhost:8080/commands/accounts/add -H "Content-Type: application/json" \
  -d '{"initialBalance":1000,"currency":"MAD"}'

# Terminal 1 : écouter en direct
curl -N localhost:8080/query/accounts/watch/<ID>

# Terminal 2 : créditer
curl -X POST localhost:8080/commands/accounts/credit -H "Content-Type: application/json" \
  -d '{"accountId":"<ID>","amount":500}'
```

## Étapes du TP

1. Initialisation du projet et dépendances
2. Côté commande et événements
3. Persistance PostgreSQL avec Docker Compose
4. Côté lecture et streaming SSE
5. Intégration d'Axon Server