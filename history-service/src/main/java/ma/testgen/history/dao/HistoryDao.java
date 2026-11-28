package ma.testgen.history.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import ma.testgen.history.model.GenerationHistory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class HistoryDao {

    private final EntityManagerFactory emf;

    public HistoryDao(EntityManagerFactory emf) {
        this.emf = emf;
    }

    public GenerationHistory save(GenerationHistory h) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(h);
            em.getTransaction().commit();
            return h;
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public List<GenerationHistory> findAll() {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery("SELECT h FROM GenerationHistory h ORDER BY h.createdAt DESC",
                    GenerationHistory.class).getResultList();
        } finally {
            em.close();
        }
    }

    public Optional<GenerationHistory> findById(Long id) {
        EntityManager em = emf.createEntityManager();
        try {
            return Optional.ofNullable(em.find(GenerationHistory.class, id));
        } finally {
            em.close();
        }
    }

    public boolean deleteById(Long id) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            GenerationHistory h = em.find(GenerationHistory.class, id);
            if (h != null) em.remove(h);
            em.getTransaction().commit();
            return h != null;
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }
}
