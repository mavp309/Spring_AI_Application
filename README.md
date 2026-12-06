# Spring AI Weather Agent

An agentic AI weather assistant built with Java 21, Spring Boot, and Spring AI. The LLM invokes a live Java `@Tool` method backed by the free Open-Meteo API.

## Does the following

- **Tool Calling:** Uses Spring AI's `@Tool` and `@ToolParam` so the LLM extracts city names from natural language and invokes `WeatherService.getCurrentWeather(...)` to fetch data.
- **Live Global Weather:** Resolves any city name to coordinates via the [Open-Meteo Geocoding API](https://open-meteo.com/en/docs/geocoding-api) and fetches real-time temperature, humidity, precipitation, and wind speed.
- **Scope Guardrails:** Configured with a system prompt in `WeatherController` that restricts responses to weather and weather-related advice.
- **LLM Backend:** Configured for NVIDIA Nemotron via OpenRouter.

## Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Language** | Java 21 (Records, Text Blocks) |
| **Framework** | Spring Boot 3+, Spring Web, Spring AI 2.0+ (`spring-ai-openai`) |
| **LLM Provider** | OpenRouter (`nvidia/nemotron-3.5-lightning:free`) |
| **Weather Data** | Open-Meteo (Geocoding + Forecast APIs) |
| **Frontend** | HTML, CSS, and JavaScript (`fetch`) |
| **Build & Dev Environment** | Maven (`./mvnw`), GitHub Codespaces (`.devcontainer`) |

## Project Structure

```text
.
├── .devcontainer/
│   └── devcontainer.json                     # Java 21, Maven, VS Code extensions, port 8080
├── pom.xml                                   # Maven dependencies (Spring Web & Spring AI OpenAI)
└── src/main/
    ├── java/com/example/weatheragent/
    │   ├── WeatherAgentApplication.java      # Spring Boot entry point
    │   ├── WeatherController.java            
    │   └── WeatherService.java               # calling Open-Meteo via RestClient
    └── resources/
        ├── application.properties            
        └── static/
            └── index.html                    
```

## Workflow

1. A user submits a question in `index.html` (invokes a `GET /ask?q=...`).
2. `WeatherController` forwards the prompt, weather-only `SYSTEM_PROMPT`, and the registered `WeatherService` tool to OpenRouter via Spring AI's `ChatClient`.
3. If the query is weather-related, the model requests a tool call to `getCurrentWeather(city)`.
4. Spring AI's `ToolCallingAdvisor` executes `WeatherService.getCurrentWeather(...)`, which geocodes the city and fetches live metrics from Open-Meteo.
5. The live weather summary is returned to the LLM, which generates a natural language response displayed in the chat UI.

## Getting Started

### Prerequisites

- Java 21 and Maven (pre-configured if using GitHub Codespaces)
- An OpenRouter API Key from [openrouter.ai/keys](https://openrouter.ai/keys)

### 1. Clone or Open in GitHub Codespaces

```bash
git clone https://github.com/mavp309/Spring_AI_weather.git
cd Spring_AI_weather
```

Or click **Code → Codespaces → Create codespace on main** on GitHub to provision Java 21, Maven, and port `8080` forwarding via `.devcontainer/devcontainer.json`.

### 2. Configure Your API Key

**In GitHub Codespaces (recommended):**
1. Go to **GitHub Settings → Codespaces → Secrets → New secret**.
2. Name the secret `SPRING_API`, paste your OpenRouter key, and grant access to this repository.

**Or locally in your terminal:**
```bash
export SPRING_API="your-openrouter-key"
```

### 3. Run 

```bash
./mvnw spring-boot:run
```

## Usage

### Web Chat UI
Open `http://localhost:8080` in your browser and type a question such as:
- "Should I carry an umbrella in London right now?"
- "What's the wind speed and temperature in Tokyo?"

### REST API
```bash
curl -G "http://localhost:8080/ask" \
  --data-urlencode "q=Should I carry an umbrella in London right now?"
```

When the agent invokes the weather tool, you will see a confirmation log in your Spring Boot terminal:
```text
INFO ... WeatherService : getCurrentWeather called for city: London
```
