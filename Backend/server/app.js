const Koa = require('koa');
const Router = require('@koa/router');
const bodyParser = require('koa-bodyparser');
const { errorHandler, badRequest } = require('./errors');
const { requireObjectBody, requireString } = require('./validation');
const auth = require('./auth');

function createApp(db) {
  const app = new Koa();
  const router = new Router({ prefix: '/api' });
  const requireAuth = auth.requireAuth(db);

  router.post('/login', auth.login(db));
  router.post('/register', auth.register(db));

  router.post('/logout', requireAuth, async (ctx) => {
    auth.destroySession(db, ctx.state.sessionToken);
    auth.clearSessionCookie(ctx);
    ctx.status = 204;
  });

  router.get('/me', requireAuth, async (ctx) => {
    ctx.body = { user: ctx.state.user };
  });

  router.post('/pets', requireAuth, async (ctx) => {
    const body = requireObjectBody(ctx);
    const name = requireString(body.name, 'name');
    const imageUrl = body.imageUrl || '';
    ctx.status = 201;
    ctx.body = { message: 'Pet submitted successfully!', name, imageUrl };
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
      jsonLimit: '6mb',
      onerror: () => {
        throw badRequest('INVALID_JSON', 'The request body is not valid JSON.');
      },
    })
  );
  app.use(router.routes());

  return app;
}

module.exports = { createApp };
