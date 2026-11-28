package ma.testgen.generator.service;

import com.github.javaparser.ParseProblemException;
import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import ma.testgen.generator.model.Dtos.GenerateRequest;
import ma.testgen.generator.model.Dtos.GenerateResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class TestGeneratorService {

    private static final int MAX_ATTEMPTS = 3;
    private static final Pattern FENCE = Pattern.compile("```(?:java)?\\s*(.*?)```", Pattern.DOTALL);

    private static final String SYSTEM = """
            Tu es un expert Java en tests unitaires.
            Règles :
            - Génère UNE seule classe de test JUnit 5 (org.junit.jupiter.api) avec Mockito si des dépendances sont à simuler.
            - Couvre : cas nominaux, cas limites, valeurs nulles, exceptions (assertThrows).
            - Nomme les méthodes de façon explicite, structure Given / When / Then.
            - Même package que la classe testée, nom = NomDeLaClasse + "Test".
            - Réponds uniquement avec le code Java, sans explication.
            """;

    private final ChatClient chat;
    private final VectorStore store;

    public TestGeneratorService(ChatClient.Builder builder, VectorStore store) {
        this.chat = builder.defaultSystem(SYSTEM).build();
        this.store = store;
    }

    public GenerateResponse generate(GenerateRequest req) {
        CompilationUnit cu;
        try {
            cu = StaticJavaParser.parse(req.sourceCode());
        } catch (ParseProblemException e) {
            return new GenerateResponse(null, null, "", false, "Code source invalide : " + e.getMessage(), 0);
        }
        String className = cu.findFirst(ClassOrInterfaceDeclaration.class)
                .map(ClassOrInterfaceDeclaration::getNameAsString).orElse("Unknown");

        // RAG : conventions et exemples de tests similaires
        List<Document> docs = store.similaritySearch(
                SearchRequest.builder().query(req.sourceCode()).topK(3).build());
        String context = docs.stream().map(Document::getText).collect(Collectors.joining("\n---\n"));

        String feedback = "";
        String code = "";
        String error = null;
        int attempt = 0;

        while (attempt < MAX_ATTEMPTS) {
            attempt++;
            String prompt = """
                    Classe à tester :
                    ```java
                    %s
                    ```
                    Conventions et exemples du projet (si pertinents) :
                    %s
                    Instructions supplémentaires : %s
                    %s
                    """.formatted(req.sourceCode(),
                    context.isBlank() ? "(aucun)" : context,
                    req.extraInstructions() == null ? "(aucune)" : req.extraInstructions(),
                    feedback);

            code = extractCode(chat.prompt().user(prompt).call().content());
            error = checkSyntax(code);
            if (error == null) break;
            feedback = "Ta réponse précédente contenait une erreur de syntaxe : " + error
                    + "\nCorrige et renvoie la classe complète.";
        }
        return new GenerateResponse(className, className + "Test", code, error == null, error, attempt);
    }

    private String extractCode(String raw) {
        Matcher m = FENCE.matcher(raw);
        return (m.find() ? m.group(1) : raw).trim();
    }

    private String checkSyntax(String code) {
        try {
            StaticJavaParser.parse(code);
            return null;
        } catch (ParseProblemException e) {
            return e.getProblems().stream().findFirst().map(Object::toString).orElse("erreur de syntaxe");
        }
    }
}
