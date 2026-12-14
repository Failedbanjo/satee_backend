# SATEE Backend

API REST de SATEE (taller de soporte técnico): Java 17, Jakarta EE 10 (JAX-RS, CDI, JPA) sobre WildFly 27 y PostgreSQL.

## Arquitectura por capas

```
controller/   Recibe la petición HTTP y responde. No contiene reglas de negocio.
service/      Reglas de negocio y transacciones (@Transactional).
dao/          Acceso a datos con JPA. Solo persistencia.
model/        Entidades JPA.
dto/          Objetos de entrada/salida de la API (p. ej. UsuarioResponse, sin contraseña).
exception/    Excepciones de la API y mapeo global a respuestas JSON {"error": "..."}.
security/     JWT (JwtFilter, JwtUtil), BCrypt (PasswordUtil) y @SoloPropietario.
config/       CORS, ruta base /api y variables de entorno (AppConfig). La conexión a la base
              la define el Dockerfile en WildFly (java:jboss/datasources/PostgresDS).
constantes/   Roles y estados, para no repetir textos sueltos.
util/         Validador de cédula, correo y escape de HTML.
```

## Seguridad

- Todos los endpoints, salvo `/api/auth/*`, exigen `Authorization: Bearer <token>` (8 horas de validez).
- El rol y el usuario se leen del token, nunca de parámetros enviados por el cliente.
- Solo el PROPIETARIO puede: crear, reponer o eliminar inventario; registrar o inhabilitar empleados; ver la auditoría (`/api/historial`).

## Variables de entorno (Render)

| Variable | Uso |
|---|---|
| `DB_URL` | Conexión JDBC, p. ej. `jdbc:postgresql://dpg-xxxx-a:5432/satee_db` |
| `DB_USER` | Usuario de la base |
| `DB_PASSWORD` | Contraseña de la base |
| `JWT_SECRET` | Clave de firma de los tokens (si falta, se usa una de desarrollo y se avisa en el log) |
| `EMAIL_PASS` | Clave de aplicación de Gmail para enviar correos |
| `EMAIL_USER` | Correo remitente (opcional) |

## Compilar y probar

```
./mvnw package
```

Ejecuta las pruebas unitarias (`src/test`) y genera `target/satee_backend-1.0-SNAPSHOT.war`.
El `Dockerfile` compila el proyecto dentro de la imagen, por eso `target/` no se guarda en git.
