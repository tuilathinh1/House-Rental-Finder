# API overview

The React client uses the same origin as the API through the Vite or Nginx proxy.
Spring Security uses a session and CSRF protection. Obtain a token from
`GET /api/v1/csrf` before state-changing requests; login is sent to `POST /login`.
Access is checked on the server by role and resource ownership.

| Area | Representative endpoints |
| --- | --- |
| Session and registration | `GET /api/v1/session`, `POST /api/v1/register` |
| Public search and details | `GET /api/v1/listing-cards`, `GET /api/v1/listings/{id}`, `GET /api/v1/amenities` |
| Landlord listings | `POST /api/v1/listings`, `PUT/DELETE /api/v1/listings/{id}`, `GET /api/v1/my-listings` |
| Listing photos | `GET/POST /api/v1/my-listings/{id}/photos`, `DELETE /api/v1/my-listings/{id}/photos/{photo}` |
| Favorites | `GET /api/v1/favorites`, `POST/DELETE /api/v1/favorites/{id}` |
| Viewings | `POST /api/v1/viewings`, `GET /api/v1/viewings/mine`, `GET /api/v1/viewings/received` |
| Reviews | `GET/POST /api/v1/listings/{id}/reviews` |
| Notifications | `GET /api/v1/notifications`, `POST /api/v1/notifications/{id}/read` |
| Administration | `GET /api/v1/admin/dashboard`, `GET /api/v1/admin/listings`, `GET/POST /api/v1/admin/accounts` |

This is a concise overview, not a complete contract. See the API controllers for
the current request formats and authorization rules. The existing `openapi.yaml`
predates some React endpoints and must be completed and validated before submission.
