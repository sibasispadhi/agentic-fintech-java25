package com.example.agenticfintech;

import org.springframework.stereotype.Service;
import java.util.concurrent.StructuredTaskScope;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class DecisionService {
    private static final Logger logger = LoggerFactory.getLogger(DecisionService.class);
    public DecisionResponse decide(RequestDto req) throws Exception {
        try (var scope = new StructuredTaskScope.ShutdownOnFailure()) {
            var aiTask = scope.fork(() -> callCrew(req));
            var vectorTask = scope.fork(() -> lookupVectorContext(req));

            scope.join();
            scope.throwIfFailed();

            var ai = aiTask.get();
            var ctx = vectorTask.get();

            logger.info("CrewAI decision: {}, justification: {}", ai.decision(), ai.justification());
            logger.info("Vector context: {}", ctx);
            return new DecisionResponse(ai.decision(), ai.justification() + " Context: " + ctx);
        }
    }
    private CrewReply callCrew(RequestDto req) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            String json = mapper.writeValueAsString(req);
            logger.info("Calling CrewAI agent with payload: {}", json);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:8001/crew/decision"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8))
                    .build();
            HttpClient client = HttpClient.newHttpClient();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            logger.info("CrewAI response status: {}, body: {}", response.statusCode(), response.body());
            if (response.statusCode() == 200) {
                JsonNode node = mapper.readTree(response.body());
                String decision = node.get("decision").asText();
                String justification = node.get("justification").asText();
                return new CrewReply(decision, justification);
            } else {
                logger.error("CrewAI call failed: HTTP {}", response.statusCode());
                return new CrewReply("error", "CrewAI call failed: HTTP " + response.statusCode());
            }
        } catch (Exception e) {
            logger.error("CrewAI call exception", e);
            return new CrewReply("error", "CrewAI call exception: " + e.getMessage());
        }
    }
    private String lookupVectorContext(RequestDto req) {
        logger.info("Vector search requested for: {}", req);
        return "[vector search disabled in dev]";
    }
}
