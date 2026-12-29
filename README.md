# E-commerce Platform JPA — Part 2

Individual workshop by **Anas Mokayad**. This part extends the completed Part 1 persistence foundation with a product catalog, promotions and orders.

## Project history

Part 1 was developed by Group 4 (Anas, Jay, Tuku, Carl and Padma) in the [original team repository](https://github.com/jackaldzn-blip/ecommerce-platform-jpa). Its source code, commit history and documentation are preserved in this repository. Part 2 was developed on `feature/jpa-part2` and merged into `main` after verification. The feature branch is retained for submission, and the Part 1 baseline remains preserved in the Git history.

- [Part 2 tasks and progress](docs/PART2_TASKS.md)
- [Part 2 workshop report](docs/PART2_REPORT.md)
- [Part 1 workshop report](docs/WORKSHOP_REPORT.md)
- [Individual development workflow](CONTRIBUTING.md)

## Local setup

Use JDK 25 and the supplied Maven Wrapper. From the project directory in PowerShell:

```powershell
java -version
git status
.\mvnw.cmd spring-boot:run
```

The default profile uses H2 in memory. Stop the application with Ctrl+C. To run the automated verification suite separately:

```powershell
.\mvnw.cmd clean verify
```

On Linux/macOS, substitute `bash ./mvnw` for `.\mvnw.cmd`.

## MySQL development

Use a separate local database named `ecommerce_jpa_part2` to avoid changing the Part 1 database. Create it and grant your local development user access before running the application:

```powershell
$env:DB_URL = "jdbc:mysql://127.0.0.1:3306/ecommerce_jpa_part2"
$env:DB_USERNAME = "your_local_user"
$password = Read-Host "Enter MySQL password" -AsSecureString
$env:DB_PASSWORD = [System.Net.NetworkCredential]::new("", $password).Password
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=mysql"
```

Run all commands in the same PowerShell session because environment variables are session-specific. The MySQL profile uses Hibernate schema update for development. Do not commit credentials. Remove the password from the current PowerShell session with `Remove-Item Env:DB_PASSWORD` when finished.

## Demo catalog

On startup, the application ensures three sample categories and six products exist. Categories are created first, and products are checked by name and category before insertion. Existing data is not overwritten. The default H2 database is recreated at each startup; MySQL retains its data between runs.

The seed is enabled by default for development and disabled in the default automated test configuration. To disable it for a local run, set `APP_SEED_ENABLED=false` in your environment.

## Scope

Part 2 focuses on JPA entities, relationships, repositories, initial data and persistence verification. REST APIs, services and a user interface are outside the current workshop scope.
