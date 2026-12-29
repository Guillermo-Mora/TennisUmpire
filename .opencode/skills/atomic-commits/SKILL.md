---
name: atomic-commits
description: Analyze pending changes and organize them into intuitive atomic commits following conventional commits.
---

# Atomic Commits

Analyze pending changes along with relevant requirements and OpenSpec files, then stage and commit them as intuitive atomic commits following conventional commits. The agent performs all staging; never ask the user to run `git add` manually.

## Prerequisites

- Pending changes exist in the working tree (`git status --short --untracked-files=all`); changes may be unstaged, staged, or untracked.
- Review any related OpenSpec change documents in `openspec/changes/`

## Steps

1. **Analyze Pending Changes**
    - Run `git status --short --untracked-files=all` to list all modified, staged, and untracked files
    - Run `git diff --staged` and `git diff` to understand the actual changes, and read untracked files directly
    - Group changes by logical concern (feature, fix, refactor, docs, spec, etc.)

2. **Identify Related OpenSpec Documents**
    - Check if any pending changes relate to OpenSpec change documents in `openspec/changes/`
    - If OpenSpec files are pending, note which ones are non-archived (not in `openspec/changes/archive/`)
    - Read relevant OpenSpec documents to understand the context and requirements

3. **Plan Atomic Commits**
    - Organize changes into logical, atomic commits that each represent a single cohesive change
    - Order commits in a sequence that makes sense (dependencies first, features second, cleanup last)
    - **OpenSpec commits**: Any commit related to OpenSpec documents should use the prefix `spec: ...`
    - **Archive commit**: If non-archived OpenSpec change documents are included, plan the **final commit** to archive them using `openspec archive <id> --yes`

4. **Execute Commits Sequentially**
    - Before the first commit, stage any unstaged changes you intend to include if needed; do not leave included changes unstaged
    - For each atomic commit:
      a. Unstage everything without touching the working tree: `git reset HEAD`
      b. Stage only the files for this specific commit: `git add <files>` (including new untracked files that belong to this commit)
      c. Commit with a conventional commit message: `git commit -m "<type>(<scope>): <description>"`
    - Never commit unrelated pre-existing changes that were left unstaged
    - Conventional commit types: `feat`, `fix`, `refactor`, `doc`, `test`, `chore`, `style`, `perf`, `ci`, `build`, `spec`

5. **Archive OpenSpec Changes (Final Commit)**
    - If OpenSpec change documents were part of the changes and are non-archived:
        - Run `openspec archive <id> --yes` for each relevant change ID
        - Stage the resulting archive and spec changes: `git add -A`
        - Commit the archive with: `git commit -m "spec: archive <change-id>"`

6. **Verify Commit History**
    - Run `git log --oneline -n <number-of-commits>` to verify the commit sequence
    - Run `git status --short --untracked-files=all` to confirm no intended changes were left uncommitted
    - Ensure each commit is atomic, well-described, and follows conventional commits

## Conventional Commit Types

| Type       | Description                                          |
|------------|------------------------------------------------------|
| `feat`     | A new feature                                        |
| `fix`      | A bug fix                                            |
| `refactor` | Code change that neither fixes a bug nor adds a feature |
| `doc`      | Documentation only changes                           |
| `test`     | Adding or correcting tests                           |
| `chore`    | Maintenance tasks, dependencies, tooling             |
| `style`    | Formatting, white-space, semi-colons, etc.           |
| `perf`     | Performance improvements                             |
| `ci`       | CI/CD configuration changes                          |
| `build`    | Build system or external dependency changes          |
| `spec`     | OpenSpec document changes (proposals, archives)      |

## Example Commit Sequence

```
feat(scheduler): add address autocomplete to new customer form
fix(scheduler): resolve phone validation edge case
refactor(scheduler): extract address validation utility
test(scheduler): add unit tests for address validation
spec: archive add-address-autocomplete-new-customer
```

## Notes

- Each commit should be independently buildable and testable when possible
- Commit messages should be clear and descriptive
- Use scope to indicate the affected area (e.g., `scheduler`, `api`, `ui`)
- The OpenSpec archive commit should always be last when applicable
