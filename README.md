# TestGen – microservices (MVC)

Générateur de tests unitaires JUnit : on soumet une classe Java, on obtient une classe de test.
Chaque génération est enregistrée dans PostgreSQL (classe .java ↔ test .java).

| Module | Port | Rôle | Techno |
|---|---|---|---|
| `web-app` | 8080 | Interface (MVC : contrôleur Spring MVC + vues JSP) | Spring MVC, JSP/JSTL |
| `generator-service` | 8081 | Génère les tests (LLM local + validation) | Spring Boot, Spring AI, Ollama, JavaParser |
| `history-service` | 8082 | Historique (CRUD, téléchargement) | Spring Boot, JPA **EclipseLink**, PostgreSQL |

## Prérequis
JDK 21, Ollama, PostgreSQL (sans pgvector), IntelliJ IDEA.

## 1. Ollama
```
ollama pull qwen2.5-coder:7b
ollama pull nomic-embed-text
```

## 2. PostgreSQL
Créer la base (la table est créée automatiquement par EclipseLink) :
```sql
CREATE DATABASE testgen_history;
```
Adapter `history-service/src/main/resources/META-INF/persistence.xml`
(`jakarta.persistence.jdbc.url`, `.user`, `.password`).
Ou surcharger sans modifier le fichier : variables d'environnement `DB_URL`, `DB_USER`, `DB_PASSWORD`.

## 3. Lancer (3 applications)
Ouvrir le dossier racine (`pom.xml` parent) dans IntelliJ, puis lancer :
`GeneratorServiceApplication`, `HistoryServiceApplication`, `WebApplication`.
En terminal : `mvn -pl generator-service spring-boot:run` (idem `history-service`, `web-app`).

Interface : http://localhost:8080 — Swagger du générateur : http://localhost:8081/swagger

## API
- `POST 8081/api/tests/generate` — `{sourceCode, extraInstructions?}`
- `POST 8081/api/knowledge` — ajoute une convention au RAG
- `POST|GET 8082/api/history`, `GET|DELETE 8082/api/history/{id}`, `GET 8082/api/history/{id}/download`
