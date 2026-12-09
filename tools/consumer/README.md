# Consumer integration template

Copy sync_design_system.py to the consumer's tools/ directory, not to a library source checkout. Run `python3 tools/sync_design_system.py --write`, commit the lock, and build with `--refresh-dependencies`. Verification is fail-closed and rechecks main, successful publication, Maven metadata and POM SHA. A write retries pending publication for 120 seconds by default; failed publication blocks immediately. `--verify` never changes files.

For CI use a credential authorized to read the private upstream repository, Actions runs and Packages. Cross-repository GITHUB_TOKEN may not suffice. Do not commit credentials. See docs/INTEGRATION.md for repository and package setup.
