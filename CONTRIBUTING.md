# Individual development workflow — Part 2

This repository is Anas Mokayad's individual continuation of the Group 4 Part 1 workshop.

- `main` contains the completed and verified Part 2 implementation.
- `feature/jpa-part2` is retained as the original development and submission branch.
- Record progress in [docs/PART2_TASKS.md](docs/PART2_TASKS.md).
- Preserve the Part 1 contribution history and avoid rewriting shared history.
- Commit each major implementation step separately; do not commit credentials, IDE files or generated output.
- Verify changes with the Maven Wrapper locally and record actual results before marking tasks complete.

```powershell
git switch feature/jpa-part2
git pull --ff-only origin feature/jpa-part2
git status
.\mvnw.cmd clean verify
git add <changed-files>
git commit -m "Describe the implementation"
git push origin feature/jpa-part2
```

Submit the Part 2 branch link after final verification. The original team repository is not modified by this workflow.
