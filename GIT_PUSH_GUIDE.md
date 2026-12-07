# Push this repository to GitHub

The source tree is prepared with an initial commit on branch `main`. The GitHub repository `rango-udi/symmetrical-giggle` is currently empty.

Because the preparation environment cannot resolve `github.com`, push the prepared Git bundle from a machine with GitHub access:

```bash
git clone symmetrical-giggle.bundle symmetrical-giggle
cd symmetrical-giggle
git remote add origin https://github.com/rango-udi/symmetrical-giggle.git
git push -u origin main
```

If you already extracted the source ZIP instead, initialize and push it directly:

```bash
git init -b main
git add .
git commit -m "chore: initialize standardized chat application repository"
git remote add origin https://github.com/rango-udi/symmetrical-giggle.git
git push -u origin main
```

Git LFS is not configured. Review any future large media/assets before committing them. Do not commit local `.env` files, credentials, runtime uploads, build outputs, or signing keys.
