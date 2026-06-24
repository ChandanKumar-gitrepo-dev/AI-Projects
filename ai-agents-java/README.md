# 🤖 AI Agents Project (Java)

A multi-agent AI system built in **Java 17** using the Anthropic Claude API. Agents collaborate in pipelines to research, write, review, code, and plan — each focused on their specialty.

## Architecture

```
Orchestrator
├── Researcher   — Gathers facts and insights
├── Writer       — Turns research into readable content
├── Critic       — Reviews and improves output
├── Coder        — Writes clean Java code
└── Planner      — Breaks goals into actionable steps
```

## Project Structure

```
ai-agents-project/
├── src/main/java/com/aiagents/
│   ├── Main.java                        ← Entry point with 3 demo examples
│   ├── Agent.java                       ← Base Agent class (memory + Claude API)
│   ├── agents/
│   │   └── AgentFactory.java            ← Creates specialized agents
│   └── orchestrator/
│       └── Orchestrator.java            ← Routes tasks, runs pipelines
├── pom.xml                              ← Maven build file
└── README.md
```

## Quick Start

### Prerequisites
- Java 17+
- Maven 3.8+
- Anthropic API key → [console.anthropic.com](https://console.anthropic.com)

### 1. Clone & Build

```bash
git clone https://github.com/YOUR_USERNAME/AI-Projects.git
cd AI-Projects
mvn package -q
```

### 2. Set API Key

```bash
# Linux / macOS
export ANTHROPIC_API_KEY=your_api_key_here

# Windows (Command Prompt)
set ANTHROPIC_API_KEY=your_api_key_here
```

### 3. Run

```bash
java -jar target/ai-agents.jar
```

---

## Usage

### Single Agent Task

```java
Orchestrator orchestrator = new Orchestrator();
orchestrator.register(AgentFactory.createResearcher(apiKey));

String result = orchestrator.run("Researcher", "What is quantum computing?");
System.out.println(result);
```

### Multi-Agent Pipeline

```java
List<PipelineResult> results = orchestrator.runPipeline(List.of(
    new PipelineStep("Researcher", "Research renewable energy trends"),
    new PipelineStep("Writer",     "Write a summary based on: {prev}"),
    new PipelineStep("Critic",     "Review this summary: {prev}")
));
```

> **`{prev}`** is automatically replaced with the previous agent's output.

### Create a Custom Agent

```java
Agent translator = new Agent(
    "Translator",
    "Language Translator",
    "You translate text to French. Be accurate and natural.",
    apiKey
);

orchestrator.register(translator);
String translated = orchestrator.run("Translator", "Hello, how are you?");
```

---

## Available Agents

| Agent      | Role               | Best For                         |
|------------|--------------------|----------------------------------|
| Researcher | Research Analyst   | Facts, summaries, key insights   |
| Writer     | Content Writer     | Blog posts, docs, copy           |
| Critic     | Quality Reviewer   | Feedback, scoring, improvements  |
| Coder      | Software Engineer  | Java code generation             |
| Planner    | Project Planner    | Roadmaps, task breakdowns        |

---

## Dependencies

| Library            | Purpose                  |
|--------------------|--------------------------|
| OkHttp 4.12        | HTTP client for API calls |
| Jackson Databind   | JSON parsing              |

---

## Requirements

- Java 17+
- Maven 3.8+
- Anthropic API key

## License

MIT
