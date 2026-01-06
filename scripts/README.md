# scripts/README.md

This folder contains helper scripts related to development and local troubleshooting.

## `repair_docker_compose.sh`

- **Purpose:** Diagnose and repair docker-compose state problems (missing images, stale container metadata, port conflicts). It can optionally create a backup of the `postgres_data` Docker volume before removing containers.
- **Usage:**

```bash
chmod +x scripts/repair_docker_compose.sh
sudo bash scripts/repair_docker_compose.sh
```

- **Behavior:**
  - Lists running and stopped containers and images.
  - Offers to back up `postgres_data` into `docker_backups/` as a `.tar.gz` file.
  - Lets you inspect and remove problematic containers/images (requires confirmation).
  - Offers to `docker image prune` and to restart the Docker daemon if necessary.

- **Important:**
  - Backups are stored in `docker_backups/`. Add `docker_backups/*.tar.gz` to `.gitignore` to avoid committing large/secret files.
  - The script uses `sudo` for Docker commands; run it in a safe environment and review prompts before confirming destructive actions.

If you need the script adapted for non-interactive use or CI, open a PR or request changes.
