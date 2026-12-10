<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.LinkedList" %>
<%@ page import="entities.Administrador" %>

<!DOCTYPE html>
<html lang="es">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Administradores</title>
<jsp:include page="/WEB-INF/jsp/estilos.jsp" />
</head>
<body>
<jsp:include page="/WEB-INF/jsp/menu.jsp" />
<main class="page">
<h1>Administradores</h1>

 <% LinkedList<Administrador> lista = (LinkedList<Administrador>) request.getAttribute("listaAdministradores"); %>
 <% String error = (String) request.getAttribute("error"); %>
 <% if (error != null) { %>
    <div class="alert alert-danger" role="alert"><%= util.Html.esc(error) %></div>
 <% } %>

 <a href="administrador?action=new" class="btn btn-primary">Nuevo Administrador</a>
 <div class="table-scroll">
<table class="table table-striped">
<tr>
    <th>ID</th>
    <th>Nombre</th>
    <th>Apellido</th>
    <th>Email</th>
    <th>Rol</th>
    <th>Acciones</th>
</tr>
    <% for (Administrador a : lista) { %>
   <tr>
   <td><%= util.Html.esc(a.getIdUsuario()) %></td>
   <td><%= util.Html.esc(a.getNombre()) %></td>
   <td><%= util.Html.esc(a.getApellido()) %></td>
   <td><%= util.Html.esc(a.getEmail()) %></td>
   <td><%= util.Html.esc(a.getRol()) %></td>
   <td>

  <a href="administrador?action=edit&idAdministrador=<%= util.Html.esc(a.getIdUsuario()) %>" class="btn btn-warning btn-sm">Editar</a>

     <form action="AdministradorProcesar" method="post" style="display:inline"
          onsubmit="return confirm('¿Estás seguro que querés eliminar al administrador &quot;<%= util.Html.escJs(a.getNombre()) %> <%= util.Html.escJs(a.getApellido()) %>&quot;?');">
    <input type="hidden" name="accion" value="eliminar">
    <input type="hidden" name="idAdministrador" value="<%= util.Html.esc(a.getIdUsuario()) %>">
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
