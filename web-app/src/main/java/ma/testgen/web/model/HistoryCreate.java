package ma.testgen.web.model;

public record HistoryCreate(String className, String testClassName, String sourceCode,
                            String testCode, boolean syntaxValid, int attempts) {}
