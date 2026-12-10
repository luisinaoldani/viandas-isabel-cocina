# Viandas Isabel Cocina

## Propuesta TP Desarrollo - Lenguaje de Programación Java

## Grupo

### Integrantes

| Legajo | Apellido y Nombre     |
| ------ | --------------------- |
| 53999  | Oldani, Luisina María |
| 55158  | Setti, Francisco      |

## Tema

Sistema de venta mayorista de viandas.

### Descripción

La aplicación web cliente-servidor a desarrollar consiste en un sistema de venta mayorista de viandas a distintos tipos de clientes comerciales para la empresa **Isabel Cocina**. Los pedidos podrán ser realizados tanto por empresas que encargan viandas semanales para sus empleados, como por negocios que compran para su posterior reventa. El sistema gestionará la carga de pedidos para facilitar la organización de la producción.

## Modelo

[Enlace a Diagrama de Clases y Modelo de Datos](https://drive.google.com/file/d/1iFXt3sFQhubpgW-yk16cap_vWmWM1m17/view?usp=sharing)

## Video Demo del Sistema

[Enlace al video demo](https://drive.google.com/file/d/103Bv4ciAHpwefYbSbTzSJyAv3qZizkL5/view?usp=sharing)

## Checklist

### Regularidad

| Requerimiento        | Detalle                                                                                             |
| :------------------- | :-------------------------------------------------------------------------------------------------- |
| **ABMC simple**      | 1. Vianda<br>2. Ingrediente                                                                         |
| **ABMC dependiente** | 1. Ingrediente_vianda {depende de} Vianda e Ingrediente                                             |
| **CU NO-ABMC**       | 1. CUU Realizar pedido                                                                              |
| **Listado simple**   | 1. Listado de las viandas => Detalle muestra información completa de las viandas y sus ingredientes |
| **Listado complejo** | -                                                                                                   |

### Aprobación Directa

| Requerimiento                    | Detalle                                                                                                                                  |
| :------------------------------- | :--------------------------------------------------------------------------------------------------------------------------------------- |
| **ABMC**                         | 1. Administrador<br>2. Empresa<br>3. Mayorista<br>4. Vianda<br>5. Ingrediente<br>6. Ingrediente_vianda<br>7. Pedido<br>8. Detalle_pedido |
| **CU "Complejo"**(nivel resumen) | 1. CUR Seguimiento de pedidos (CUU Realizar pedido, CUU Consultar listado de pedidos por estado, CUU Actualizar estado de pedido)        |
| **Listado complejo**             | 1. Listado de pedidos confirmados                                                                                                        |
| **Nivel de acceso**              | 1. Usuario<br>2. Administrador                                                                                                           |
