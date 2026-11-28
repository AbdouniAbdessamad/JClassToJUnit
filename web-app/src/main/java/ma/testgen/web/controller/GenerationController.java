package ma.testgen.web.controller;

import ma.testgen.web.model.GenerateResponse;
import ma.testgen.web.model.HistoryCreate;
import ma.testgen.web.model.HistoryEntry;
import ma.testgen.web.service.TestGenApi;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClientException;

import java.nio.charset.StandardCharsets;

@Controller
public class GenerationController {

    private final TestGenApi api;

    public GenerationController(TestGenApi api) {
        this.api = api;
    }

    @GetMapping("/")
    public String home() {
        return "index";
    }

    /** Génère le test, l'enregistre dans l'historique, puis affiche le détail. */
    @PostMapping("/generate")
    public String generate(@RequestParam String sourceCode,
                           @RequestParam(required = false) String extraInstructions,
                           Model model) {
        GenerateResponse r = api.generate(sourceCode, extraInstructions);
        if (r == null || r.testCode() == null || r.testCode().isBlank()) {
            model.addAttribute("error", r != null && r.error() != null ? r.error() : "Aucun test généré.");
            model.addAttribute("sourceCode", sourceCode);
            model.addAttribute("extraInstructions", extraInstructions);
            return "index";
        }
        HistoryEntry saved = api.save(new HistoryCreate(r.className(), r.testClassName(), sourceCode,
                r.testCode(), r.syntaxValid(), r.attempts()));
        return "redirect:/history/" + saved.getId();
    }

    @GetMapping("/history")
    public String list(Model model) {
        model.addAttribute("entries", api.list());
        return "history";
    }

    @GetMapping("/history/{id}")
    public String detail(@PathVariable long id, Model model) {
        model.addAttribute("entry", api.get(id));
        return "detail";
    }

    /** Télécharge la classe de test en fichier .java. */
    @GetMapping("/history/{id}/download")
    public ResponseEntity<byte[]> download(@PathVariable long id) {
        HistoryEntry e = api.get(id);
        String base = (e.getTestClassName() == null || e.getTestClassName().isBlank())
                ? e.getClassName() + "Test" : e.getTestClassName();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(base + ".java", StandardCharsets.UTF_8).build().toString())
                .contentType(MediaType.TEXT_PLAIN)
                .body(e.getTestCode().getBytes(StandardCharsets.UTF_8));
    }

    @PostMapping("/history/{id}/delete")
    public String delete(@PathVariable long id) {
        api.delete(id);
        return "redirect:/history";
    }

    @ExceptionHandler(RestClientException.class)
    public String onServiceError(RestClientException ex, Model model) {
        model.addAttribute("error", "Un microservice est indisponible ou a répondu par une erreur : " + ex.getMessage());
        return "error";
    }
}
