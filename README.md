# Proyecto Pokémon Go (DSY1104)
Frontend estático HTML/CSS/JS + Backend Spring Boot 3.4 / Java 21 + MySQL + JWT + Swagger.
## Ejecutar
1. Instala JDK 21, Maven y MySQL.
2. Cambia `backend/src/main/resources/application.properties` para poner tu contraseña de MySQL y secreto JWT largo.
3. Desde `backend`, corre `mvn spring-boot:run`.
4. Usa VS Code Live Server para abrir `frontend/index.html`.
5. Login demo: admin / Admin123!
## API
POST /auth/login; GET/POST /v1/pokemons; GET /v2/pokemons; GET /v2/pokemons/{id}; PUT y DELETE /v2/pokemons/{id}.
**Este proyecto es una base generada y necesita probarse localmente, revisar permisos y capturar evidencia real antes de entregar.**
