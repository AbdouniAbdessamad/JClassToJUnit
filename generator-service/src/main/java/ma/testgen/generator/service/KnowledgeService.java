package ma.testgen.generator.service;

import ma.testgen.generator.model.Dtos.KnowledgeRequest;
import ma.testgen.generator.config.VectorStoreConfig;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class KnowledgeService {

    private final SimpleVectorStore store;

    public KnowledgeService(SimpleVectorStore store) {
        this.store = store;
    }

    public synchronized void add(KnowledgeRequest req) {
        store.add(List.of(new Document(req.content(),
                Map.of("title", req.title() == null ? "sans titre" : req.title()))));
        VectorStoreConfig.STORE_FILE.getParentFile().mkdirs();
        store.save(VectorStoreConfig.STORE_FILE);
    }
}
