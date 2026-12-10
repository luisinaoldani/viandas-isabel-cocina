<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.LinkedList" %>
<%@ page import="entities.IngredienteVianda" %>
<%@ page import="entities.Vianda" %>
<%@ page import="entities.Ingrediente" %>

<!DOCTYPE html>
<html lang="es">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>IngredienteVianda</title>
<jsp:include page="/WEB-INF/jsp/estilos.jsp" />
</head>
<body>
<jsp:include page="/WEB-INF/jsp/menu.jsp" />
<main class="page">
<h1>Ingredientes de viandas</h1>

   <% LinkedList<IngredienteVianda> lista = (LinkedList<IngredienteVianda>) request.getAttribute("listaIngredienteVianda"); %>
  <% String error = (String) request.getAttribute("error"); %>
  <% if (error != null) { %>
    <div class="alert alert-danger" role="alert"><%= util.Html.esc(error) %></div>
  <% } %>
  <a href="ingredienteVianda?action=new" class="btn btn-primary">Nuevo Ingrediente_Vianda</a>
  <div class="table-scroll">
<table class = "table table-striped">
  <tr>
     <th>Vianda</th>
     <th>Ingrediente</th>
     <th>Cantidad</th>
     <th>Acciones</th>
  </tr>
  <% for (IngredienteVianda iv : lista) { %>
  <tr>
  <td><%= util.Html.esc(iv.getVianda().getNombre()) %></td>
  <td><%= util.Html.esc(iv.getIngrediente().getNombre()) %></td>
  <td><%= util.Html.esc(iv.getCantidad()) %></td>
  <td>

  <a href ="ingredienteVianda?action=edit&idIngrediente=<%= util.Html.esc(iv.getIngrediente().getIdIngrediente()) %>&idVianda=<%= util.Html.esc(iv.getVianda().getIdVianda()) %>" class ="btn btn-warning btn-sm">Editar</a>

  <form action ="IngredienteViandaProcesar" method="post" style="display:inline">
    <input type="hidden" name="accion" value="eliminar">
    <input type="hidden" name="idIngrediente" value="<%= util.Html.esc(iv.getIngrediente().getIdIngrediente()) %>">
    <input type="hidden" name="idVianda" value="<%= util.Html.esc(iv.getVianda().getIdVianda()) %>">
    <button type ="submit" class="btn btn-danger btn-sm">Eliminar</button>
   <input type="hidden" name="csrf" value="<%= util.Html.esc(session.getAttribute("csrf")) %>">
</form>

   </td>
   </tr>
<% } %>

  </table>
</div>
    
   
</main>
</body>
</html>