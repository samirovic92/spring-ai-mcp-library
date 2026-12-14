# Spring AI MCP Library

A hands-on example of building a **Model Context Protocol (MCP) server** with **Spring AI** and **Spring Boot**.

The server exposes a small in-memory book library to AI assistants such as Claude, so that an LLM can search the catalogue, borrow and return books, and add new titles, all through the standard MCP protocol.

The project is meant as a learning resource. It shows, in a few short classes, every kind of capability an MCP server can offer: **tools**, **resources**, **prompts** and **completions**.

## What is MCP?

The [Model Context Protocol](https://modelcontextprotocol.io) is an open standard that lets AI applications connect to external data and actions in a uniform way. An MCP **server** publishes capabilities; an MCP **client** (Claude Desktop, Claude Code, an IDE, or your own Spring AI app) discovers them and lets the model use them.

Spring AI provides annotations (`@McpTool`, `@McpResource`, `@McpPrompt`, `@McpComplete`) that turn ordinary Spring beans into MCP capabilities, with no protocol code to write by hand.

## Features

| Capability | Name | Description |
|---|---|---|
| Tool | `search_books` | Search books by text in the title or author (read-only) |
| Tool | `borrow_book` | Borrow an available book by ISBN; sends a log message to the client |
| Tool | `return_book` | Return a borrowed book by ISBN |
| Tool | `add_book` | Add a new book to the library |
| Resource | `library://books/{isbn}` | A single book as JSON |
| Completion | `library://books/{isbn}` | Auto-completes ISBNs as the user types |
| Prompt | `recommend` | Asks the model for a reading recommendation on a topic |

Errors thrown by a tool (unknown ISBN, book already borrowed) are returned to the model as tool errors, so it can explain the problem or try something else.

The library starts with three books: *Effective Java*, *Spring in Action* and *Clean Code*. Data lives in memory and resets on restart.

## Tech stack

- Java 21
- Spring Boot 4.2
- Spring AI 2.1 (`spring-ai-starter-mcp-server-webmvc`)
- Maven (wrapper included)

## Project structure

```
spring-ai-mcp-library/
├── pom.xml                              # Parent POM (Spring Boot + Spring AI BOM)
└── library-mcp-server/
    └── src/main/
        ├── java/com/example/library/
        │   ├── LibraryMcpServerApplication.java   # Spring Boot entry point
        │   ├── Book.java                          # Book record
        │   ├── BookRepository.java                # In-memory store with sample data
        │   ├── LibraryTools.java                  # MCP tools
        │   └── LibraryResourcesAndPrompts.java    # MCP resource, completion and prompt
        └── resources/
            ├── application.yml                    # HTTP (Streamable HTTP) transport
            └── application-stdio.yml              # STDIO transport profile
```

The parent POM is set up as a multi-module build so that an MCP **client** module (`library-mcp-client`) can be added next to the server.

## Getting started

### Prerequisites

- JDK 21 or later

### Build

```bash
./mvnw clean package
```

### Run over HTTP (Streamable HTTP)

```bash
./mvnw -pl library-mcp-server spring-boot:run
```

The MCP endpoint is available at `http://localhost:8081/mcp`.

### Run over STDIO

In this mode the client starts the server as a subprocess and talks to it over stdin/stdout. Logs go to `library-mcp-server.log` so that stdout carries only JSON-RPC messages.

```bash
java -jar library-mcp-server/target/library-mcp-server-0.0.1-SNAPSHOT.jar --spring.profiles.active=stdio
```

## Connecting a client

### Claude Code

HTTP transport (with the server running):

```bash
claude mcp add --transport http library http://localhost:8081/mcp
```

STDIO transport:

```bash
claude mcp add library -- java -jar /absolute/path/to/library-mcp-server-0.0.1-SNAPSHOT.jar --spring.profiles.active=stdio
```

### Claude Desktop

Add this to `claude_desktop_config.json`:

```json
{
  "mcpServers": {
    "library": {
      "command": "java",
      "args": [
        "-jar",
        "/absolute/path/to/library-mcp-server-0.0.1-SNAPSHOT.jar",
        "--spring.profiles.active=stdio"
      ]
    }
  }
}
```

### MCP Inspector

To explore the server interactively:

```bash
npx @modelcontextprotocol/inspector
```

Then connect with transport **Streamable HTTP** and URL `http://localhost:8081/mcp`.

## Example prompts

Once connected, try asking your assistant:

- "Which books by Joshua Bloch are in the library?"
- "Borrow *Clean Code* for me."
- "Add the book *Domain-Driven Design* by Eric Evans, published in 2003, ISBN 978-0321125217."
- Use the `recommend` prompt with the topic `Java`.

## Security note

The HTTP transport has **no authentication**. The server binds to `127.0.0.1` so it is reachable only from your own machine. Add authentication (for example with Spring Security and OAuth2) before exposing it on a network.

## License

This project is provided as an educational example.
