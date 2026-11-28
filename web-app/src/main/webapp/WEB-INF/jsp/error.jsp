<%@ include file="fragments/header.jspf" %>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<h1>Erreur</h1>
<div class="err"><c:out value="${error}"/></div>
<p>Vérifiez que <code>generator-service</code> (8081), <code>history-service</code> (8082), Ollama et PostgreSQL sont démarrés.</p>
<a class="btn secondary" href="<c:url value='/'/>">Retour</a>
<%@ include file="fragments/footer.jspf" %>
