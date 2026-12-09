# Approved visual baselines

Use the device-validation workflow captures for each API and device profile. Only the owner or explicitly authorized reviewer may approve a golden. Store reviewed PNGs in API-specific directories (e.g. api-29 or api-35). Capture environments must match resolution, density, font scale, locale, GPU and emulator image. No baseline exists until approval; a CI capture is not approval. The comparator reports missing baselines and can require them for stable releases.
