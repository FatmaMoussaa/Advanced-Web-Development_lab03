package com.novastack.promptpulse.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@Service
public class AiAssistantService {

    private final ChatClient chatClient;

    public AiAssistantService(ChatClient.Builder chatClientBuilder,
                              SessionService sessionService,
                              ToolCallbackProvider toolCallbackProvider) {
        this.chatClient = chatClientBuilder
                .defaultSystem("You are the PromptPulse assistant. "
                        + "Answer the user directly and briefly. "
                        + "You can answer questions about what the user said earlier in this conversation. "
                        + "Never invent database usage figures: use the getMonthlyUsage tool "
                        + "only when asked about an engineer's token usage or quota.")
                .defaultAdvisors(SessionAdvisors.builder(sessionService).build())
                .defaultTools(toolCallbackProvider)
                .build();
    }

    public String ask(String question, String conversationId) {
        return chatClient.prompt()
                .user(question)
                .advisors(SessionAdvisors.session(conversationId))
                .call()
                .content();
    }

    public Flux<String> stream(String question, String conversationId) {
        return chatClient.prompt()
                .user(question)
                .advisors(SessionAdvisors.session(conversationId))
                .stream()
                .content();
    }
}