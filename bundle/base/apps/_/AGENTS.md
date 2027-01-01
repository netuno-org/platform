# Netuno Platform Application — AI Agent Guide

## Overview

Netuno is a polyglot, low-code web application platform written in Java and
designed to run on GraalVM. It provides the core capabilities needed to rapidly
build applications around specific business logic, including a CLI and an
integrated web server. The platform supports multiple programming languages so
developers can work in the language they are most comfortable with while using
a unified development environment.

---

## Core Capabilities

- **CLI (Command Line Interface)** – Command-line tooling for managing and running Netuno applications.
- **Web Server** – Integrated web server for serving applications.
- **REST & OpenAPI** – Built-in support for REST APIs and OpenAPI specifications.
- **Cron Jobs** – Scheduled task execution.
- **Monitor & Alerts** – Application monitoring and alerting capabilities.

---

## Technical Stack

| Category | Details |
|---|---|
| **Core Language** | Java |
| **Runtime** | GraalVM |
| **Supported Languages** | JavaScript/ES6, TypeScript, Groovy, JRuby (Ruby), GraalPy (Python), Kotlin, CajuScript |
| **Build Tools** | Maven, Bun, NodeJS |
| **Platforms** | Linux, macOS, Windows |

---

## Key Features

- **Hot Reload** – No server restart is required when code changes; updated code is picked up automatically.
- **Unified Console** – Server-side logs, client-side logs (`bun run watch`), and other output are integrated into a single console.
- **Polyglot Development** – Application logic can be written in JavaScript/TypeScript, Groovy, Ruby, Python, Kotlin, or CajuScript within the same platform.
- **Low-Code Approach** – Applications can be built quickly around business logic with minimal boilerplate.

---

## Core Platform Source

