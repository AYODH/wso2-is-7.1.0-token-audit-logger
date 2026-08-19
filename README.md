# wso2-is-7.1.0-token-audit-logger

[![Build](https://github.com/AYODH/wso2-is-7.1.0-token-audit-logger/actions/workflows/build.yml/badge.svg)](https://github.com/AYODH/wso2-is-7.1.0-token-audit-logger/actions/workflows/build.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)
[![Java 17](https://img.shields.io/badge/Java-17-orange.svg)](https://openjdk.org/projects/jdk/17/)
[![WSO2 IS 7.1.0](https://img.shields.io/badge/WSO2%20IS-7.1.0-000000.svg)](https://wso2.com/identity-server/)

Logs the client ID and grant type of every OAuth2 access token issued or
refreshed by WSO2 Identity Server, to both `wso2carbon.log` and `audit.log`.

Useful when you need per-client visibility into token issuance — e.g. tracking
which clients are still on an old grant type during a migration, or auditing
token activity without standing up a full analytics pipeline.

## Requirements

- WSO2 Identity Server **7.1.0**
- Java **17**
- Maven

The build compiles against jars from a local WSO2 IS install (system-scoped
dependencies in `pom.xml`), so you need a local WSO2 IS 7.1.0 install to build
against.

## Build

Point the build at your local WSO2 IS install, either via an environment
variable:

```
export WSO2_IS_HOME=/path/to/wso2is-7.1.0
mvn clean package
```

or by passing it directly:

```
mvn clean package -Dwso2.is.home=/path/to/wso2is-7.1.0
```

Output: `target/wso2-is-7.1.0-token-audit-logger-1.0-SNAPSHOT.jar`

## Deploy

1. Copy the jar into the server:
   ```
   cp target/wso2-is-7.1.0-token-audit-logger-1.0-SNAPSHOT.jar <WSO2_IS_HOME>/repository/components/dropins/
   ```

2. Add this to `deployment.toml` (enables the listener — without it, nothing
   gets logged even though the bundle is deployed):
   ```toml
   [[event_listener]]
   id = "token_issuance_info_logger"
   type = "org.wso2.carbon.identity.core.handler.AbstractIdentityHandler"
   name = "io.github.ayodh.wso2tokenlogger.TokenIssuanceInfoLogger"
   order = 1
   enable = true
   ```

3. Restart the server.

## Verify

Check `repository/logs/wso2carbon.log` for a clean registration line, no
`BundleException`:

```
INFO {io.github.ayodh.wso2tokenlogger.internal.TokenIssuanceInfoLoggerServiceComponent} - TokenIssuanceInfoLogger registered as an OAuthEventInterceptor OSGi service.
```

Then issue a token and a token refresh, and check:

- `wso2carbon.log`:
  ```
  INFO {io.github.ayodh.wso2tokenlogger.TokenIssuanceInfoLogger} - Token issued | clientId=<id> grantType=<type>
  ```
- `audit.log`:
  ```
  INFO {AUDIT_LOG} - Initiator : <id> | Action : issue-access-token | Target : <id> | Data : { Client Id : <id>, Grant Type : <type> } | Result : Success
  ```

## Notes

- Covers both new token issuance and refresh-token requests — these are
  separate callbacks in WSO2's OAuth interceptor (`onPostTokenIssue` /
  `onPostTokenRenewal`), both implemented here.
- If you bump any of the system-scoped jar versions in `pom.xml`, re-check
  the `Import-Package` version ranges in the bundle plugin config — they're
  pinned by hand to match what the target server actually exports, not
  auto-computed, since auto-computed ranges have caused bundle resolution
  failures on this server before.

## License

MIT — see [LICENSE](LICENSE).
