# Repository synchronization

Canonical repository: https://github.com/rango-udi/symmetrical-giggle

The repository is administered by the GitHub account `rango-udi`. Use the authenticated GitHub integration or a local Git client with write access to synchronize changes.

For a local checkout, verify the remote before pushing:

```bash
git remote set-url origin https://github.com/rango-udi/symmetrical-giggle.git
git fetch origin
git status
git push origin main
```

Do not force-push or rewrite shared history unless the repository owner explicitly requests it. Never commit `.env` files, credentials, runtime uploads, build outputs, signing keys, or other secrets.
