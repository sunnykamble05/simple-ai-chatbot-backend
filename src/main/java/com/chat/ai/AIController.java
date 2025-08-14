
package com.chat.ai;

import org.springframework.web.bind.annotation.*;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.http.*;
import java.util.List;
import java.util.Map;
import java.net.URI;
import java.io.IOException;

@RestController
@RequestMapping("/api/ai")
@CrossOrigin(origins = "http://172.20.10.2:3001") // React default
public class AIController {

	  private static final String OPENAI_API_KEY = System.getenv("OPENAI_API_KEY");

    @PostMapping("/chat")
    public AIResponse chatWithAI(@RequestBody AIRequest request) throws IOException, InterruptedException {

    	   ObjectMapper objectMapper = new ObjectMapper();

           Map<String, Object> message = Map.of(
                   "role", "user",
                   "content", request.getPrompt()
           );

           Map<String, Object> body = Map.of(
        		   "model", "gpt-3.5-turbo",
                   "messages", List.of(message)
           );

           String jsonBody = objectMapper.writeValueAsString(body);

           HttpRequest httpRequest = HttpRequest.newBuilder()
                   .uri(URI.create("https://api.openai.com/v1/chat/completions"))
                   .header("Content-Type", "application/json")
                   .header("Authorization", "Bearer " + OPENAI_API_KEY)
                   .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                   .build();

           HttpResponse<String> httpResponse = HttpClient.newHttpClient()
                   .send(httpRequest, HttpResponse.BodyHandlers.ofString());

           // Return parsed response instead of raw JSON
           return new AIResponse(httpResponse.body());
    }
}
