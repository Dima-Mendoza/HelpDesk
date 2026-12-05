# Verification status

- All Java sources compiled using `javac --release 17 -encoding UTF-8` on OpenJDK 21.0.12.1.
- Local model check: 16/16 status-transition combinations passed (ModelChecks.java, no database).
- Original `Diagnostics.java` compared byte-for-byte with the supplied archive; no changes.
- Original source SHA-256: `80d70509539ef895b56bb6681431e8cfb2a2dde444770dc4e46c1b9c237619b4`.
- PostgreSQL, Maven and Docker were unavailable in the build environment, and dependency download was unavailable. The integration suites and SQL were not executed here.
- Expected results after local execution: base 11 PASS / 0 FAIL; additional 5 PASS / 0 FAIL. These are acceptance targets, not observed results.
