# Semantic Versioning Guide

This project follows [Semantic Versioning 2.0.0](https://semver.org/) (SemVer) for all version numbers.

## Version Format

Version numbers follow the format: `MAJOR.MINOR.PATCH`

- **MAJOR** version: Incremented when you make incompatible API changes
- **MINOR** version: Incremented when you add functionality in a backward compatible manner
- **PATCH** version: Incremented when you make backward compatible bug fixes

## Current Version

The current project version is tracked in the root `VERSION` file: **0.1.0**

## Version Locations

### Root Level
- `VERSION` - Single source of truth for the project version

### Client (Next.js)
- `dobee-client/package.json` - `version` field

### Server (Spring Boot)
- `dobee-server/pom.xml` - `<version>` element

## Version Increment Guidelines

### When to Increment MAJOR (X.0.0)
- Breaking changes to the public API
- Changes that require users to modify their code
- Removal of deprecated features
- Changes to database schema that are not backward compatible
- Changes to authentication/authorization that break existing clients

### When to Increment MINOR (0.X.0)
- New features added in a backward compatible manner
- New API endpoints added
- New functionality that doesn't break existing code
- Deprecation of existing features (before removal in major version)
- New dependencies that add functionality

### When to Increment PATCH (0.0.X)
- Bug fixes that don't change the API
- Security patches
- Performance improvements
- Documentation updates
- Internal refactoring

## Pre-release Versions

For pre-release versions, use the format: `MAJOR.MINOR.PATCH-IDENTIFIER`

Examples:
- `0.1.0-alpha` - Alpha release
- `0.1.0-beta` - Beta release
- `0.1.0-rc.1` - Release candidate 1
- `1.0.0-alpha.1` - First alpha of version 1.0.0

## Release Process

1. **Update Version**: Update the version in all locations:
   - Root `VERSION` file
   - `dobee-client/package.json`
   - `dobee-server/pom.xml`

2. **Commit Changes**: Commit version updates with message:
   ```
   chore: bump version to X.Y.Z
   ```

3. **Create Git Tag**: Tag the release:
   ```bash
   git tag -a vX.Y.Z -m "Release version X.Y.Z"
   git push origin vX.Y.Z
   ```

4. **Update Changelog**: Document changes in `CHANGELOG.md` (if maintained)

## Version Synchronization

All components (client, server) should maintain the same version number to ensure consistency across the project. When releasing, update all version locations simultaneously.

## Examples

### Example 1: Bug Fix
- Current: `0.1.0`
- After fixing a bug: `0.1.1`

### Example 2: New Feature
- Current: `0.1.0`
- After adding a new API endpoint: `0.2.0`

### Example 3: Breaking Change
- Current: `0.1.0`
- After removing a deprecated endpoint: `1.0.0`

## References

- [Semantic Versioning 2.0.0 Specification](https://semver.org/)
- [Project VERSION file](../VERSION)
