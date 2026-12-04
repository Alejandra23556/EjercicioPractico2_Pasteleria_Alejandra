# Dulce Antojo - Pastelería

## Caso Práctico 2 - SC403

### Descripción del proyecto

Dulce Antojo es una aplicación web desarrollada para
la administración de una pastelería, utilizando
Spring Boot y MySQL.

El sistema permite administrar postres y categorías,
consultar el catálogo de productos, realizar búsquedas
personalizadas y visualizar reportes de ventas.

## Tecnologías utilizadas

- Java 21
- Spring Boot 4.0.10
- Spring MVC
- Spring Data JPA
- Spring Security
- Thymeleaf
- Hibernate
- MySQL
- Maven
- HTML5
- CSS
- Apache NetBeans
- Git y GitHub

## Funcionalidades

### Administración de postres

- Registrar postres.
- Consultar postres.
- Modificar postres.
- Eliminar postres.
- Administrar precios y existencias.
- Administrar el estado de los productos.

### Administración de categorías

- Registrar categorías.
- Consultar categorías.
- Modificar categorías.
- Eliminar categorías.

### Catálogo de productos

- Visualización de postres activos.
- Búsqueda por nombre.
- Búsqueda por categoría.
- Búsqueda por rango de precios.
- Búsqueda mediante filtros combinados.

### Reportes

- Reporte de ventas por postre.
- Cantidad de unidades vendidas.
- Monto total registrado.
- Consultas mediante SQL nativo.

## Arquitectura del proyecto

El proyecto utiliza una arquitectura por capas:

- Controller: gestión de solicitudes HTTP.
- Domain: entidades de la base de datos.
- Repository: acceso a los datos.
- Service: lógica de negocio.
- Service Impl: implementación de los servicios.
- Templates: vistas HTML con Thymeleaf.

## Base de datos

- Motor: MySQL.
- Base de datos: pasteleria_ventas.
- Puerto: 3306.
- Usuario local: usuario_caso_practico_02.

Se debe ejecutar previamente el script SQL
correspondiente al caso práctico.

## Configuración

El archivo application.properties contiene la
configuración general del sistema.

Las credenciales personales de correo electrónico
se administran mediante variables de entorno:

- MAIL_USUARIO
- MAIL_CLAVE

También se pueden configurar las credenciales
de MySQL mediante:

- DB_USUARIO
- DB_CLAVE

No se incluyen credenciales personales de correo
ni tokens de acceso en el repositorio.

## Instrucciones de ejecución

1. Clonar el repositorio.
2. Abrir el proyecto en Apache NetBeans.
3. Configurar la base de datos MySQL.
4. Ejecutar el script SQL del caso práctico.
5. Realizar Clean and Build.
6. Ejecutar el proyecto.
7. Abrir http://localhost:8087 en el navegador.

## Rutas principales

| Ruta | Descripción |
| --- | --- |
| / | Página de inicio |
| /postres/catalogo | Catálogo de postres |
| /postres/listado | Administración de postres |
| /categorias/listado | Administración de categorías |
| /reportes/ventas | Reporte de ventas |

## Repositorio

https://github.com/Alejandra23556/EjercicioPractico2_Pasteleria_Alejandra

## Información académica

- Curso: SC403.
- Proyecto: Caso Práctico 2.
- Sistema: Pastelería Dulce Antojo.
- Año: 2026.

Proyecto desarrollado con fines académicos.
