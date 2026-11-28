package ma.testgen.history.model;

import jakarta.validation.constraints.NotBlank;

public final class Dtos {
    private Dtos() {}

    public record CreateRequest(@NotBlank String className, String testClassName,
                                @NotBlank String sourceCode, @NotBlank String testCode,
                                boolean syntaxValid, int attempts) {}

    /** Vue complète (détail). */
    public record HistoryDto(Long id, String className, String testClassName, String sourceCode,
                             String testCode, boolean syntaxValid, int attempts, String createdAt) {}

    /** Vue légère (liste) : sans le code. */
    public record HistorySummary(Long id, String className, String testClassName,
                                 boolean syntaxValid, int attempts, String createdAt) {}
}
