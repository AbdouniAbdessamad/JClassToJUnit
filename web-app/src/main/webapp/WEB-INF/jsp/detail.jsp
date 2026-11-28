<%@ include file="fragments/header.jspf" %>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<h1><c:out value="${entry.className}"/>.java &rarr; <c:out value="${entry.testClassName}"/>.java</h1>
<p>
  Généré le <c:out value="${entry.createdAt}"/> &middot; essais : <c:out value="${entry.attempts}"/> &middot;
  syntaxe :
  <c:choose><c:when test="${entry.syntaxValid}"><span class="ok">valide</span></c:when><c:otherwise><span class="ko">erreur (à vérifier)</span></c:otherwise></c:choose>
</p>
<div class="actions">
  <button class="btn" type="button" id="copyBtn" onclick="copyTest()">Copier le texte</button>
  <a class="btn secondary" href="<c:url value='/history/${entry.id}/download'/>">Télécharger le fichier .java</a>
  <a class="btn secondary" href="<c:url value='/history'/>">Retour à l'historique</a>
</div>
<div class="grid">
  <div class="card">
    <h2><c:out value="${entry.className}"/>.java <small>(source)</small></h2>
    <pre><c:out value="${entry.sourceCode}"/></pre>
  </div>
  <div class="card">
    <h2><c:out value="${entry.testClassName}"/>.java <small>(test JUnit)</small></h2>
    <pre id="testCode"><c:out value="${entry.testCode}"/></pre>
  </div>
</div>
<script>
  function copyTest() {
    var text = document.getElementById('testCode').textContent;
    var btn = document.getElementById('copyBtn');
    navigator.clipboard.writeText(text).then(function () {
      btn.textContent = 'Copié !';
      setTimeout(function () { btn.textContent = 'Copier le texte'; }, 1500);
    });
  }
</script>
<%@ include file="fragments/footer.jspf" %>
