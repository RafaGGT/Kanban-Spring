# Kanban Spring — Backend

![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.5-6DB33F?logo=springboot&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?logo=mysql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?logo=docker&logoColor=white)
![JWT](https://img.shields.io/badge/Auth-JWT-000000?logo=jsonwebtokens&logoColor=white)
![OAuth2](https://img.shields.io/badge/OAuth2-Google-4285F4?logo=google&logoColor=white)
![License](https://img.shields.io/badge/license-unspecified-lightgrey)

Backend de un tablero Kanban construido con **Spring Boot 3.3.5** y **Java 17**, con autenticación JWT, login con Google OAuth2, rate limiting y persistencia en **MySQL 8.0**. El proyecto está dockerizado con un build multi-stage y `docker-compose` para levantar backend + base de datos con un solo comando.

## Stack

- Java 17 / Spring Boot 3.3.5
- Spring Data JPA + MySQL 8.0
- Spring Security + JWT (com.auth0:java-jwt)
- OAuth2 Client (Google Login)
- Bucket4j (rate limiting)
- Flyway (migraciones, actualmente deshabilitado — ver `application.properties`)
- Docker / Docker Compose

## Requisitos

- [Docker Desktop](https://www.docker.com/products/docker-desktop/) corriendo
- Nada más — Java, Maven y MySQL corren dentro de los contenedores

## Puesta en marcha

1. Clona el repo y entra a la carpeta del proyecto (donde está `pom.xml`).

2. Crea tu archivo de variables de entorno a partir de la plantilla:

   ```bash
   cp .env.example .env
   ```

3. Completa `.env` con tus valores reales — **una variable por línea**:

   ```
   DB_ROOT_PASSWORD=tu_password_root
   DB_USERNAME=kanban_user
   DB_PASSWORD=tu_password_kanban_user
   JWT_SECRET=un_secreto_largo_y_random
   GOOGLE_CLIENT_ID=tu_client_id
   GOOGLE_CLIENT_SECRET=tu_client_secret
   ```

   > **Nunca subas el `.env` real a git.** Ya está cubierto por `.gitignore`.

4. Levanta todo:

   ```bash
   docker-compose up --build
   ```

   Esto construye la imagen del backend (build multi-stage con Maven) y levanta MySQL en paralelo, esperando a que la base de datos esté saludable antes de arrancar el backend.

5. Verifica que esté arriba:

   ```bash
   curl -i http://localhost:8082
   ```

   Un `401 Unauthorized` es la respuesta esperada sin token — confirma que Tomcat y Spring Security están funcionando.

### Comandos útiles

```bash
docker-compose up -d --build   # levantar en segundo plano
docker-compose logs -f backend # ver logs del backend
docker-compose down            # apagar todo
docker-compose down -v         # apagar y borrar también los datos de MySQL
```

## Arquitectura de la dockerización

- **`Dockerfile`**: build multi-stage. La primera etapa compila con Maven; la imagen final solo contiene el `.jar` corriendo sobre un JRE Alpine, con un usuario no-root (`spring`) dedicado.
- **`docker-compose.yml`**: define dos servicios, `db` (MySQL 8.0) y `backend`, conectados por una red interna (`kanban_internal`). El puerto de MySQL no se expone al host por defecto — solo el backend puede hablar con la base de datos.
- **`.dockerignore`**: evita que `.git`, `.idea`, `target/` o el `.env` real terminen dentro del contexto de build.

## Troubleshooting — problemas reales resueltos durante la dockerización

Documentado para referencia futura (y porque el proceso de debug es tan parte del aprendizaje como el resultado final):

| Problema | Causa | Solución |
|---|---|---|
| `MYSQL_USER="root" ... cannot be used for the root user` | El `.env` tenía `DB_USERNAME=root`, y la imagen de MySQL no permite crear un usuario "normal" adicional llamado `root` | Se usa un usuario dedicado (`kanban_user`) para la app; `root` se controla solo con `MYSQL_ROOT_PASSWORD` |
| `no main manifest attribute, in app.jar` | Faltaba el `spring-boot-maven-plugin` en el `pom.xml`, así que `mvn package` generaba un jar plano sin manifest ejecutable | Se agregó el plugin al `<build><plugins>` del `pom.xml` |
| `OpenAI API key must be set` (en bucle, un módulo tras otro: speech, transcription, etc.) | El proyecto tenía la dependencia `spring-ai-starter-model-openai` en el `pom.xml` sin usarla en ningún lado del código; cada submódulo de Spring AI valida la API key por separado al arrancar | Se eliminó la dependencia de Spring AI del `pom.xml` por completo, al confirmar que no se usaba en `src/main/java` |
| Variables de entorno no se leían (`variable is not set`) | El `.env` tenía todas las variables en una sola línea separadas por `;`, en vez de una por línea | Se reescribió el `.env` con el formato correcto: `CLAVE=valor` por línea |
| `unable to get image ...: failed to connect to the docker API` | Docker Desktop no estaba corriendo | Abrir Docker Desktop y esperar a que el daemon esté activo antes de correr `docker-compose` |

## Seguridad — puntos a tener en cuenta

- Las credenciales reales viven únicamente en `.env` (no versionado). El `.env.example` documenta qué variables se necesitan sin exponer valores reales.
- El contenedor del backend corre con un usuario no-root.
- MySQL no expone su puerto al host por defecto; solo es accesible desde la red interna de Docker.
- `application.properties` usa `${VARIABLE}` sin valores por defecto reales — si falta una variable, la app falla al arrancar en vez de usar un secreto hardcodeado silenciosamente.
