# Ugly Dog App Backend

A Koa JSON API with SQLite-backed authentication for the Ugly Dog Android app.

## Setup

Requires Node.js 20 or newer.

```sh
npm install
npm run dev
```

The API listens on port `3001` by default. Use `npm start` to run it without
watch mode.

The server creates `server/data/app.db` and its authentication schema on startup.
There is no sign-up route or demo account; login requires a user already present
in the `users` table.

## Authentication API

All routes are under `/api` and exchange JSON. Login is the only unauthenticated
route.

| Method | Route | Purpose | Success |
| --- | --- | --- | --- |
| POST | `/api/login` | Log in with `{ "email", "password" }`; sets the session cookie | 200 `{ id, name, email }` |
| POST | `/api/logout` | Delete the current server-side session and clear its cookie | 204 |
| GET | `/api/me` | Return the authenticated user | 200 `{ user }` |

Sessions use an HTTP-only, `SameSite=Lax` cookie that lasts seven days. The
server stores only a SHA-256 hash of the session token.

## Project layout

```
server/
  schema.sql   users and sessions tables
  db.js        opens SQLite and applies the schema
  auth.js      password verification, sessions, and auth middleware
  validation.js
  errors.js
  app.js       authentication API routes
  index.js     starts the API
```
