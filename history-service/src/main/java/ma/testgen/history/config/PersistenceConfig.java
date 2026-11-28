package ma.testgen.history.config;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

import java.util.HashMap;
import java.util.Map;

/** Crée l'EntityManagerFactory à partir de META-INF/persistence.xml (unité « testgenPU »). */
@Configuration
public class PersistenceConfig {

    @Bean(destroyMethod = "close")
    public EntityManagerFactory entityManagerFactory(Environment env) {
        Map<String, Object> overrides = new HashMap<>();
        copy(env, overrides, "db.url", "jakarta.persistence.jdbc.url");
        copy(env, overrides, "db.user", "jakarta.persistence.jdbc.user");
        copy(env, overrides, "db.password", "jakarta.persistence.jdbc.password");
        return Persistence.createEntityManagerFactory("testgenPU", overrides);
    }

    private static void copy(Environment env, Map<String, Object> target, String from, String to) {
        String value = env.getProperty(from);
        if (value != null && !value.isBlank()) target.put(to, value);
    }
}
