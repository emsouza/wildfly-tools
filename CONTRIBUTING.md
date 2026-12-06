# Contributing

Thanks for contributing to WildFly Tools.

## Prerequisites

- Java 21+
- Maven 3.9.x (Maven 3.10 is currently incompatible with Tycho 5.0.3)

## Build and test

```bash
mvn clean install
```

Tests run automatically with the build.

## Pull requests

- Keep each change focused and explain the problem it solves.
- Add or update tests when changing non-trivial logic.
- Update the documentation when behavior or build instructions change.
- New source files must carry the EPL-2.0 copyright header used by the project.

## Reporting bugs

Open an issue with the steps to reproduce, the Eclipse version, the WildFly
Tools version, and the relevant log entries from the Eclipse error log.
