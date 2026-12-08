<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.LinkedList" %>
<%@ page import="entities.Vianda" %>

<!DOCTYPE html>
<html lang="es">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Viandas</title>
<jsp:include page="/WEB-INF/jsp/estilos.jsp" />
</head>
<body>
<jsp:include page="/WEB-INF/jsp/menu.jsp" />
<main class="page">
<h1>Viandas</h1>

 <% LinkedList <Vianda> lista = (LinkedList<Vianda>) request.getAttribute("listaViandas"); %>
 <% String error = (String) request.getAttribute("error"); %>
 <% if (error != null) { %>
    <div class="alert alert-danger" role="alert"><%= error %></div>
 <% } %>

 <a href ="vianda?action=new" class ="btn btn-primary">Nueva Vianda</a>
 <div class="table-scroll">
<table class = "table table-striped">
<tr>
    <th>Id Vianda </th>
    <th>Nombre </th>
    <th>Descripcion </th>
    <th>Precio Unitario </th>
    <th>Tipo </th>
    <th>Activa </th>
    <th>Acciones </th>
</tr>
    <% for (Vianda via: lista){ %>
   <tr>
   <td><%= via.getIdVianda() %> </td>
   <td><%= via.getNombre() %> </td>
   <td><%= via.getDescripcion() %> </td>
   <td><%= via.getPrecioUnitario() %> </td>
   <td><%= via.getTipo()%> </td>
   <td><%= via.isActiva()  ? "Si": "No" %> </td>
   <td>
   
  <a href="vianda?action=edit&idVianda=<%= via.getIdVianda() %>" class="btn btn-warning btn-sm">Editar</a>
  
  <a href="vianda?action=detalle&idVianda=<%= via.getIdVianda() %>" class="btn btn-info btn-sm">Ver detalle</a>
   
     <form action="ViandaProcesar" method="post" style="display:inline"
          onsubmit="return confirm('¿Estas seguro que queres eliminar la vianda &quot;<%= via.getNombre() %>&quot;?');">
    <input type="hidden" name="accion" value="eliminar">
    <input type="hidden" name="idVianda" value="<%= via.getIdVianda() %>">
    <button type ="submit" class="btn btn-danger btn-sm">Eliminar</button>
   <input type="hidden" name="csrf" value="<%= session.getAttribute("csrf") %>">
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