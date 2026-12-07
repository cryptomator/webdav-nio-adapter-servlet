# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

The changelog starts with version 1.2.10.
Changes to prior versions can be found on the [Github release page](https://github.com/cryptomator/webdav-nio-adapter-servlet/releases).


## [Unreleased](https://github.com/cryptomator/webdav-nio-adapter-servlet/compare/2.0.0...HEAD)

No changes yet.


## [2.0.0](https://github.com/cryptomator/webdav-nio-adapter-servlet/releases/tag/2.0.0) - 2026-12-07

### Added
* Module descriptor (`module-info.java`): the jar is now a named module `org.cryptomator.frontend.webdav.servlet` instead of an automatic module, exporting `org.cryptomator.webdav.core.filters` and `org.cryptomator.webdav.core.servlet` ([#139](https://github.com/cryptomator/webdav-nio-adapter-servlet/pull/139))

### Changed
* **[BREAKING]** Update release target to JDK 25
* **[BREAKING]** Migrate from `javax.servlet` to `jakarta.servlet` namespace, requiring a Servlet 6.0 (Jakarta EE 10) container or newer
    * Replaced `javax.servlet:javax.servlet-api` 4.0.1 by `jakarta.servlet:jakarta.servlet-api` 6.0.0
    * Replaced `org.apache.jackrabbit:jackrabbit-webdav` 2.22.5 by its jakarta repackaging `org.cryptomator:jackrabbit-webdav-jakarta` 2.22.5.1
* `COPY` of a folder copies contained symbolic links as links instead of their targets; if a link or other special file can't be copied, it is skipped with a warning in the log

### Removed
* Dependency `com.google.guava:guava` ([#139](https://github.com/cryptomator/webdav-nio-adapter-servlet/pull/139))
* Transitive dependency `org.apache.httpcomponents:httpcore`, which was only used by the client-side classes of jackrabbit-webdav ([#139](https://github.com/cryptomator/webdav-nio-adapter-servlet/pull/139))

### Fixed
* `PROPFIND` requests with `<propname/>` on a folder failed with an `UnsupportedOperationException`
* Requests could access files outside the root directory via absolute paths or `.`/`..` path segments


## [1.2.15] - 2026-10-08

Rerelease of 1.2.14. No user facing changes.


## [1.2.14] - 2026-10-08

### Changed
* Updated dependencies:
    * `org.apache.jackrabbit:jackrabbit-webdav` from version 2.22.4 to 2.22.5


## [1.2.13] - 2026-09-25

### Changed
* Updated dependencies:
    * `org.apache.jackrabbit:jackrabbit-webdav` from version 2.22.3 to 2.22.4
    * `org.slf4j:slf4j-api` from version 2.0.17 to 2.0.20


## [1.2.12] - 2026-03-03

### Fixed
* Fixed logging requests paths in non-debug mode ([#101](https://github.com/cryptomator/webdav-nio-adapter-servlet/pull/101))


## [1.2.11] - 2026-02-17

### Changed
* Pin CI actions ([#96](https://github.com/cryptomator/webdav-nio-adapter-servlet/pull/96))
* Updated dependencies:
    * `org.apache.jackrabbit:jackrabbit-webdav` from version 2.22.2 to 2.22.3
    * `com.google.guava:guava` from version 33.4.8-jre to 33.5.0-jre


## [1.2.10] - 2025-09-08

### Added
* File CHANGELOG.md to keep track of changes for non-project users

### Changed
* Updated `org.apache.jackrabbit:jackrabbit-webdav` from version 2.22.0 to 2.22.2
* Updated `com.google.guava:guava` from version 33.4.0-jre to 33.4.8-jre
