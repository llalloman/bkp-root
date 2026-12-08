# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/es-ES/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Changed

- Country responses include shared read-only audit information; updates flush before returning the optimistic-lock version.
- BREAKING: country identifiers and country references in city, region, and enterprise APIs now use UUIDs.
- Country now uses the corporate UUID, audit, and optimistic-locking base entity. Apply the documented PostgreSQL migration before deploying this version.

## [1.0.0] yyyy-mm-dd

### Add

- New project

[Unreleased]: git clone https://user@bitbucket.org/corporacionfavorita/bkp-root-root-root.git
[1.0.0]: https://bitbucket.org/corporacionfavorita/bkp-root-root-root/commits/tag/1.0.0
