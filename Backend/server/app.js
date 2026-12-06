const Koa = require('koa');
const Router = require('@koa/router');
const bodyParser = require('koa-bodyparser');
const { errorHandler, badRequest } = require('./errors');
const auth = require('./auth');
const path = require('path');
const fs = require('fs');
const crypto = require('crypto');
const multer = require('@koa/multer');
const serve = require('koa-static');
const mount = require('koa-mount');

async function detectImageType(filePath) {
  const file = await fs.promises.open(filePath, 'r');

  try {
    const { bytesRead, buffer } = await file.read(Buffer.alloc(12), 0, 12, 0);
    const signature = buffer.subarray(0, bytesRead);

    if (
      signature.length >= 3 &&
      signature[0] === 0xff &&
      signature[1] === 0xd8 &&
      signature[2] === 0xff
    ) {
      return { mimeType: 'image/jpeg', extension: '.jpg' };
    }
    if (
      signature.length >= 8 &&
      signature[0] === 0x89 &&
      signature[1] === 0x50 &&
      signature[2] === 0x4e &&
      signature[3] === 0x47 &&
      signature[4] === 0x0d &&
      signature[5] === 0x0a &&
      signature[6] === 0x1a &&
      signature[7] === 0x0a
    ) {
      return { mimeType: 'image/png', extension: '.png' };
    }
    if (
      signature.length >= 12 &&
      signature.toString('ascii', 0, 4) === 'RIFF' &&
      signature.toString('ascii', 8, 12) === 'WEBP'
    ) {
      return { mimeType: 'image/webp', extension: '.webp' };
    }
    return null;
  } finally {
    await file.close();
  }
}

function createApp(db) {
  const app = new Koa();
  const router = new Router({ prefix: '/api' });
  const requireAuth = auth.requireAuth(db);

  // Define routes

  // Authentication routes
  router.post('/login', auth.login(db));
  router.post('/register', auth.register(db));

  router.post('/logout', requireAuth, async (ctx) => {
    auth.destroySession(db, ctx.state.sessionToken);
    auth.clearSessionCookie(ctx);
    ctx.status = 204;
  });

  // Protected route to get the current authenticated user
  router.get('/me', requireAuth, async (ctx) => {
    ctx.body = { user: ctx.state.user };
  });

  // File upload route
  const uploadsDirectory = path.join(__dirname, '..', 'uploads');
  const uploadDirectory = path.join(uploadsDirectory, 'photos');
  fs.mkdirSync(uploadDirectory, { recursive: true });

  const upload = multer({
    dest: uploadDirectory,
    limits: { fileSize: 10 * 1024 * 1024 },
    fileFilter: (ctx, file, callback) => {
      const allowed = ['image/jpeg', 'image/png', 'image/webp'];
      callback(null, allowed.includes(file.mimetype));
    },
  });

  router.post('/photos', requireAuth, upload.single('photo'), async (ctx) => {
    if (!ctx.file) {
      throw badRequest('INVALID_PHOTO', 'A valid photo is required.');
    }

    const extensions = {
      'image/jpeg': '.jpg',
      'image/png': '.png',
    };
    const extension = extensions[ctx.file.mimetype];
    if (!extension) {
      await fs.promises.unlink(ctx.file.path).catch(() => {});
      throw badRequest('INVALID_PHOTO', 'Only JPEG, PNG, and WebP photos are allowed.');
    }

    // Generate a unique filename and move the uploaded file to the final destination. Prevents the original filename from being used.
    const filename = `${crypto.randomUUID()}${extension}`;
    const destination = path.join(uploadDirectory, filename);

  
    await fs.promises.rename(ctx.file.path, destination);

    const result = db.prepare(
      'INSERT INTO photos (user_id, filename, mime_type, created_at) VALUES (?, ?, ?, ?)'
    ).run(ctx.state.user.id, filename, ctx.file.mimetype, Date.now());

    ctx.status = 201;
    ctx.body = {
      id: Number(result.lastInsertRowid),
      photoUrl: `/uploads/photos/${filename}`,
      mimeType: ctx.file.mimetype,
    };
  });

  router.get('/photos', async (ctx) => {
    const photos = db.prepare(
      `SELECT id, filename, mime_type AS mimeType, created_at AS createdAt
         FROM photos
        ORDER BY created_at DESC`
    ).all();

    ctx.body = {
      photos: photos.map((photo) => ({
        id: photo.id,
        photoUrl: `/uploads/photos/${photo.filename}`,
        mimeType: photo.mimeType,
        createdAt: photo.createdAt,
      })),
    };
  });

  app.use(async (ctx, next) => {
  console.log(`Received ${ctx.method} ${ctx.path}`);
  await next();
  console.log(`Finished ${ctx.method} ${ctx.path} with ${ctx.status}`);
});

  app.use(errorHandler);
  app.use(
    bodyParser({
      enableTypes: ['json'],
      jsonLimit: '10kb',
      onerror: () => {
        throw badRequest('INVALID_JSON', 'The request body is not valid JSON.');
      },
    })
  );
  app.use(mount('/uploads', serve(uploadsDirectory)));
  app.use(router.routes());

  return app;
}

module.exports = { createApp };
