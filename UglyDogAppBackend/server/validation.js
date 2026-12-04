const { badRequest } = require('./errors');

// Validates that the given value is a non-empty string. Throws a badRequest error if not.
function requireString(value, fieldName) {
  if (typeof value !== 'string' || value.trim() === '') {
    throw badRequest('INVALID_STRING', `The field "${fieldName}" must be a non-empty string.`);
  }
  return value;
}

function requireObjectBody(ctx) {
  if (typeof ctx.request.body !== 'object' || ctx.request.body === null) {
    throw badRequest('INVALID_BODY', 'The request body must be a JSON object.');
  }

  return ctx.request.body;
}

module.exports = { requireString, requireObjectBody };
