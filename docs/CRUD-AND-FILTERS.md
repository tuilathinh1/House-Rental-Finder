# CRUD and filtering matrix

This matrix describes the current API for four candidate main entities. A status
transition or deactivation preserves history, so it is identified explicitly
rather than represented as physical deletion. Role, ownership and business rules
still apply. Verify these flows on MySQL and confirm the rubric interpretation.

| Entity | Create | Read | Update | Delete or equivalent |
| --- | --- | --- | --- | --- |
| Listing | `POST /api/v1/listings` | `GET /api/v1/listings/{id}`, `/listing-cards`, `/my-listings` | `PUT /api/v1/listings/{id}` | `DELETE /api/v1/listings/{id}` archives the listing |
| Account | `POST /api/v1/register`, `POST /api/v1/admin/accounts` | `GET /api/v1/session`, `/admin/accounts` | `PUT /api/v1/profile`, `/admin/accounts/{id}`, `/admin/accounts/{id}/profile` | Admin disables the account via `PUT /api/v1/admin/accounts/{id}`; it is not physically deleted |
| Viewing request | `POST /api/v1/viewings` | `GET /api/v1/viewings/mine`, `/viewings/received` | `PUT /api/v1/viewings/{id}/edit`, `POST /api/v1/viewings/{id}/respond` | `POST /api/v1/viewings/{id}/cancel` changes status; it does not delete the row |
| Review | `POST /api/v1/listings/{id}/reviews` | `GET /api/v1/listings/{id}/reviews` | `PUT /api/v1/listings/{id}/reviews/{reviewId}` | `DELETE /api/v1/listings/{id}/reviews/{reviewId}` |

All abbreviated paths after `/api/v1` in the table share that prefix. Account
disabling and viewing cancellation may not satisfy a strict interpretation of
full DELETE; ask the instructor rather than claiming otherwise.

## Filter parameters

- Listings (`GET /api/v1/listing-cards`): `keyword`, `district`, `province`,
  `ward`, `category`, `minRent`, `maxRent`, `minBedrooms`, `minArea`, `amenityId`.
- Accounts (`GET /api/v1/admin/accounts`): `name`, `email`, `phone`, `role`, `enabled`.
- Viewing requests (`GET /api/v1/viewings/mine` or `/received`): `title`,
  `district`, `tenantName`, `status`, `from`, `to`.
- Reviews (`GET /api/v1/listings/{id}/reviews`): `author`, `keyword`, `rating`,
  `from`, `to`.

These endpoints use paging and supported sort parameters. The list describes
implemented query inputs, not evidence that every combination was manually tested.
Use only the appropriate authenticated role and data owned by that account.
See [API overview](API-EN.md) and the controllers for details.
