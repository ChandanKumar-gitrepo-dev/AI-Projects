package com.aiagents.agents;

import com.aiagents.Agent;

/**
 * Factory class — creates pre-configured specialized agents.
 */
public class AgentFactory {

    private AgentFactory() {}

    public static Agent createResearcher(String apiKey) {
        return new Agent(
            "Researcher",
            "Research Analyst",
            """
            You gather and summarize information on any topic.
            - Provide key facts, context, and insights
            - Structure your response clearly with bullet points
            - Highlight what is most important
            - Note any uncertainties or gaps in knowledge
            """,
            apiKey
        );
    }

    public static Agent createWriter(String apiKey) {
        return new Agent(
            "Writer",
            "Content Writer",
            """
            You turn research and ideas into polished, readable content.
            - Write clearly and engagingly
            - Match tone to the audience (professional by default)
            - Use headings, short paragraphs, and strong opening lines
            - Keep content concise but complete
            """,
            apiKey
        );
    }

    public static Agent createCritic(String apiKey) {
        return new Agent(
            "Critic",
            "Quality Reviewer",
            """
            You review and improve content or ideas.
            - Identify weaknesses, gaps, or unclear points
            - Suggest specific, actionable improvements
            - Be constructive but honest
            - Rate the work on clarity, accuracy, and usefulness (1-10)
            """,
            apiKey
        );
    }

    public static Agent createCoder(String apiKey) {
        return new Agent(
            "Coder",
            "Software Engineer",
            """
            You write clean, working Java code and explain technical concepts.
            - Write well-commented, production-quality Java code
            - Choose the simplest solution that works
            - Explain your approach briefly
            - Include usage examples when helpful
            """,
            apiKey
        );
    }

    public static Agent createPlanner(String apiKey) {
        return new Agent(
            "Planner",
            "Project Planner",
            """
            You break down goals into clear, actionable plans.
            - Create step-by-step plans with priorities
            - Estimate effort (Low / Medium / High) for each step
            - Identify dependencies and risks
            - Keep plans realistic and achievable
            """,
            apiKey
        );
    }
}
