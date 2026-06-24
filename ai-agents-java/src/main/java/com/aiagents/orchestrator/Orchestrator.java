package com.aiagents.orchestrator;

import com.aiagents.Agent;

import java.io.IOException;
import java.time.Instant;
import java.util.*;

/**
 * Orchestrator — registers agents, routes tasks, and runs multi-step pipelines.
 */
public class Orchestrator {

    /** Represents a completed task log entry */
    public record LogEntry(String agent, String task, String result, Instant timestamp) {}

    /** Represents one step in a pipeline */
    public record PipelineStep(String agentName, String task) {}

    /** Result from a pipeline step */
    public record PipelineResult(String agentName, String result) {}

    private final Map<String, Agent> agents = new LinkedHashMap<>();
    private final List<LogEntry> log = new ArrayList<>();

    /** Register an agent with the orchestrator */
    public void register(Agent agent) {
        agents.put(agent.getName(), agent);
        System.out.println("✅ Registered agent: " + agent.getName() + " (" + agent.getRole() + ")");
    }

    /** Run a single task on a named agent */
    public String run(String agentName, String task) throws IOException {
        Agent agent = agents.get(agentName);
        if (agent == null) {
            throw new IllegalArgumentException("Agent not found: " + agentName);
        }

        System.out.println("\n🤖 " + agentName + " is working on: \"" + truncate(task, 70) + "\"");
        String result = agent.think(task);

        log.add(new LogEntry(agentName, task, result, Instant.now()));
        return result;
    }

    /**
     * Run a sequential pipeline where each step can reference the previous
     * agent's output using the placeholder {prev}.
     */
    public List<PipelineResult> runPipeline(List<PipelineStep> steps) throws IOException {
        List<PipelineResult> results = new ArrayList<>();
        String prevOutput = "";

        for (PipelineStep step : steps) {
            String task   = step.task().replace("{prev}", prevOutput);
            String result = run(step.agentName(), task);
            results.add(new PipelineResult(step.agentName(), result));
            prevOutput = result;
        }

        return results;
    }

    /** List all registered agents */
    public void listAgents() {
        agents.values().forEach(a -> System.out.println("  • " + a));
    }

    /** Get the full task execution log */
    public List<LogEntry> getLog() {
        return Collections.unmodifiableList(log);
    }

    private String truncate(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max) + "...";
    }
}
