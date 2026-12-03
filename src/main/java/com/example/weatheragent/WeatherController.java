package com.example.weatheragent;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class WeatherController {

    private final ChatClient chatClient;
    private final WeatherService weatherService;

    public WeatherController(ChatClient.Builder chatClientBuilder, WeatherService weatherService) {
        this.chatClient = chatClientBuilder
                .defaultSystem("You are a helpful weather assistant. Use the available weather tool to answer questions with live data.")
                .build();
        this.weatherService = weatherService;
    }

    @GetMapping("/ask")
    public String ask(@RequestParam String q) {
        return chatClient.prompt()
                .user(q)
                .tools(weatherService)
                .call()
                .content();
    }
}