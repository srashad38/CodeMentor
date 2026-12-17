package com.codementor.service;

import com.codementor.dto.CodeAnalysisRequest;
import com.codementor.dto.CodeAnalysisResponse;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;

@Component
public class DemoExamples {
    private final boolean rehearsal;
    private final List<Example> examples;

    public DemoExamples(@Value("${codementor.rehearsal:false}") boolean rehearsal) throws IOException {
        this.rehearsal = rehearsal;
        try (var input = DemoExamples.class.getResourceAsStream("/demo-examples.json")) {
            this.examples = new ObjectMapper().readValue(input, new TypeReference<>() {});
        }
    }

    public boolean enabled() { return rehearsal; }

    public List<Sample> samples() {
        return examples.stream().map(e -> new Sample(e.language(), e.level(), e.code())).toList();
    }

    public CodeAnalysisResponse analyze(CodeAnalysisRequest request) {
        return examples.stream()
                .filter(e -> e.language().equals(request.getLanguage()) && e.code().equals(request.getCode()))
                .findFirst().map(Example::feedback)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Rehearsal mode only supports the built-in examples. Select a language and load an example, or restart without rehearsal mode for live analysis."));
    }

    public record Sample(String language, String level, String code) {}

    private record Example(String language, String level, String code, String correctedCode, String change) {
        CodeAnalysisResponse feedback() {
            if ("Simple".equals(level)) {
                return new CodeAnalysisResponse(
                        "The program skips the final score. It prints 170 instead of 270.",
                        List.of("The loop or slice excludes the last element.",
                                "A one-element input never contributes to the total."),
                        List.of("Trace which scores reach the addition statement.",
                                "Try a list containing only one score. Does the loop visit it?",
                                "Iterate over every element without dropping the final one."),
                        List.of("[80, 90, 100]: expect 270; before the fix, 170.",
                                "[42]: expect 42; before the fix, 0.",
                                "[]: expect 0. An empty list must still work."),
                        "The iteration range ends one element early. Use the entire collection: " + change,
                        correctedCode, "Loop Error",
                        "Write a sum loop and test empty, one-item and three-item collections.");
            }
            return new CodeAnalysisResponse(
                    "The report overwrites earlier amounts for repeated IDs. ID 101 shows 45 instead of 75.",
                    List.of("Each repeated ID replaces the running total.",
                            "Unique IDs hide the problem because each is written only once."),
                    List.of("Trace the map entry for ID 101 after both matching rows.",
                            "Check whether the update uses the previous total.",
                            "Use zero for a new ID, then add each amount to its existing total."),
                    List.of("[(101,30), (102,20), (101,45)]: expect 101=75 and 102=20.",
                            "[(102,20), (101,30)]: expect 101=30 and 102=20 in ID order.",
                            "[]: expect no totals."),
                    "Sorting gives a predictable display order, but aggregation happens first. Accumulate each row with: " + change,
                    correctedCode, "Data Structure Error",
                    "Build an order tally with repeated IDs, then check that the grand total still equals the sum of all input rows.");
        }
    }
}
