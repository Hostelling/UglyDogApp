const bcrypt = require('bcryptjs');
const { createApp } = require('./app');
const { openDatabase } = require('./db');

describe('POST /api/register', () => {
  let db;
  let server;
  let baseUrl;

  beforeEach(async () => {
    db = openDatabase(':memory:');
    server = createApp(db).listen(0, '127.0.0.1');
    await new Promise((resolve) => server.once('listening', resolve));
    baseUrl = `http://127.0.0.1:${server.address().port}/api`;
  });

  afterEach(async () => {
    await new Promise((resolve, reject) => {
      server.close((error) => (error ? reject(error) : resolve()));
    });
    db.close();
  });

  test('creates an account and establishes an authenticated session', async () => {
    const response = await fetch(`${baseUrl}/register`, {
      method: 'POST',
      headers: { 'content-type': 'application/json' },
      body: JSON.stringify({ email: 'new@example.com', password: 'secret123' }),
    });

    expect(response.status).toBe(200);
    const user = await response.json();
    expect(user).toEqual({ id: 1, email: 'new@example.com' });

    const cookie = response.headers.get('set-cookie');
    expect(cookie).toMatch(/^sid=/);
    const storedUser = db.prepare('SELECT password_hash FROM users WHERE id = ?').get(user.id);
    expect(storedUser.password_hash).not.toBe('secret123');
    await expect(bcrypt.compare('secret123', storedUser.password_hash)).resolves.toBe(true);

    const meResponse = await fetch(`${baseUrl}/me`, {
      headers: { cookie: cookie.split(';', 1)[0] },
    });
    expect(meResponse.status).toBe(200);
    expect(await meResponse.json()).toEqual({ user });
  });

  test('rejects duplicate emails without creating another account', async () => {
    const register = (email) =>
      fetch(`${baseUrl}/register`, {
        method: 'POST',
        headers: { 'content-type': 'application/json' },
        body: JSON.stringify({ email, password: 'secret123' }),
      });

    expect((await register('New@example.com')).status).toBe(200);

    const duplicateResponse = await register('new@example.com');
    expect(duplicateResponse.status).toBe(400);
    expect(await duplicateResponse.json()).toMatchObject({
      error: 'EMAIL_EXISTS',
      message: 'User already exists with this email.',
    });
    expect(db.prepare('SELECT COUNT(*) AS count FROM users').get().count).toBe(1);
  });
});
