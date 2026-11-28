<%@ include file="fragments/header.jspf" %>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<h1>Générateur de tests unitaires JUnit</h1>
<c:if test="${not empty error}"><div class="err"><c:out value="${error}"/></div></c:if>
<form method="post" action="<c:url value='/generate'/>" onsubmit="var b=document.getElementById('go');b.disabled=true;b.textContent='Génération en cours… (peut durer 1 à 2 minutes)';">
  <div class="card">
    <label for="sourceCode"><strong>Classe Java à tester</strong></label>
    <textarea id="sourceCode" name="sourceCode" rows="22" required placeholder="Collez ici le code de votre classe Java"><c:out value="${sourceCode}"/></textarea>
    <p><label for="extra">Instructions supplémentaires (facultatif)</label>
    <input id="extra" type="text" name="extraInstructions" value="<c:out value='${extraInstructions}'/>"></p>
    <button id="go" class="btn" type="submit">Générer les tests</button>
  </div>
</form>
<%@ include file="fragments/footer.jspf" %>
