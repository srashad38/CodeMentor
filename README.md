# CodeMentor AI

CodeMentor AI is a Spring Boot web application that gives students guided debugging feedback. It uses Groq for analysis and stores the ten most recent successful analyses in a local H2 database.

## Features

- Explanations, issues, progressive hints, test cases, and corrected code
- Eight programming languages
- Persistent local analysis history
- Responsive interface with examples, character counting, loading state, and copy-to-clipboard
- Input validation and friendly provider errors
- API credentials kept outside source control

## Run locally

Create `.env.properties` in the project root:

```properties
GROQ_API_KEY=your_key_here
```

Then run:

```bash
mvn spring-boot:run
```

Open <http://localhost:8080>.

## Rehearse the demo offline

From the project root, run:

```bash
CODEMENTOR_REHEARSAL=true SERVER_ADDRESS=127.0.0.1 SERVER_PORT=8081 \
SPRING_DATASOURCE_URL=jdbc:h2:file:./data/rehearsal ./mvnw spring-boot:run
```

Open <http://localhost:8081>. Select any language, then use **Load simple** or
**Load complex**. Rehearsal mode uses prepared feedback for the 16 bundled inputs
and does not contact Groq. It accepts exact examples with optional surrounding
whitespace. The separate database keeps rehearsal history out of normal analysis.
Restart with the regular run command to analyze other code with Groq.

## Test

```bash
mvn test
```

The local database is created under `data/`. Both `data/` and `.env.properties` are ignored by Git.