Platform repository: [netuno-org/platform](https://github.com/netuno-org/platform)

Main Java projects:

- [netuno.cli](https://github.com/netuno-org/platform/tree/main/netuno.cli) – Command-line interface and server.
- [netuno.proteu](https://github.com/netuno-org/platform/tree/main/netuno.proteu) – Core HTTP layer.
- [netuno.psamata](https://github.com/netuno-org/platform/tree/main/netuno.psamata) – Data and utility components.
- [netuno.tritao](https://github.com/netuno-org/platform/tree/main/netuno.tritao) – Application platform.

The CLI initializes the Jetty HTTP server with the Proteu Java web application
in this [base folder](https://github.com/netuno-org/platform/tree/main/bundle/base/core/web).
All JAR dependencies required for the local installation are included in the
final bundle.

Proteu contains the [Enterprise servlet](https://raw.githubusercontent.com/netuno-org/platform/refs/heads/main/netuno.proteu/src/main/java/org/netuno/proteu/Enterprise.java),
which processes every HTTP request.

The [Dynamic (back-end) URLs](https://raw.githubusercontent.com/netuno-org/platform/refs/heads/main/netuno.proteu/src/main/java/org/netuno/proteu/DynamicURL.java)
processor handles other Java classes and Netuno application services.

The Proteu [Faros](https://raw.githubusercontent.com/netuno-org/platform/refs/heads/main/netuno.proteu/src/main/java/org/netuno/proteu/Faros.java)
interface is implemented by Tritao [Hili](https://raw.githubusercontent.com/netuno-org/platform/refs/heads/main/netuno.tritao/src/main/java/org/netuno/tritao/hili/Hili.java),
and the Proteu [Events](https://raw.githubusercontent.com/netuno-org/platform/refs/heads/main/netuno.proteu/src/main/java/org/netuno/proteu/Events.java)
interface is implemented by Tritao [ProteuEvents](https://raw.githubusercontent.com/netuno-org/platform/refs/heads/main/netuno.tritao/src/main/java/org/netuno/tritao/proteu/ProteuEvents.java).

The CLI, Proteu, and Tritao use many features provided by Psamata.

---

## Documentation

- Official documentation: [doc.netuno.org](https://doc.netuno.org)
- All documentation Markdown files: https://github.com/netuno-org/doc/tree/main/docs

Always consult the relevant documentation before implementing a feature that
relies on Netuno-specific behavior.

---

## Application Structure

This folder contains a Netuno Platform application.

Main subfolders:

- **config** – General configuration files for the application and environments.
- **dbs** – Database files, such as the embedded H2 database.
- **docs** – Project documentation and other reference documents.
- **public** – Public static content served directly by URL, such as images, JavaScript, and CSS.
- **server** – Backend code, including services, jobs, templates, reports, setup scripts, actions, components, and core hooks.
- **storage** – File storage used by application data and code.
- **ui** – Backoffice user interface, implemented as a React/Vite/Ant Design project.
- **website** – Independent public frontend, usually implemented as a React/Vite/Ant Design project.

For more details, see the [Folders Overview](https://raw.githubusercontent.com/netuno-org/doc/refs/heads/main/docs/library/app-structure/folders-overview.md)
and [Apps Understanding](https://raw.githubusercontent.com/netuno-org/doc/refs/heads/main/docs/academy/understand/apps).

The application folder is normally placed inside the Netuno `apps` folder,
for example `netuno/apps/my_app`.

To start the server with this application from the Netuno root folder, run a
command such as:

```bash
./netuno server app=my_app
```

Depending on the installation, the equivalent launcher may be:

```bash
./netuno.sh server -a=my_app
```

---

## Configuration and Environment

See the [application configuration documentation](https://raw.githubusercontent.com/netuno-org/doc/refs/heads/main/docs/academy/explore/configuration.md).

For customizable application hosts (domains) and base URLs, see the
[custom URLs tutorial](https://raw.githubusercontent.com/netuno-org/doc/refs/heads/main/docs/academy/server/custom-urls.md).

For external applications, the Netuno root folder can be configured in
`.netuno-local.json`.

---

## Backend Development

The backend is built inside the **server** folder. See the
[server folder documentation](https://raw.githubusercontent.com/netuno-org/doc/refs/heads/main/docs/library/app-structure/server.md)
and the [backend tutorials](https://doc.netuno.org/docs/category/backend-server).

### Services

API REST service examples:

- [Demo App](https://github.com/netuno-org/platform/tree/main/bundle/base/apps/demo/server/services)
- [ReAuthKit](https://github.com/netuno-org/reauthkit/tree/main/server/services) – Web authentication application toolkit.
- [Cluar](https://github.com/netuno-org/cluar/tree/main/server/services) – Content management and multilingual websites.
- [Diversa21](https://github.com/netuno-org/diversa21/tree/main/server/services) – Social platform.

Each service is available at a local URL such as:

- `http://localhost:9000/services/...`

The URL does not include the file extension. The file extension only defines
the language and engine used to process the service.

Services are processed by the Tritao [Service](https://raw.githubusercontent.com/netuno-org/platform/refs/heads/main/netuno.tritao/src/main/java/org/netuno/tritao/Service.java)
class.

JavaScript and TypeScript services should use [Server Types](https://github.com/netuno-org/server-types)
imports for all resources they use. Shared backend code belongs in the
`server/core` folder and should be imported using JavaScript module imports,
as described in the [import documentation](https://raw.githubusercontent.com/netuno-org/doc/refs/heads/main/docs/academy/server/import.md).

Authentication is managed by the Tritao [Auth](https://github.com/netuno-org/platform/blob/main/netuno.tritao/src/main/java/org/netuno/tritao/auth/Auth.java)
class.

The [OpenAPI schema](https://github.com/netuno-org/platform/blob/main/netuno.tritao/src/main/java/org/netuno/tritao/openapi/Schema.java)
generator builds the REST API definition from the JSON schema files placed
alongside service files. See the [OpenAPI documentation](https://raw.githubusercontent.com/netuno-org/doc/refs/heads/main/docs/academy/server/services/openapi.md).

> Every application service should have an OpenAPI input/output schema so
> requests are validated and the API contract stays documented.

WebSocket handling is processed by the CLI [WSEndpoint](https://github.com/netuno-org/platform/blob/main/netuno.cli/src/main/java/org/netuno/cli/ws/WSEndpoint.java)
class. See the [WebSocket documentation](https://raw.githubusercontent.com/netuno-org/doc/refs/heads/main/docs/academy/server/services/websocket.mdx).

The UUID `uid` column is auto-generated, so use it in all services as input (request) and output (response). For better security, never use the numeric `id`!

### Low-Code Resources

All server code, in every supported language, uses Netuno's low-code resources.

Netuno provides resources for common web framework needs and much more.

- All low-code resource source code: [Resource folder](https://github.com/netuno-org/platform/tree/main/netuno.tritao/src/main/java/org/netuno/tritao/resource)
- Resource documentation: [doc.netuno.org/docs/category/resources](https://doc.netuno.org/docs/category/resources)

For example, the Java annotation `@Resource(name = "example")` becomes the
`_example` resource in application server code.

Resources are loaded into the language engine by the [ResourceManager](https://raw.githubusercontent.com/netuno-org/platform/refs/heads/main/netuno.tritao/src/main/java/org/netuno/tritao/resource/ResourceManager.java).

### Database

Database setup examples:

- [Demo App](https://github.com/netuno-org/platform/tree/main/bundle/base/apps/demo/server/setup)
- [ReAuthKit](https://github.com/netuno-org/reauthkit/tree/main/server/setup) – Web authentication application toolkit.
- [Cluar](https://github.com/netuno-org/cluar/tree/main/server/setup) – Content management and multilingual websites.
- [Diversa21](https://github.com/netuno-org/diversa21/tree/main/server/setup) – Social platform.

Setup scripts are processed by the [Setup resource](https://github.com/netuno-org/platform/blob/main/netuno.tritao/src/main/java/org/netuno/tritao/resource/Setup.java).

Database access uses the [DB resource](https://raw.githubusercontent.com/netuno-org/platform/refs/heads/main/netuno.tritao/src/main/java/org/netuno/tritao/resource/DB.java).

> See the full [database documentation](https://github.com/netuno-org/doc/tree/main/docs/academy/server/database).

Prefer `_db.form(...)` for database operations. See the
[DB Form operations documentation](https://raw.githubusercontent.com/netuno-org/doc/refs/heads/main/docs/academy/server/database/db-form-operations.md)
and the [DBFormOperation source code](https://github.com/netuno-org/platform/blob/main/netuno.tritao/src/main/java/org/netuno/tritao/db/form/DBFormOperation.java).

### Backoffice Forms

Every application has its own backoffice. In local development, the default
URL is:

- `http://localhost:9000/`

Each database table becomes a backoffice Form built dynamically; this is a
core concept of Netuno. Each Form contains Components, and each Component
represents the input for a column.

For advanced Component customization or debugging, use these platform sources
as reference:

- [Java core code](https://github.com/netuno-org/platform/tree/main/netuno.tritao/src/main/java/org/netuno/tritao/com)
- [Templates](https://github.com/netuno-org/platform/tree/main/bundle/base/core/web/netuno/templates/sbadmin/com)
- [JavaScript/CoffeeScript core code](https://github.com/netuno-org/platform/blob/main/bundle/base/core/web/netuno/scripts/sbadmin/netuno/core.coffee)

Standard CRUD forms should be defined through the setup schema scripts and the
component properties supported by Netuno. Consult the platform sources above
only when you need to understand or change how a Component renders, validates,
or saves data. The Select component is primarily used for table relationships.

Organize the forms in a hierarchy, filling the Parent field from most important to
all dependent or sub-related forms, a maximum of 3 levels, for better organization.

---

## Frontend Development

For frontend development:

- The `ui` folder contains the backoffice dashboard and related features.
- The `website` folder is typically used for an independent public frontend.

> See the [React website creation guide](https://raw.githubusercontent.com/netuno-org/doc/refs/heads/main/docs/academy/website/create.md).

Frontend examples:

- [ReAuthKit](https://github.com/netuno-org/reauthkit/tree/main/website) – Web authentication application toolkit.
- [Cluar](https://github.com/netuno-org/cluar/tree/main/website) – Content management and multilingual websites.
- [Diversa21](https://github.com/netuno-org/diversa21/tree/main/website) – Social platform.

Netuno provides its own clients, and frontend development should always use
these modules:

- [HTTP client](https://raw.githubusercontent.com/netuno-org/service-client/refs/heads/main/README.md)
- [Authentication client](https://raw.githubusercontent.com/netuno-org/auth-client/refs/heads/main/README.md)
- [WebSocket client](https://raw.githubusercontent.com/netuno-org/ws-client/refs/heads/main/README.md)

---

## Rules for AI Agents

Before making changes:

1. **Read first.** Inspect the relevant files and existing patterns before
   editing. Do not assume how a Netuno resource or service behaves.
2. **Prefer existing conventions.** Follow the structure, naming, and style
   already used in this application.
3. **Keep contracts aligned.** Whenever a backend service or database field
   changes, update the corresponding frontend calls, response handling, and
   OpenAPI schemas.
4. **Use `_db.form(...)`.** Prefer the DB Form API for database operations over
   raw SQL unless raw SQL is required for complex queries.
5. **Document every service with OpenAPI.** Add or update `*.in.json` and
   `*.out.<status>.json` files for every service, plus `_schema` definitions
   when response/request shapes are reused. Verify the generated definition at
   `/services/_openapi.json`.
6. **Respect authentication.** Never expose protected application services.
   Update `server/core/_service_config.js` deliberately, and account for CORS
   preflight requests when enforcing authentication.
7. **Respect validation.** Keep input schemas aligned with the actual payloads
   sent by the frontend. Invalid schemas can reject legitimate requests with
   HTTP 400.
8. **Use the provided clients in frontend code.** Use `@netuno/service-client`,
   `@netuno/auth-client`, and `@netuno/ws-client` instead of ad hoc HTTP
   handling.
9. **Do not edit generated files by hand.** Files such as
   `_schema-form-*.js` and generated `reauthkit.js` configuration files are
   produced by Netuno or application hooks.
10. **Verify your work.** Start the application, exercise the affected
    endpoints or UI flows, validate OpenAPI output, and rebuild frontend
    bundles after source changes.
11. **Do not destroy user data.** Preserve existing database records and stored
    files unless the task explicitly requires removing them.

### Frontend build commands

Use Bun inside the relevant frontend folder (`ui` or `website`):

```bash
bun install
bun run build
```

For backoffice development, `bun run watch` recompiles the UI bundle automatically
when configured in `config/_development.json`.

### OpenAPI commands and endpoints

- Swagger/OpenAPI UI: `http://localhost:9000/services/_openapi`
- Raw OpenAPI JSON: `http://localhost:9000/services/_openapi.json`

Always check the generated JSON after adding or changing service schemas.
