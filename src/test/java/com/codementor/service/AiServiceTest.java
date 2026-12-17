package com.codementor.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class AiServiceTest {
    private final AiService service = new AiService();
    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void preservesCodeAndStripsOnlyAnOuterFence() throws Exception {
        for (var language : List.of("java", "python", "javascript", "typescript", "c++", "c#", "go", "rust")) {
            var code = "    // MISTAKE_CATEGORY: literal\n    value = \"```\";";
            assertEquals(code, service.parseAiResponse(response(code)).getCorrectedCode());
            assertEquals(code, service.parseAiResponse(response("```" + language + "\r\n" + code + "\r\n```")).getCorrectedCode());
        }
    }

    @Test
    void rejectsIncompleteInsteadOfDisplayingAnEmptySolution() {
        assertThrows(IllegalStateException.class, () -> service.parseAiResponse("{}"));
        assertThrows(IllegalStateException.class, () -> service.parseAiResponse(response("  ")));
        assertThrows(IllegalStateException.class, () -> service.parseAiResponse(response("```python\n```")));
        assertThrows(IllegalStateException.class, () -> service.parseAiResponse("invalid JSON"));
    }

    private String response(String code) throws Exception {
        return mapper.writeValueAsString(Map.of(
                "summary", "Summary", "issues", List.of("Issue"), "hints", List.of("Hint"),
                "testCases", List.of("Test"), "explanation", "Explanation", "correctedCode", code,
                "mistakeCategory", "Logic Error", "learningRecommendation", "Trace a small input."
        ));
    }
}
