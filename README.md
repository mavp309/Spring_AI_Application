# Spring AI Multi-Tool Agent (Weather & Database)

An agentic AI assistant built with **Java 21**, **Spring Boot**, **Spring AI 2.0+**, and **Spring JPA**. The LLM autonomously decides when to invoke live Java `@Tool` methods to fetch real-time weather data or run dynamic, read-only SQL queries against a MySQL database, returning formatted responses rendered in a web chat UI.

## Features

- **Multi-Tool Routing:** Uses Spring AI `@Tool` and `@ToolParam` annotations so the LLM decides whether to query live weather, inspect/query MySQL, or combine both in a single turn.
- **Live Global Weather (`WeatherService`):** Geocodes any city via the [Open-Meteo Geocoding API](https://open-meteo.com/en/docs/geocoding-api) and fetches real-time temperature, humidity, precipitation, and wind speed with no weather API key required.
- **Dynamic Read-Only SQL (`DatabaseService`):** Uses `JdbcTemplate` and MySQL's `INFORMATION_SCHEMA` so the agent discovers tables and columns dynamically without hardcoded JPA `@Entity` classes, then executes read-only `SELECT` queries.
- **Structured Output (`AgentResponse`):** Enforces a strict JSON response schema so that only the exact requested fields are returned.
- **Strict Scope Guardrails:** Restricts responses to weather and shop/invoice queries via the system prompt, returning a structured `REFUSED` payload for off-topic requests.
## Tech Stack

| Layer | Tech-Stack|
| :--- | :--- |
| **Language** | Java 21 (Records, Text Blocks) |
| **Framework** | Spring Boot, Spring Web, Spring AI 2.0+ (`spring-ai-openai`), Spring JPA |
| **Database** | MySQL 8.4 / 9 (`mysql-connector-j`, HikariCP) |
| **LLM Provider** | OpenRouter (`nvidia/nemotron-3.5-lightning:free`)|
| **Weather Data** | Open-Meteo (Geocoding + Forecast APIs) |
| **Frontend** | Vanilla HTML, CSS, and JavaScript (`fetch`) |
| **Build & Dev Environment** | Maven Wrapper (`./mvnw`), GitHub Codespaces (`.devcontainer`) |

## Project Structure

```text
.
├── .devcontainer/
│   └── devcontainer.json                     # Java 21, Maven, VS Code extensions
├── pom.xml                                   # Maven dependencies (Web, Spring AI, Spring JPA, MySQL)
├── sqlsetup.sh                            # MySQL setup & seed script for Codespaces
├── shopdb.sql                                # Sample supermarket database & seed data
└── src/main/
    ├── java/com/example/weatheragent/
    │   ├── WeatherAgentApplication.java      # Spring Boot entry point
    │   ├── WeatherController.java            # GET /ask endpoint, ChatClient, system prompt & tools
    │   ├── WeatherService.java               # @Tool calling Open-Meteo via RestClient
    │   ├── AgentResponse.java                # Structured response record (ResultItem)
    │   └── shop/
    │       └── DatabaseService.java          # Dynamic database inspection & read-only SQL @Tool
    └── resources/
        ├── application.properties            # LLM & MySQL configuration via environment variables
        └── static/
            └── index.html                    # Browser chat interface
```

## How It Works

1. A user submits a prompt in `index.html` (or calls `GET /ask?q=...`).
2. `WeatherController` sends the prompt, `SYSTEM_PROMPT`, and registered tools (`WeatherService`, `DatabaseService`) to the configured LLM via Spring AI's `ChatClient`.
3. Depending on the question, invokes:
   - `WeatherService.getCurrentWeather(city)` for live weather metrics.
   - `DatabaseService.runReadOnlyQuery(sql)` (using the live `INFORMATION_SCHEMA` layout) for product inventory, pricing, or invoice totals.
4. The LLM returns JSON conforming to `AgentResponse.class`, which Spring Boot serializes and `index.html` renders in the chat feed.

## Getting Started

### Prerequisites

- **Java 21** (pre-configured in GitHub Codespaces; Maven is included via `./mvnw`)
- **MySQL 8.4+** (local or remote)
- An **OpenRouter** API key

### 1. Clone or Open in GitHub Codespaces

```bash
git clone https://github.com/mavp309/Spring_AI_Application.git
cd Spring_AI_Application
```

Or click **Code → Codespaces → Create codespace on main** on GitHub to provision Java 21, Maven, and port `8080` forwarding automatically.

### 2. Set Up the MySQL Database

**In GitHub Codespaces:**
Run the included setup script to install (if needed), start MySQL, configure the `root` password, and import `shopdb.sql`:

```bash
chmod +x sqlsetup.sh
./sqlsetup.sh
```

**Locally (macOS / Linux / Windows):**
Import the sample database (`products`, `invoices`, `invoice_items`) into your local MySQL instance:

```bash
mysql -u root -p < shopdb.sql
```

### 3. Configure Your API Key

**In GitHub Codespaces (recommended):**
1. Go to **GitHub Settings → Codespaces → Secrets → New secret**.
2. Name the secret `SPRING_API`, paste your OpenRouter key, and grant access to this repository.

**Or locally in your terminal:**
Enter your LLM API key in start.sh (or store them under **GitHub Settings → Codespaces → Secrets**):

```bash
export SPRING_API="<your_LLM_API_key>"
export DB_USER="root"
export DB_PASSWORD="rootpass"
```

### 4. Run the Application

```bash
source start.sh
```

## Usage

### Web Chat UI

Open `http://localhost:8080` in your browser (or click the **Globe icon** next to port `8080` in the Codespaces **Ports** tab) and try:

- **Weather:** *"Should I carry an umbrella in London right now?"*
- **Product Lookup:** *"What is the price of Cheddar Cheese?"*
  - Output: `Cheddar Cheese - price : 6.4`
- **Invoice Line Items:** *"List items and quantities in INV-101"*
  - Output: `INV-101 - Whole Milk - quantity : 2`
- **Invoice Totals:** *"What is the total payable amount for INV-101?"*
- **Multi-Tool Query:** *"Is it raining in Tokyo, and do we have Arabica Coffee Beans in stock?"*

### REST API (`curl`)

```bash
curl -G "http://localhost:8080/ask" \
  --data-urlencode "q=What is the quantity available for milk?"
```

Example JSON response:

```json
{
  "type": "DATABASE",
  "data": [
    {
      "item": "Whole Milk",
      "properties": {
        "stock_quantity": 25
      }
    }
  ]
}
```
