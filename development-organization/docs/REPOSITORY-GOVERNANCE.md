# Repository governance and branch protection

## Required access model
- Repository owner: full administrative control.
- Maintainers: write access only when explicitly granted by owner.
- Contributors: pull-request workflow; no direct push to protected default branch.
- CI: read-only contents permission by default; grant narrowly scoped write permissions only to jobs that require them.
- Secrets: never commit provider keys, tokens, signing keys or client data. Use GitHub Actions secrets/environments after owner configuration.

## Required default-branch ruleset (not yet applied)
1. Require pull requests before merging.
2. Require at least one approval (owner review); dismiss stale approvals after new commits.
3. Require status checks: ADO Unit Tests; ADO Static Checks.
4. Require branches to be up to date before merging.
5. Require conversation resolution.
6. Block force pushes and branch deletion.
7. Do not allow bypass for routine contributors; owner retains emergency administration.

## Current limitation
The connected GitHub integration can read repository metadata and create branches/files/PRs, but does not expose repository ruleset or branch-protection write operations. A read attempt against the branch-protection endpoint returned HTTP 403 (resource not accessible by integration). Therefore these rules are specified but **not active**. Do not claim protection is enabled until GitHub confirms the ruleset is applied and a read-back verifies it.
