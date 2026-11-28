package ma.testgen.web.model;

/** Bean classique (getters/setters) : lisible par l'EL des JSP. Sert pour la liste et le détail. */
public class HistoryEntry {
    private Long id;
    private String className;
    private String testClassName;
    private String sourceCode;
    private String testCode;
    private boolean syntaxValid;
    private int attempts;
    private String createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }
    public String getTestClassName() { return testClassName; }
    public void setTestClassName(String testClassName) { this.testClassName = testClassName; }
    public String getSourceCode() { return sourceCode; }
    public void setSourceCode(String sourceCode) { this.sourceCode = sourceCode; }
    public String getTestCode() { return testCode; }
    public void setTestCode(String testCode) { this.testCode = testCode; }
    public boolean isSyntaxValid() { return syntaxValid; }
    public void setSyntaxValid(boolean syntaxValid) { this.syntaxValid = syntaxValid; }
    public int getAttempts() { return attempts; }
    public void setAttempts(int attempts) { this.attempts = attempts; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
