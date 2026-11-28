package ma.testgen.generator.controller;

import jakarta.validation.Valid;
import ma.testgen.generator.model.Dtos.*;
import ma.testgen.generator.service.KnowledgeService;
import ma.testgen.generator.service.TestGeneratorService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class GeneratorController {

    private final TestGeneratorService generator;
    private final KnowledgeService knowledge;

    public GeneratorController(TestGeneratorService generator, KnowledgeService knowledge) {
        this.generator = generator;
        this.knowledge = knowledge;
    }

    /** Reçoit une classe Java, renvoie une classe de tests JUnit 5. */
    @PostMapping("/tests/generate")
    public GenerateResponse generate(@Valid @RequestBody GenerateRequest req) {
        return generator.generate(req);
    }

    /** Ajoute une convention / un exemple de test dans la base vectorielle (RAG). */
    @PostMapping("/knowledge")
    @ResponseStatus(HttpStatus.CREATED)
    public void addKnowledge(@Valid @RequestBody KnowledgeRequest req) {
        knowledge.add(req);
    }
}
