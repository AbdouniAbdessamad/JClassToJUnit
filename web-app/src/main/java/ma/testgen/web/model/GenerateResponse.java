package ma.testgen.web.model;

public record GenerateResponse(String className, String testClassName, String testCode,
                               boolean syntaxValid, String error, int attempts) {}
