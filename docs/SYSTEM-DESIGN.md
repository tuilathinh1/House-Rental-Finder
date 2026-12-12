# System design

The React frontend sends same-origin requests through Vite in development or the
Nginx proxy in the container. Spring Security checks sessions, roles and CSRF
protection. API controllers call services, which apply business rules and use
Spring Data JPA repositories to access MySQL. H2 is used for tests and local demos.

![Architecture](diagrams/Architecture-React-Spring-MySQL.png)

## Database relationships

The [schema](../database/schema.sql) defines 10 tables. The following black-and-white
ERD views show fields, primary keys, foreign keys and relationships:

- [Listings, photos and amenities](diagrams/ERD-en-01-tin-va-tien-nghi.png)
- [Accounts, favorites and reviews](diagrams/ERD-en-02-yeu-thich-va-danh-gia.png)
- [Viewings, notifications and audit](diagrams/ERD-en-03-lich-va-thong-bao.png)
- [Editable diagrams.net source](diagrams/ERD-English.drawio)

`listing_amenities` has a composite primary key; `favorites` and `reviews` have
composite unique constraints. `audit_events` stores an actor and resource reference
without a declared foreign key. Verify the schema against the team's actual MySQL
instance before claiming that the deployed database matches it.

## Viewing request flow

1. A tenant selects an available listing and submits a viewing request.
2. The backend checks the account, listing and request data.
3. The landlord accepts or rejects the request; the backend checks the owner's
   confirmed appointments for conflicts before accepting.
4. The application records the status and can notify the relevant account.

The implementation and its tests are the source of truth for authorization,
status transitions and edge cases.
