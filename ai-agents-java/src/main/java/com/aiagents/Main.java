package com.aiagents;

import com.aiagents.agents.AgentFactory;
import com.aiagents.orchestrator.Orchestrator;
import com.aiagents.orchestrator.Orchestrator.PipelineStep;
import com.aiagents.orchestrator.Orchestrator.PipelineResult;

import java.util.List;

/**
 * Main entry point — demonstrates the multi-agent system with 3 examples.
 *
 * Run: java -jar target/ai-agents.jar
 * Requires: ANTHROPIC_API_KEY environment variable
 */
public class Main {

    public static void main(String[] args) throws Exception {
        String apiKey = System.getenv("ANTHROPIC_API_KEY");
        if (apiKey == null || apiKey.isBlank()) {
            System.err.println("❌ Set the ANTHROPIC_API_KEY environment variable first.");
            System.exit(1);
        }

        // ── Setup Orchestrator ──────────────────────────────────────────
        Orchestrator orchestrator = new Orchestrator();

        orchestrator.register(AgentFactory.createResearcher(apiKey));
        orchestrator.register(AgentFactory.createWriter(apiKey));
        orchestrator.register(AgentFactory.createCritic(apiKey));
        orchestrator.register(AgentFactory.createCoder(apiKey));
        orchestrator.register(AgentFactory.createPlanner(apiKey));

        System.out.println("\n🚀 AI Agents System Started");
        System.out.println("=".repeat(55));
        System.out.println("Registered Agents:");
        orchestrator.listAgents();

        // ── Example 1: Single Agent ─────────────────────────────────────
        System.out.println("\n\n📌 Example 1: Single Agent Task");
        System.out.println("─".repeat(55));

        String plan = orchestrator.run(
            "Planner",
            "Create a step-by-step plan to build a REST API in Java using Spring Boot"
        );
        System.out.println("\n📋 Plan:\n" + plan);

        // ── Example 2: Multi-Agent Pipeline ────────────────────────────
        System.out.println("\n\n📌 Example 2: Multi-Agent Pipeline");
        System.out.println("─".repeat(55));
        System.out.println("Topic: Benefits of microservices architecture\n");

        List<PipelineResult> results = orchestrator.runPipeline(List.of(
            new PipelineStep("Researcher",
                "Research the top benefits of microservices architecture. Give 5 key points."),
            new PipelineStep("Writer",
                "Write a short blog intro paragraph based on these insights:\n\n{prev}"),
            new PipelineStep("Critic",
                "Review this blog intro and suggest improvements:\n\n{prev}")
        ));

        for (PipelineResult r : results) {
            System.out.println("\n🤖 " + r.agentName() + ":\n" + r.result());
            System.out.println("─".repeat(40));
        }

        // ── Example 3: Code Generation ──────────────────────────────────
        System.out.println("\n\n📌 Example 3: Code Generation Agent");
        System.out.println("─".repeat(55));

        String code = orchestrator.run(
            "Coder",
            "Write a Java method that takes a List<Integer> and returns the top 3 largest values."
        );
        System.out.println("\n💻 Code:\n" + code);

        // ── Summary ─────────────────────────────────────────────────────
        System.out.println("\n\n📊 Session Summary");
        System.out.println("=".repeat(55));
        System.out.println("Total tasks completed: " + orchestrator.getLog().size());
        orchestrator.getLog().forEach(entry ->
            System.out.printf("  • [%s] \"%s\"%n",
                entry.agent(),
                entry.task().length() > 60
                    ? entry.task().substring(0, 60) + "..."
                    : entry.task())
        );
    }
}
