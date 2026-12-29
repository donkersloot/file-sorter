# FileSorter

A Java utility program that recursively sorts files from an input directory into an output directory based on their last modified date. Files are organized into `YYYY/MM` folders within the destination path.

## Features

- Scans an input directory and subdirectories for files.
- Extracts the "last modified" timestamp of each file.
- Moves the file to `[output_dir]/YYYY/MM/filename` based on the file timestamp.
- Safely skips moving a file if another file with the same name already exists in the target structure, writing an explanation to the terminal.
- Reports its version at startup and supports a standalone `--version` / `-v` flag.

## Prerequisites

- **To run a release:** Java Runtime Environment (JRE) 8 or later.
- **To build from source:** Java Development Kit (JDK) 8 or later, and Apache Maven 3.6 or later.

---

## Option 1: Use a Release (Recommended)

Download the latest `file-sorter-<version>.jar` from the [Releases page](https://github.com/donkersloot/file-sorter/releases), then run the program by passing in the input directory and output directory as arguments:

```bash
java -jar file-sorter-1.0.0.jar <path_to_input_dir> <path_to_output_dir>
```

The release JAR is fully self-contained: it has no external dependencies and runs on any Java 8+ runtime.

---

## Option 2: Build from Source

From the root of the repository (the folder containing `pom.xml`), build the project with Maven:

```bash
mvn clean package
```

This compiles the source, runs the automated tests, and produces the executable JAR at `target/file-sorter-1.0.0.jar`.

After building, run the program via the command line by passing in the input directory and output directory as arguments:

```bash
java -jar target/file-sorter-1.0.0.jar <path_to_input_dir> <path_to_output_dir>
```

---

## Running Automated Tests

The project includes an automated test suite (JUnit 4) that verifies the file sorting behavior by creating temporary files with specific modified dates, running the program, and checking the output directory structure.

To run the tests:

```bash
mvn test
```

---

### Example Usage

Assuming you have `input` and `output` folders in the same directory:

```bash
java -jar file-sorter-1.0.0.jar input output
```

Output directory structure will look like:
```text
output/
  ├── 2026/
  │   ├── 01/
  │   │   └── my_document.txt
  │   └── 02/
  │       ├── photo1.jpg
  │       └── photo2.png
  └── 2025/
      └── 12/
          └── old_notes.md
```

---

## How Releases Are Built

Releases are built automatically by GitHub Actions. Pushing a version tag (e.g., `v1.0.0`) triggers the [release workflow](.github/workflows/release.yml), which verifies that the tag is valid semver and matches the pom version, compiles the project with JDK 8, runs the test suite, and attaches the resulting `file-sorter-<version>.jar` to a new GitHub Release. A [CI workflow](.github/workflows/ci.yml) additionally builds and tests every push to `main` and every pull request, and verifies that the pom version is valid semver.

## Versioning and Releases

This project uses [Semantic Versioning](https://semver.org/spec/v2.0.0.html) with `v`-prefixed tags (`vMAJOR.MINOR.PATCH`). The CLI and output layout are part of the public interface, so changes follow the same rules:

| Bump | When |
| --- | --- |
| **MAJOR** | Breaking changes: removing/renaming CLI arguments, changing the `YYYY/MM` output directory layout, behavior changes that break existing user workflows |
| **MINOR** | Backward-compatible additions: new CLI options (e.g. `--version`), new sorting modes |
| **PATCH** | Bug fixes, validation improvements, docs, CI |

### Cutting a release

1. Merge the changes to `main`.
2. Bump `<version>` in `pom.xml` on `main`.
3. Tag that commit and push:

   ```bash
   git tag -a vX.Y.Z -m "vX.Y.Z"
   git push origin vX.Y.Z
   ```

4. The release workflow verifies the tag is valid semver and matches the pom version, builds, runs the tests, and attaches `file-sorter-X.Y.Z.jar` to a new GitHub Release.
