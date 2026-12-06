-- Foreign keys are enforced per connection (PRAGMA foreign_keys = ON in db.js).

CREATE TABLE IF NOT EXISTS users (
  id            INTEGER PRIMARY KEY,
  email         TEXT NOT NULL UNIQUE COLLATE NOCASE,
  password_hash TEXT NOT NULL
);

-- Server-side sessions. Only a SHA-256 hash of the cookie token is stored.
CREATE TABLE IF NOT EXISTS sessions (
  token_hash TEXT PRIMARY KEY,
  user_id    INTEGER NOT NULL REFERENCES users (id) ON DELETE CASCADE,
  expires_at INTEGER NOT NULL -- Unix time in milliseconds
);

CREATE TABLE IF NOT EXISTS photos (
  id         INTEGER PRIMARY KEY,
  user_id    INTEGER NOT NULL REFERENCES users (id) ON DELETE CASCADE,
  filename   TEXT NOT NULL,
  mime_type  TEXT NOT NULL,
  created_at INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS votes (
  id         INTEGER PRIMARY KEY,
  user_id    INTEGER NOT NULL REFERENCES users (id) ON DELETE CASCADE,
  photo_id   INTEGER NOT NULL REFERENCES photos (id) ON DELETE CASCADE,
  vote_amount INTEGER NOT NULL,
  timestamp   INTEGER NOT NULL,
  UNIQUE (user_id, photo_id)
);

-- A missing row means the photo has not been shown to this user yet.
CREATE TABLE IF NOT EXISTS photo_views (
  user_id        INTEGER NOT NULL REFERENCES users (id) ON DELETE CASCADE,
  photo_id       INTEGER NOT NULL REFERENCES photos (id) ON DELETE CASCADE,
  last_shown_at  INTEGER NOT NULL,
  PRIMARY KEY (user_id, photo_id)
);

CREATE INDEX IF NOT EXISTS photo_views_queue_idx
  ON photo_views (user_id, last_shown_at, photo_id);