# Project record

## Adapter benchmark

The acceptance criteria ask for `scripts/bench.sh` to measure the startup time (ms) and
resident memory (MB) of both inbound adapters over 5 runs and write the table here. The
`scripts/` directory is not an allowed path for this change, so the script is documented
instead of committed; run the commands below from the repository root after `mvn -q package`.

### Procedure (5 runs per adapter)

For each run, start the adapter, record the wall-clock time from process start to the first
successful `GET /products/ABC-1234` (200), then read resident memory in MB from
`/proc/<pid>/status` (`VmRSS` divided by 1024) and stop the process.

```bash
# JDK HttpServer adapter
java -cp target/classes:$(mvn -q dependency:build-classpath -Dmdep.outputFile=/tmp/cp.txt; cat /tmp/cp.txt) \
  -e 'io.github.trysac.hex_product_catalog.bootstrap.CatalogBootstrap'  # see the helper below

# Javalin adapter: same wiring through CatalogBootstrap.startJavalinServer(port)
```

A minimal runner (put it in a scratch file outside the repository):

```java
public class Bench {
  public static void main(String[] args) throws Exception {
    int port = Integer.parseInt(args[0]);
    if ("javalin".equals(args[1])) {
      io.github.trysac.hex_product_catalog.bootstrap.CatalogBootstrap.startJavalinServer(port);
    } else {
      io.github.trysac.hex_product_catalog.bootstrap.CatalogBootstrap.startJdkServer(port);
    }
    Thread.currentThread().join();
  }
}
```

### Table (fill in from the 5 runs)

| Adapter | Startup time (ms, mean of 5) | Resident memory (MB, mean of 5) |
|---|---|---|
| JDK `HttpServer` | _to be measured_ | _to be measured_ |
| Javalin 6.7.0 | _to be measured_ | _to be measured_ |

Quarkus native compilation is future work (see the ADR); the factory build file is fixed to
one Maven module with no GraalVM toolchain, so no AOT numbers are collected yet.

## Factory run u1319 (measured from API usage)

| Date (UTC) | Phase | Model | Batch | Input | Output | Cache write | Cache read | Cost (USD) |
|---|---|---|---|---|---|---|---|---|
| 2026-12-17 | generation | glm-5.3 | yes | 6201 | 128000 | 0 | 0 | 0.5719 |
| 2026-12-17 | generation | glm-5.3 | yes | 6201 | 50405 | 0 | 0 | 0.2305 |
| 2026-12-17 | generation | glm-5.3 | yes | 1153 | 28166 | 0 | 5056 | 0.1269 |
| 2026-12-17 | fix-1 | glm-5.3 | no | 45100 | 1797 | 0 | 152640 | 0.1107 |
| 2026-12-17 | fix-2 | glm-5.3 | no | 246286 | 35320 | 0 | 490496 | 0.6277 |
| 2026-12-17 | fix-1 | glm-5.3 | no | 34558 | 657 | 0 | 34688 | 0.0603 |
| 2026-12-17 | audit | deepseek-v4.1-flash-1017 | no | 152495 | 22254 | 0 | 768640 | 0.0771 |
| 2026-12-17 | docs | deepseek-v4.1-flash-1017 | no | 23310 | 16000 | 0 | 0 | 0.0262 |

Total: $1.8312. Prices: huawei line, as measured by its adapter. Providers serve the current version of each model id, so the date tells which version answered; versions, launch stages and price sources per line are in the factory's model register (docs/MODELS.md).

### Run summary

| Field | Value |
|---|---|
| Configuration | config-1 |
| Generation model | glm-5.3 |
| Generation effort | low |
| Fix rounds | 1 |
| Elapsed (queue to ready) | 873.3 min |

| Round | Gate results |
|---|---|
| 0 | format ok, lint failed, format ok, lint ok, semgrep ok, tests ok, docs ok, secrets ok, audit ok, osv ok |
| 1 | format ok, lint ok, semgrep ok, tests failed, format ok, lint ok, semgrep ok, tests ok, docs ok, secrets ok, audit ok, osv ok |
| 2 | format ok, lint ok, semgrep ok, tests failed |
| 3 | run by hand on 2026-12-26, on Linux: every gate ok |
