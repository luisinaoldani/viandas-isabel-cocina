<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="entities.Vianda" %>
<%@ page import="entities.IngredienteVianda" %>
<%@ page import="java.util.LinkedList" %>

<!DOCTYPE html>
<html lang="es">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Detalle de Vianda</title>
<jsp:include page="/WEB-INF/jsp/estilos.jsp" />
</head>
<body>
<jsp:include page="/WEB-INF/jsp/menu.jsp" />
<main class="page">

<div class="container mt-4">

<% Vianda vianda = (Vianda) request.getAttribute("vianda"); %>

<h2><%= util.Html.esc(vianda.getNombre()) %></h2>

<div class="table-scroll">
<table class="table">
    <tr>
        <th>Id Vianda</th>
        <td><%= util.Html.esc(vianda.getIdVianda()) %></td>
    </tr>
    <tr>
        <th>Descripcion</th>
        <td><%= util.Html.esc(vianda.getDescripcion()) %></td>
    </tr>
    <tr>
        <th>Precio Unitario</th>
        <td><%= util.Html.esc(vianda.getPrecioUnitario()) %></td>
    </tr>
    <tr>
        <th>Tipo</th>
        <td><%= util.Html.esc(vianda.getTipo()) %></td>
    </tr>
    <tr>
        <th>Activa</th>
        <td><%= util.Html.esc(vianda.isActiva() ? "Si" : "No") %></td>
    </tr>
</table>
</div>

<h4 class="mt-4">Ingredientes</h4>

<% LinkedList<IngredienteVianda> receta = vianda.getReceta(); %>

<% if (receta.isEmpty()) { %>
    <p>Esta vianda todavía no tiene ingredientes cargados.</p>
<% } else { %>
    <div class="table-scroll">
<table class="table table-striped">
        <tr>
            <th>Codigo</th>
            <th>Nombre</th>
            <th>Cantidad</th>
            <th>Unidad</th>
        </tr>
        <% for (IngredienteVianda iv : receta) { %>
            <tr>
                <td><%= util.Html.esc(iv.getIngrediente().getCodigo()) %></td>
                <td><%= util.Html.esc(iv.getIngrediente().getNombre()) %></td>
                <td><%= util.Html.esc(iv.getCantidad()) %></td>
                <td><%= util.Html.esc(iv.getIngrediente().getUnidadMedida()) %></td>
            </tr>
        <% } %>
    </table>
</div>
<% } %>

<a href="vianda" class="btn btn-secondary">Volver al listado</a>

</div>
</main>
</body>
</html>
