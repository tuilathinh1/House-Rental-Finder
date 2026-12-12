# Team Git workflow

The project assignment expects at least 50 meaningful commits across the team and
at least 20 significant commits per member. A commit should capture one coherent
change. Each member should commit their own work with their own Git identity.

## Set your identity

Run these commands once inside your own clone, using a name and an email connected
to your GitHub account:

```powershell
git config user.name "Your name"
git config user.email "your-github-email@example.com"
git config --get user.name
git config --get user.email
```

## Work on one change

Start from an up-to-date main branch, create a branch, make and verify your change:

```powershell
git switch main
git pull origin main
git switch -c feature/short-description
```

After testing, review the exact changes before saving them:

```powershell
git status
git diff
git add path/to/changed-file
git diff --cached
git commit -m "feat(listings): describe the change"
git push -u origin feature/short-description
```

Open a pull request on GitHub, have the teammate review it, and merge when checks
pass. Agree on ownership before editing the same files. Never commit passwords or
`.env` files. Use `fix`, `feat`, `docs`, or `test` to match the actual change.

## Review contributions

```powershell
git shortlog -sne --all
git log --oneline --all
```

Git counts authors from commit metadata. GitHub attribution also depends on the
email being associated with the account. Counts do not prove the work is complete:
useful, tested contributions and accurate attribution matter. Do not create empty
or artificial commits to inflate the count. The group should verify the lecturer's
requirements and document its actual work.
