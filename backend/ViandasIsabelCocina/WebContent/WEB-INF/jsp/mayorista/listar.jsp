<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.LinkedList" %>
<%@ page import="entities.Mayorista" %>

<!DOCTYPE html>
<html lang="es">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Mayoristas</title>
<jsp:include page="/WEB-INF/jsp/estilos.jsp" />
</head>
<body>
<jsp:include page="/WEB-INF/jsp/menu.jsp" />
<main class="page">
<h1>Mayoristas</h1>

 <% LinkedList<Mayorista> lista = (LinkedList<Mayorista>) request.getAttribute("listaMayoristas"); %>
 <% String error = (String) request.getAttribute("error"); %>
 <% if (error != null) { %>
    <div class="alert alert-danger" role="alert"><%= util.Html.esc(error) %></div>
 <% } %>

 <a href="mayorista?action=new" class="btn btn-primary">Nuevo Mayorista</a>
 <div class="table-scroll">
<table class="table table-striped">
<tr>
    <th>Id</th>
    <th>Nombre</th>
    <th>Apellido</th>
    <th>Email</th>
    <th>Rol</th>
    <th>Cuit</th>
    <th>Negocio</th>
    <th>Acciones</th>
</tr>
    <% for (Mayorista m : lista) { %>
   <tr>
   <td><%= util.Html.esc(m.getIdUsuario()) %></td>
   <td><%= util.Html.esc(m.getNombre()) %></td>
   <td><%= util.Html.esc(m.getApellido()) %></td>
   <td><%= util.Html.esc(m.getEmail()) %></td>
   <td><%= util.Html.esc(m.getRol()) %></td>
   <td><%= util.Html.esc(m.getCuit()) %></td>
   <td><%= util.Html.esc(m.getNombreNegocio()) %></td>
   <td>

  <a href="mayorista?action=edit&idUsuario=<%= util.Html.esc(m.getIdUsuario()) %>" class="btn btn-warning btn-sm">Editar</a>

     <form action="MayoristaProcesar" method="post" style="display:inline"
          onsubmit="return confirm('¿Estás seguro que querés eliminar al mayorista &quot;<%= util.Html.escJs(m.getNombre()) %> <%= util.Html.escJs(m.getApellido()) %>&quot;?');">
    <input type="hidden" name="accion" value="eliminar">
    <input type="hidden" name="idUsuario" value="<%= util.Html.esc(m.getIdUsuario()) %>">
    <button type="submit" class="btn btn-danger btn-sm">Eliminar</button>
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
