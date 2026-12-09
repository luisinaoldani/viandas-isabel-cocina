<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="entities.Ingrediente" %>
<%@ page import="java.util.LinkedList" %>

<!DOCTYPE html>
<html lang="es">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Procesos Ingredientes</title>
<jsp:include page="/WEB-INF/jsp/estilos.jsp" />
</head>
<body>
<jsp:include page="/WEB-INF/jsp/menu.jsp" />
<main class="page page-form">
<h1>Ingrediente</h1>

<% Ingrediente ing = (Ingrediente) request.getAttribute("ingrediente"); %>

    <form action ="IngredienteProcesar" method="post">
    <input type="hidden" name="idIngrediente" value="<%= util.Html.esc(ing != null ? ing.getIdIngrediente() : 0) %>">

    <label class="form-label">Nombre:</label>
    <input type="text" class="form-control" name="nombre" value="<%= util.Html.esc(ing != null ? ing.getNombre() : "") %>">

    <label class="form-label">Código:</label>
    <input type="text" class="form-control" name="codigo" value="<%= util.Html.esc(ing != null ? ing.getCodigo() : "") %>">

    <label class="form-label">Stock:</label>
    <input type="text" class="form-control" name="stock" value="<%= util.Html.esc(ing != null ? "" + ing.getStock() : "") %>">

    <label class="form-label">Unidad de medida:</label>
    <input type="text" class="form-control" name="unidadMedida" value="<%= util.Html.esc(ing != null ? ing.getUnidadMedida() : "") %>">

    <button type="submit" class="btn btn-primary">Guardar</button>
    <a href="ingrediente" class="btn btn-secondary">Cancelar</a>
    <input type="hidden" name="csrf" value="<%= util.Html.esc(session.getAttribute("csrf")) %>">
</form>
</main>
</body>
</html>