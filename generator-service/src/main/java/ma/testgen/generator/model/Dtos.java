package ma.testgen.generator.model;

import jakarta.validation.constraints.NotBlank;

public final class Dtos {
    private Dtos() {}

    public record GenerateRequest(@NotBlank String sourceCode, String extraInstructions) {}

    public record GenerateResponse(String className, String testClassName, String testCode,
                                   boolean syntaxValid, String error, int attempts) {}

    public record KnowledgeRequest(@NotBlank String content, String title) {}
}
