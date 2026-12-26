# Skill: Add a GitHub Actions CI Pipeline

Used by: `ai/agents/08-devops.md`

## Steps

1. Create `.github/workflows/ci.yml` triggered on `pull_request` and on `push` to `main`.
2. Job `build-test`: checkout, `actions/setup-java` (Temurin 21) with `cache: maven`, then `./mvnw -B verify`. Testcontainers works on `ubuntu-latest` because Docker is preinstalled; don't replace it with H2.
3. Upload test reports (`target/surefire-reports`, `target/failsafe-reports`) as artifacts on failure.
4. Job `docker-image` (needs `build-test`, only on `main`): build the image from the `Dockerfile`; push to the registry only when registry credentials are configured as repository secrets.
5. Pin actions to a major version tag or commit SHA; set minimal `permissions:` (read-only by default).
6. Secrets only via `${{ secrets.NAME }}`; never echo them or put them in workflow files.
7. Make the CI check required for merging to `main` in branch protection (a manual repository setting; document it).

## Example shape

```yaml
name: ci
on:
  pull_request:
  push:
    branches: [main]
permissions:
  contents: read
jobs:
  build-test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: '21'
          cache: maven
      - run: ./mvnw -B verify
```
