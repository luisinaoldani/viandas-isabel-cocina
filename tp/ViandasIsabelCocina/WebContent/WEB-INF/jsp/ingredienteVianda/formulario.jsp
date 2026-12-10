<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="entities.IngredienteVianda" %>
<%@ page import="entities.Vianda" %>
<%@ page import="entities.Ingrediente" %>
<%@ page import="java.util.LinkedList" %>

<!DOCTYPE html>
<html lang="es">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Procesos Ingrediente_Vianda</title>
<jsp:include page="/WEB-INF/jsp/estilos.jsp" />
</head>
<body>
<jsp:include page="/WEB-INF/jsp/menu.jsp" />
<main class="page page-form">
<h1>Ingrediente de vianda</h1>

<% IngredienteVianda iv = (IngredienteVianda) request.getAttribute("ingredienteVianda"); %>
<% LinkedList<Vianda> listaViandas = (LinkedList<Vianda>) request.getAttribute("listaViandas"); %>
<% LinkedList<Ingrediente> listaIngredientes = (LinkedList<Ingrediente>) request.getAttribute("listaIngredientes"); %>

    <form action ="IngredienteViandaProcesar" method="post">

    <label class="form-label">Vianda:</label>
    <select class="form-control" name="idVianda">
    <% for (Vianda v : listaViandas) { %>
        <option value="<%= util.Html.esc(v.getIdVianda()) %>" <%= iv != null && iv.getVianda().getIdVianda() == v.getIdVianda() ? "selected" : "" %>><%= util.Html.esc(v.getNombre()) %></option>
    <% } %>
    </select>

    <label class="form-label">Ingrediente:</label>
    <select class="form-control" name="idIngrediente">
    <% for (Ingrediente ing : listaIngredientes) { %>
        <option value="<%= util.Html.esc(ing.getIdIngrediente()) %>" <%= iv != null && iv.getIngrediente().getIdIngrediente() == ing.getIdIngrediente() ? "selected" : "" %>><%= util.Html.esc(ing.getNombre()) %></option>
    <% } %>
    </select>

    <label class="form-label">Cantidad:</label>
    <input type="text" class="form-control" name="cantidad" value="<%= util.Html.esc(iv != null ? "" + iv.getCantidad() : "") %>">

    <button type="submit" class="btn btn-primary">Guardar</button>
    <a href="ingredienteVianda" class="btn btn-secondary">Cancelar</a>
    <input type="hidden" name="csrf" value="<%= util.Html.esc(session.getAttribute("csrf")) %>">
</form>
</main>
</body>
</html>