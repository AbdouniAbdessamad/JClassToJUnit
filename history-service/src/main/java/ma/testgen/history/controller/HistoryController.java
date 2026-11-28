package ma.testgen.history.controller;

import jakarta.validation.Valid;
import ma.testgen.history.dao.HistoryDao;
import ma.testgen.history.model.Dtos.CreateRequest;
import ma.testgen.history.model.Dtos.HistoryDto;
import ma.testgen.history.model.Dtos.HistorySummary;
import ma.testgen.history.model.GenerationHistory;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/api/history")
public class HistoryController {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final HistoryDao dao;

    public HistoryController(HistoryDao dao) {
        this.dao = dao;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public HistoryDto create(@Valid @RequestBody CreateRequest req) {
        GenerationHistory h = new GenerationHistory();
        h.setClassName(req.className());
        h.setTestClassName(req.testClassName());
        h.setSourceCode(req.sourceCode());
        h.setTestCode(req.testCode());
        h.setSyntaxValid(req.syntaxValid());
        h.setAttempts(req.attempts());
        return toDto(dao.save(h));
    }

    @GetMapping
    public List<HistorySummary> list() {
        return dao.findAll().stream()
                .map(h -> new HistorySummary(h.getId(), h.getClassName(), h.getTestClassName(),
                        h.isSyntaxValid(), h.getAttempts(), h.getCreatedAt().format(FMT)))
                .toList();
    }

    @GetMapping("/{id}")
    public HistoryDto get(@PathVariable Long id) {
        return toDto(find(id));
    }

    /** Télécharge la classe de test en fichier .java. */
    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> download(@PathVariable Long id) {
        GenerationHistory h = find(id);
        String base = (h.getTestClassName() == null || h.getTestClassName().isBlank())
                ? h.getClassName() + "Test" : h.getTestClassName();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(base + ".java", StandardCharsets.UTF_8).build().toString())
                .contentType(MediaType.TEXT_PLAIN)
                .body(h.getTestCode().getBytes(StandardCharsets.UTF_8));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        if (!dao.deleteById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Historique introuvable : " + id);
        }
    }

    private GenerationHistory find(Long id) {
        return dao.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Historique introuvable : " + id));
    }

    private static HistoryDto toDto(GenerationHistory h) {
        return new HistoryDto(h.getId(), h.getClassName(), h.getTestClassName(), h.getSourceCode(),
                h.getTestCode(), h.isSyntaxValid(), h.getAttempts(), h.getCreatedAt().format(FMT));
    }
}
