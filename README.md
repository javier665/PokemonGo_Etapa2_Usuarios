# PokémonGo – Etapa 2

## Descripción del proyecto

Sistema de gestión de Pokémon y usuarios desarrollado mediante una arquitectura de microservicios, con autenticación JWT y control de acceso mediante roles.

## Tecnologías utilizadas

- Java 21
- Spring Boot
- Spring Security
- Spring Cloud Gateway
- MySQL
- Maven
- HTML, CSS y JavaScript
- IntelliJ IDEA
- Swagger
- Git y GitHub

## Arquitectura

| Componente | Puerto |
|---|---|
| API Gateway y Frontend | 8080 |
| Microservicio Pokémon | 8081 |
| Microservicio Usuarios | 8082 |
| MySQL | 3306 |

## Funcionalidades

- Crear, consultar, actualizar y eliminar Pokémon.
- Gestión de usuarios.
- Inicio de sesión mediante JWT.
- Roles ADMIN y ENTRENADOR.
- Restricción de operaciones según los permisos.
- Comunicación mediante API Gateway.

## Roles de usuario

- ADMIN: gestión de Pokémon y usuarios.
- ENTRENADOR: consulta de Pokémon sin permisos de modificación.

## Instrucciones de ejecución

1. Abrir los proyectos backend, usuarios-service y gateway en IntelliJ IDEA.
2. Iniciar MySQL.
3. Crear los archivos application.properties a partir de las plantillas proporcionadas.
4. Configurar las credenciales de MySQL y utilizar el mismo secreto JWT en ambos microservicios.
5. Ejecutar los dos microservicios.
6. Ejecutar el API Gateway.
7. Acceder a http://localhost:8080 desde el navegador.

## Pruebas realizadas

- Inicio de sesión correcto e incorrecto.
- CRUD de Pokémon.
- CRUD de usuarios.
- Validación de roles.
- Restricción de operaciones no autorizadas mediante HTTP 403.

## Repositorio

https://github.com/javier665/PokemonGo_Etapa2_Usuarios

Proyecto académico – Duoc UC.