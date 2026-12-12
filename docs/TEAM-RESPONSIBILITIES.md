# Team responsibilities

The following is a suggested split for two members. Record actual contributions
in the report and use each member's own Git account.

## Backend and database

- `backend/src/main/java/com/university/houserental/controller/api/` - HTTP APIs.
- `backend/src/main/java/com/university/houserental/service/` - business rules.
- `backend/src/main/java/com/university/houserental/entity/` and `repository/` -
  data models and persistence.
- `backend/src/main/java/com/university/houserental/config/` - security and setup.
- `backend/src/test/` and `database/` - backend tests and MySQL schema.

## Frontend and integration

- `frontend/src/pages/Public.jsx` - public search and listing details.
- `frontend/src/pages/Landlord.jsx` - landlord listings and photos.
- `frontend/src/pages/Tenant.jsx` - tenant features and viewing requests.
- `frontend/src/pages/Admin.jsx` - moderation and account administration.
- `frontend/src/pages/Account.jsx` - account pages and notifications.
- `frontend/src/api.js` and `frontend/src/style.css` - API client and styling.

Both members review changes, test their work, update the report and prepare the
demo. The legacy Thymeleaf templates remain in `backend/src/main/resources/`.
