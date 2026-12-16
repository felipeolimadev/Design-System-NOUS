// Native per-pixel readback is intentionally expensive in this diagnostic.
// Preserve the finite timeout; log checkpoints to separate init from raster work.
config.client = config.client || {};
config.client.mocha = config.client.mocha || {};
config.client.mocha.timeout = 15000;
