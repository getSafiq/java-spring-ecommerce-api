# Contributing to Java Spring E-Commerce API

Thank you for your interest in contributing to **Java Spring E-Commerce API**! Contributions of all kinds—bug fixes, new features, test improvements, documentation updates, and performance tuning—are warmly welcomed.

## Getting Started

1. **Fork** the repository on GitHub and clone your fork:
   ```bash
   git clone https://github.com/<your-username>/java-spring-ecommerce-api.git
   cd java-spring-ecommerce-api
   ```
2. **Prerequisites**:
   - Java 21 (JDK 21)
   - Maven is bundled via the Maven Wrapper (`./mvnw`)
   - Docker & Docker Compose (optional, for running with external services)
3. **Verify your setup**:
   ```bash
   ./mvnw spotless:check test
   ```

## Finding Something to Work On

- Browse open issues labeled [`good first issue`](https://github.com/getSafiq/java-spring-ecommerce-api/labels/good%20first%20issue) or [`help wanted`](https://github.com/getSafiq/java-spring-ecommerce-api/labels/help%20wanted).
- Comment on an issue to let others know you are working on it.
- For larger changes, open a feature request issue first to discuss the design.

## Branch & Commit Conventions

- Create a feature branch from `main`:
  ```bash
  git checkout -b feat/short-description
  ```
- Follow [Conventional Commits](https://www.conventionalcommits.org/):
  - `feat: add pagination metadata to product search`
  - `fix: restore stock when pending order is cancelled`
  - `test: add concurrency test for optimistic locking`
  - `docs: clarify environment variable defaults`
  - `refactor: extract validation helper`

## Code Style & Testing

- Code formatting is enforced via **Spotless** (Google Java Format). Run:
  ```bash
  ./mvnw spotless:apply
  ```
- Ensure all checks and tests pass before opening a pull request:
  ```bash
  ./mvnw spotless:check test
  ```
- Add unit and/or integration tests for any new behavior or bug fix.

## Pull Request Process

1. Push your branch to your fork and open a Pull Request against `main`.
2. Fill out the PR template clearly, linking any related issue (e.g., `Closes #1`).
3. Ensure GitHub Actions CI passes (formatting check + test suite).
4. Respond to review feedback promptly. Once approved, a maintainer will merge your PR.

## Code of Conduct

By participating in this project, you agree to abide by our [Code of Conduct](CODE_OF_CONDUCT.md).
