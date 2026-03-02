# Development Version and Branch Handling

This document describes the branching strategy, versioning policy, and CI/CD automation for JUDO NG modules.

## Branches

The branching model is based on [GitFlow](https://www.atlassian.com/git/tutorials/comparing-workflows/gitflow-workflow). All branches serve specific purposes in the release lifecycle:

| Branch Pattern | Base | Purpose |
|----------------|------|---------|
| `develop` | — | Main development branch; contains the latest development sources of the active version |
| `feature/JNG-xxx_summary` | `develop` | New feature work; merged back to `develop` when complete |
| `release/X.Y-betaN` or `X_Y_betaN` | `develop` | Release stabilization branches (the `release/` prefix is reserved for CI) |
| `bugfix/JNG-xxx_summary` | release branch | Bug fixes during release testing; applied to both release and newer development branches |
| `support/JNG-xxx_summary` | release branch | Minor changes for a previous release; merged back to release branch for update |
| `hotfix/JNG-xxx_summary` | `master` | Emergency fixes applied to both release and master branches |
| `master` | — | Contains the latest released sources of the active version |

### Branch Lifecycle

```mermaid
gitGraph
    commit id: "initial"
    branch develop
    commit id: "dev-1"
    branch feature/JNG-1
    commit id: "feat-1"
    commit id: "feat-2"
    checkout develop
    merge feature/JNG-1
    commit id: "dev-2"
    branch release/1.0-beta1
    commit id: "rc-1"
    branch bugfix/JNG-4
    commit id: "fix-1"
    checkout release/1.0-beta1
    merge bugfix/JNG-4
    checkout develop
    merge release/1.0-beta1
    checkout master
    merge release/1.0-beta1 id: "v1.0"
```

## Version Numbers

Versioning follows semantic versioning with these rules:

| Event | Version Change |
|-------|---------------|
| Start a `feature/` branch | No version change |
| Start a release branch from `develop` | 2nd number incremented on `develop` |
| Start a `bugfix/` branch | No version change (applied during release testing) |
| Start a `support/` branch | 3rd number incremented |
| Start a `hotfix/` branch | 4th number incremented |

## GitHub Actions Workflows

Four GitHub Actions workflows automate the build, merge, and release process.

### build.yml — Main Build Pipeline

Triggered on pushes to `develop` and pull requests targeting `develop`, `master`, `increment/*`, or `release/*` branches.

```mermaid
flowchart TD
    trigger["Push to develop\nor PR to develop/master/increment/release"]
    trigger --> check{"Base branch?"}
    check -->|"master, release/*"| ver1["Version = pom.xml\n(without -SNAPSHOT)"]
    check -->|"develop, increment/*"| ver2["Version = major.minor.qualifier\n.date_commitId_branchName"]
    ver1 --> build["Build & deploy\nto Nexus"]
    ver2 --> build
    build --> tag["Create git tag\nv<version>"]
    tag --> prcheck{"Branch type?"}
    prcheck -->|"increment/*, release/*"| mergetag["Create tag\nmerge-pr/<version>"]
    mergetag --> triggermpr["Trigger\nmerge-pr-tagged.yml"]
    prcheck -->|develop| changelog["Build changelog"]
    changelog --> ghrelease["Create GitHub\npre-release"]
```

### merge-pr-tagged.yml — PR Merge Automation

Triggered when a `merge-pr/*` tag is pushed. Routes the merge based on version format.

```mermaid
flowchart TD
    trigger["Push on\nmerge-pr/* tag"]
    trigger --> getver["Extract version\nfrom tag name"]
    getver --> check{"Version format?"}
    check -->|"major.minor.qualifier"| master["Merge PR to master"]
    master --> triggerRelease["Trigger\ncreate-release-on-master.yml"]
    check -->|"other format"| develop["Squash PR\nto develop"]
    develop --> triggerBuild["Trigger\nbuild.yml"]
    master --> cleanup["Delete\nmerge-pr/* tag"]
    develop --> cleanup
```

### create-release-on-master.yml — Release Publication

Triggered on pushes to `master`. Builds a changelog and creates a GitHub release.

```mermaid
flowchart TD
    trigger["Push on master"]
    trigger --> getver["Get version\nfrom tag"]
    getver --> changelog["Build changelog"]
    changelog --> release["Create GitHub release\n(latest)"]
```

### release.yml — Manual Release Trigger

Manually triggered with a version parameter (either `'auto'` to use pom.xml version, or a specific `major.minor.qualifier`).

```mermaid
flowchart TD
    trigger["Manual trigger\nwith version param"]
    trigger --> check{"Version = 'auto'?"}
    check -->|yes| auto["Release version =\npom.xml without -SNAPSHOT"]
    check -->|no| manual["Release version =\ngiven version"]
    auto --> next["Next version =\nqualifier + 1"]
    manual --> next
    next --> prMaster["Create PR on master\nwith release version"]
    next --> prDevelop["Create PR on develop\nwith next version"]
    prMaster --> buildMaster["Trigger build.yml"]
    prDevelop --> buildDevelop["Trigger build.yml"]
```

## Development Rules

> **Important:** There is no commit without a ticket number. Every pull request and commit must include a JIRA reference in the format `JNG-xxx`.

Issue tracking is managed in [JIRA](https://blackbelt.atlassian.net/jira/dashboards).
