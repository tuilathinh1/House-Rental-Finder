# Frontend React

React and Vite frontend for House Rental Finder. See the [main README](../README.md) for MySQL and backend setup.

After starting the backend at `http://localhost:8080`, open PowerShell in `frontend/`:

```powershell
npm ci
npm run dev
```

Open the address printed by Vite, normally `http://localhost:5173`. Run `npm run build` to verify the production build; generated `dist/` files are ignored by Git.

`src/pages/` contains the public, landlord, tenant, admin and account screens.
`src/main.jsx` handles navigation; `src/shared.jsx` contains shared components;
`src/api.js` handles HTTP and CSRF; `src/style.css` contains the styles.
`vite.config.js` proxies API, login, logout and photo requests during development.
In Docker, `nginx.conf.template` uses `PORT` and `BACKEND_UPSTREAM` for the
equivalent routing. Deployment still needs to be tested in the target environment.
