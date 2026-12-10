<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.LinkedList" %>
<%@ page import="entities.Empresa" %>

<!DOCTYPE html>
<html lang="es">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Empresas</title>
<jsp:include page="/WEB-INF/jsp/estilos.jsp" />
</head>
<body>
<jsp:include page="/WEB-INF/jsp/menu.jsp" />
<main class="page">
<h1>Empresas</h1>

 <% LinkedList<Empresa> lista = (LinkedList<Empresa>) request.getAttribute("listaEmpresas"); %>
 <% String error = (String) request.getAttribute("error"); %>
 <% if (error != null) { %>
    <div class="alert alert-danger" role="alert"><%= util.Html.esc(error) %></div>
 <% } %>

 <a href="empresa?action=new" class="btn btn-primary">Nueva Empresa</a>
 <div class="table-scroll">
<table class="table table-striped">
<tr>
    <th>Id</th>
    <th>Nombre</th>
    <th>Apellido</th>
    <th>Email</th>
    <th>Negocio</th>
    <th>Día de pedido</th>
    <th>Cant. Empleados</th>
    <th>Acciones</th>
</tr>
    <% for (Empresa e : lista) { %>
   <tr>
   <td><%= util.Html.esc(e.getIdUsuario()) %></td>
   <td><%= util.Html.esc(e.getNombre()) %></td>
   <td><%= util.Html.esc(e.getApellido()) %></td>
   <td><%= util.Html.esc(e.getEmail()) %></td>
   <td><%= util.Html.esc(e.getNombreNegocio()) %></td>
   <td><%= util.Html.esc(e.getDiaPedidoSemanal()) %></td>
   <td><%= util.Html.esc(e.getCantEmpleados()) %></td>
   <td>

  <a href="empresa?action=edit&idUsuario=<%= util.Html.esc(e.getIdUsuario()) %>" class="btn btn-warning btn-sm">Editar</a>

     <form action="EmpresaProcesar" method="post" style="display:inline"
          onsubmit="return confirm('¿Estás seguro que querés eliminar la empresa &quot;<%= util.Html.escJs(e.getNombreNegocio()) %>&quot;?');">
    <input type="hidden" name="accion" value="eliminar">
    <input type="hidden" name="idUsuario" value="<%= util.Html.esc(e.getIdUsuario()) %>">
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
