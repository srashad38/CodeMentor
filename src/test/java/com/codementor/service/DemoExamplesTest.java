package com.codementor.service;

import com.codementor.dto.CodeAnalysisRequest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DemoExamplesTest {
    @Test
    void everyLanguageHasTwoCompleteRehearsalResults() throws Exception {
        var demo = new DemoExamples(true);
        assertEquals(16, demo.samples().size());
        assertEquals(8, demo.samples().stream().map(DemoExamples.Sample::language).distinct().count());
        for (var sample : demo.samples()) {
            var result = demo.analyze(new CodeAnalysisRequest(sample.language(), sample.code()));
            assertFalse(result.getSummary().isBlank());
            assertFalse(result.getIssues().isEmpty());
            assertEquals(3, result.getHints().size());
            assertEquals(3, result.getTestCases().size());
            assertFalse(result.getExplanation().isBlank());
            assertFalse(result.getCorrectedCode().isBlank());
            assertNotEquals(sample.code(), result.getCorrectedCode());
            assertFalse(result.getMistakeCategory().isBlank());
            assertFalse(result.getLearningRecommendation().isBlank());
        }
        assertThrows(IllegalArgumentException.class,
                () -> demo.analyze(new CodeAnalysisRequest("Java", "custom")));
    }
}
