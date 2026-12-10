<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.LinkedList" %>
<%@ page import="entities.Ingrediente" %>

<!DOCTYPE html>
<html lang="es">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Ingredientes</title>
<jsp:include page="/WEB-INF/jsp/estilos.jsp" />
</head>
<body>
<jsp:include page="/WEB-INF/jsp/menu.jsp" />
<main class="page">
<h1>Ingredientes</h1>

  <% LinkedList<Ingrediente> lista = (LinkedList<Ingrediente>) request.getAttribute("listaIngredientes"); %>
  <% String error = (String) request.getAttribute("error"); %>
  <% if (error != null) { %>
    <div class="alert alert-danger" role="alert"><%= util.Html.esc(error) %></div>
  <% } %>
  <a href="ingrediente?action=new" class="btn btn-primary">Nuevo ingrediente</a>
  <div class="table-scroll">
<table class = "table table-striped">
  <tr>
 	 <th>ID</th>
     <th>Código</th>
     <th>Nombre</th>
     <th>Stock</th>
     <th>Unidad</th>
     <th>Acciones</th>
  </tr>
  <% for (Ingrediente ing : lista) { %>
  <tr>
  <td><%= util.Html.esc(ing.getIdIngrediente()) %></td>
  <td><%= util.Html.esc(ing.getCodigo()) %></td>
  <td><%= util.Html.esc(ing.getNombre()) %></td>
  <td><%= util.Html.esc(ing.getStock()) %></td>
  <td><%= util.Html.esc(ing.getUnidadMedida()) %></td>
  <td>
  
  <a href ="ingrediente?action=edit&idIngrediente=<%= util.Html.esc(ing.getIdIngrediente()) %>" class ="btn btn-warning btn-sm">Editar</a>
  
  <form action ="IngredienteProcesar" method="post" style="display:inline">
    <input type="hidden" name="accion" value="eliminar">
    <input type="hidden" name="idIngrediente" value="<%= util.Html.esc(ing.getIdIngrediente()) %>">
    <button type ="submit" class="btn btn-danger btn-sm">Eliminar</button>
   <input type="hidden" name="csrf" value="<%= util.Html.esc(session.getAttribute("csrf")) %>">
</form>
   
   </td>
   </tr>
<% } %>
     
  </table>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</main>
</body>
</html>