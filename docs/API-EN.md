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

This is a concise overview. The [OpenAPI specification](openapi.yaml) describes
the JSON API, session endpoints and the photo and CSV routes used by React. It
has been checked against controller mappings and validated structurally. Confirm
request and response examples against the target deployment before submission.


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
See [OpenAPI](openapi.yaml) for endpoints, role restrictions and request examples.


## Example: request a viewing

After signing in as a tenant and obtaining the CSRF header and token in the
same session, send `POST /api/v1/viewings` with JSON. Use an actual visible
listing ID and a future local date and time:

```json
{
  "listingId": 1,
  "requestedAt": "2026-12-25T13:00:00",
  "message": "Please arrange a viewing."
}
```

A successful request returns `201` with no response body. `400` indicates invalid
input, `401` an unauthenticated API request, and `403` insufficient permission or
a missing or invalid CSRF token. Business rule conflicts may also reject a request.

## Example: review a listing

A tenant with an eligible confirmed viewing can send `POST /api/v1/listings/{id}/reviews` with a valid session and CSRF token:

```json
{ "rating": 5, "comment": "The details matched the visit.", "cleanliness": 4, "accuracy": 5 }
```

Successful creation returns `201`. The two dimension ratings are optional.
Example values are illustrative; they are not evidence that the action was run
on the public database.
