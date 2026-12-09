# hub-usage-example

Spring Boot logging examples for logstash-hub.

## Documentation

- [Logback](logbook/README.md): console output, TCP JSON logging, custom async appender, and build/run instructions.
- Log4j2: documentation to be added later.

The project currently uses a single Maven module. Application source and logging
configuration are in `src/`; `logbook/` contains the Logback documentation.

## Quick start

Requires JDK 17 or newer. Run from the repository root:

```sh
./mvnw clean verify
./mvnw spring-boot:run
```

On Windows, use `mvnw.cmd` instead of `./mvnw`.
