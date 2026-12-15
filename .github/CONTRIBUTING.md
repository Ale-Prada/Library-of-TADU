# Individual workflow

1. Create an issue titled `[TYPE] Description`. GitHub assigns its issue number automatically.
2. Assign an owner, label, milestone, and project.
3. Update `develop` and create a [branch](templates/branch_template.md).
4. Make changes and record [commits](templates/commit_template.md).
5. Publish the branch. When the three tasks in the milestone are ready, open three pull requests targeting `develop`, each with `Refs #N`.
6. Review your own changes and verify the acceptance criteria. Fix errors and resolve any conflicts.
7. Merge in DOCS, FEATURE, and TEST order using merge commits; verify `develop`.
8. When all milestone issues are complete, open a pull request from `develop` to `main` with `Closes #N` for each issue. After it is merged, close the issues and, when the [milestone](templates/milestone_template.md) is complete, publish a tag and a [release](templates/release_template.md).

## Rules
- Do not work directly on `main` or `develop`.
- Follow the naming conventions and use the templates.
- Verify that the code works before merging.
- Do not commit secrets or unnecessary files. Use `.gitignore`.

## Setup
Publish the templates on the default branch. Create the `enhancement`, `bug`, `documentation`, `refactor`, and `test` labels if they do not exist. Issue and pull request templates load automatically; templates in `templates/` are consulted manually. This guide does not enforce restrictions on its own.
