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


## Session and CSRF details

Send login as a form with `username` and `password` to `POST /login`. The React
client uses `X-Requested-With: XMLHttpRequest` so the server can return an HTTP
status rather than a page redirect. For a state-changing request, obtain the
header name and token from `GET /api/v1/csrf` within the same session. Obtain a
fresh token after login or logout; do not store real cookies or tokens in Git.

## Search and errors

The public listing API accepts combined filters such as `keyword`, `district`,
`minRent`, `maxRent`, `minBedrooms`, `minArea` and `amenityId`. Rent is in VND
per month and area is in square meters. `page` starts at zero; allowed `size`
values are 10, 20, 50 and 100. Results may change between pages when listings
are added or hidden. The controllers and current tests define the exact filters
and validation behavior.

The backend returns 400 for invalid input, 401 for unauthenticated access where
the configured API entry point applies, 403 for insufficient permissions or an
invalid CSRF token, and 404 for an unavailable resource. A missing CSRF token
may produce 403 before authentication is checked. Ownership is checked server-side.
The legacy [OpenAPI specification](openapi.yaml) covers only part of this API.
