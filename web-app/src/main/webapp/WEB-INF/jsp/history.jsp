<%@ include file="fragments/header.jspf" %>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<h1>Historique des générations</h1>
<c:choose>
  <c:when test="${empty entries}">
    <div class="card">Aucune génération enregistrée. <a href="<c:url value='/'/>">Générer un premier test</a>.</div>
  </c:when>
  <c:otherwise>
    <table>
      <thead><tr><th>#</th><th>Classe</th><th>Classe de test</th><th>Syntaxe</th><th>Essais</th><th>Date</th><th>Actions</th></tr></thead>
      <tbody>
      <c:forEach var="e" items="${entries}">
        <tr>
          <td><c:out value="${e.id}"/></td>
          <td><c:out value="${e.className}"/>.java</td>
          <td><c:out value="${e.testClassName}"/>.java</td>
          <td><c:choose><c:when test="${e.syntaxValid}"><span class="ok">valide</span></c:when><c:otherwise><span class="ko">erreur</span></c:otherwise></c:choose></td>
          <td><c:out value="${e.attempts}"/></td>
          <td><c:out value="${e.createdAt}"/></td>
          <td>
            <a class="btn secondary" href="<c:url value='/history/${e.id}'/>">Voir</a>
            <a class="btn secondary" href="<c:url value='/history/${e.id}/download'/>">Télécharger</a>
            <form class="inline" method="post" action="<c:url value='/history/${e.id}/delete'/>" onsubmit="return confirm('Supprimer cette entrée ?');">
              <button class="btn danger" type="submit">Supprimer</button>
            </form>
          </td>
        </tr>
      </c:forEach>
      </tbody>
    </table>
  </c:otherwise>
</c:choose>
<%@ include file="fragments/footer.jspf" %>
