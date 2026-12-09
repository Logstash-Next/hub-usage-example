# Logback example

Spring Boot 4.2.0 example using SLF4J, Logback, and
`logstash-logback-encoder` 9.0. Logs are written as readable text to stdout and
as JSON over TCP through a custom asynchronous appender.

## Requirements

- JDK 17 or newer
- Internet access on the first build to download Maven and dependencies
- A TCP log receiver at `127.0.0.1:38787` to collect JSON logs

The Maven wrapper is in the repository root; installing Maven separately is optional.
Run the commands below from the repository root. Source paths in this document
are relative to the repository root. This directory contains documentation only.

## Build and run

```sh
./mvnw clean verify
./mvnw -q spring-boot:run
```

On Windows, use `mvnw.cmd` instead of `./mvnw`.

Alternatively, run the executable JAR produced by the build:

```sh
java -jar target/hub-usage-example-1.0-SNAPSHOT.jar
```

This is a command-line application. It starts Spring, runs `App` as a
`CommandLineRunner`, and exits. The example emits startup and completion messages,
plus a DEBUG message when enabled. The completion event includes the structured
fields `event=example_completed` and `processedCount=1` in its JSON output.

## Logging configuration

`src/main/resources/logback.xml` is standard Logback configuration, without
Spring-specific XML tags. Its properties come from environment variables or JVM
system properties:

| Property | Default | Purpose |
| --- | --- | --- |
| `APP_NAME` | `hub-usage-example` | JSON `serviceName` field and Spring application name |
| `LOG_LEVEL` | `INFO` | Root logging level |

```sh
APP_NAME=my-service LOG_LEVEL=DEBUG ./mvnw -q spring-boot:run
java -DAPP_NAME=my-service -DLOG_LEVEL=DEBUG -jar target/hub-usage-example-1.0-SNAPSHOT.jar
```

Spring Boot also supports `--logging.level.root=DEBUG` and the
`LOGGING_LEVEL_ROOT` environment variable. `application.properties` configures
Spring's application name, banner, and logging level; standard `logback.xml`
does not directly read that file.

### Console output

The `CONSOLE` appender uses `PatternLayoutEncoder` with UTF-8 and this pattern:

```text
%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n
```

Console output is plain text. This pattern displays the message but does not
include the structured key-value fields or MDC fields.

### TCP JSON output

The configured appender chain is:

```text
Root logger
├── CONSOLE → plain text on stdout
└── ASYNC-SOCKET (CustomizedAsyncDisruptorAppender)
    └── stash (LogstashTcpSocketAppender) → JSON over TCP
```

The TCP destination is currently fixed in `logback.xml`:

```xml
<destination>127.0.0.1:38787</destination>
```

Edit that element to change the receiver. The current configuration does not
use `LOGSTASH_DESTINATION` or `logging.logstash.destination`.

| Setting | Current value |
| --- | --- |
| TCP connection timeout | 2 seconds |
| TCP reconnection delay | 4 seconds |
| TCP shutdown grace period | 60 seconds |
| Custom wrapper ring buffer size | 4096 events |
| Custom wrapper append timeout | 0 — drop events when its buffer is full |
| Caller data capture in the wrapper | Enabled |
| Caller data inclusion in JSON | Enabled |

`LogstashTcpSocketAppender` is itself asynchronous, so this configuration has two
asynchronous stages. The outer wrapper adds the custom event preparation
behavior described below. The 60-second shutdown grace period applies to the TCP
appender, not to the entire application shutdown.

If the receiver is unavailable, console logging continues and the TCP appender
reports connection warnings and retries. Shutdown may wait for queued events;
remaining undelivered events are dropped when the relevant grace period expires.

A matching Logstash pipeline is:

```conf
input {
  tcp {
    port => 38787
    codec => json_lines
  }
}
output {
  stdout { codec => rubydebug }
}
```

### Custom asynchronous appender

`CustomizedAsyncDisruptorAppender` extends
`DelegatingAsyncDisruptorAppender<ILoggingEvent, AppenderListener<ILoggingEvent>>`.
Before handing an event to asynchronous processing, it:

- Adds `PID` and `source_host` to the current thread's MDC when `PID` is absent
  or empty. If `PID` already exists, neither field is changed.
- Uses the process ID and a cached hostname; hostname lookup falls back to
  `unknown` when it fails.
- Calls the superclass's deferred-processing preparation and optionally captures
  caller data, controlled by `includeCallerData`.

The TCP encoder includes only the MDC keys `PID`, `source_host`, and
`transactionId`, alongside its standard fields, structured key-value fields,
and the custom `serviceName` field. The example does not currently set
`transactionId`. To include it for an operation:

```java
try (var ignored = MDC.putCloseable("transactionId", "example-123")) {
    LOGGER.info("Processing operation");
}
```

This snippet uses `org.slf4j.MDC` and an existing SLF4J logger.

## Project layout

- `pom.xml`: Spring Boot parent, Java version, dependencies, and executable JAR plugin
- `src/main/java/com/example/hub/App.java`: Spring Boot entry point and logging runner
- `src/main/java/com/example/hub/CustomizedAsyncDisruptorAppender.java`: MDC enrichment and asynchronous delegation
- `src/main/resources/application.properties`: Spring application name, banner, and logging level
- `src/main/resources/logback.xml`: console formatting, TCP destination, encoders, and appender chain

For more appender options, see the
[logstash-logback-encoder 9.0 documentation](https://github.com/logfellow/logstash-logback-encoder/tree/logstash-logback-encoder-9.0).
