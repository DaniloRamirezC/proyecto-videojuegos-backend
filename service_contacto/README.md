# service-contacto — RetroGaming

Microservicio asignado a Nico según `Microservicio Retrogaming`.

- Puerto: `8084`
- Base de datos PostgreSQL: `bd_contacto`
- Tabla: `contacto`
- Columnas: `id_contacto` (PK), `nombre_contacto`, `email_contacto`, `mensaje`

## Requisitos
Java 21, Maven y PostgreSQL.

## Preparar PostgreSQL
Crear únicamente la base de datos:

```sql
CREATE DATABASE bd_contacto;
```

Al iniciar el servicio, JPA crea/actualiza la tabla `contacto` a partir de la entidad.

## Configuración local
En `src/main/resources/application.yml` están los valores locales de conexión (`postgres` / `postgres`) y el puerto `8084`, siguiendo el backend recibido. Si tu clave de PostgreSQL es distinta, cambia `spring.datasource.password`.

La propiedad `jwt.secret` coincide con la configurada en `service-autenticacion` del backend recibido. Si el equipo cambia esa clave, debe actualizarse aquí también.

## Ejecutar
Desde esta carpeta:

```bash
mvn spring-boot:run
```

## Swagger
`http://localhost:8084/swagger-ui.html`

## API
Base: `/api/contactos`

| Método | Ruta | Uso | Seguridad |
|---|---|---|---|
| POST | `/api/contactos` | Registrar un mensaje | Público |
| GET | `/api/contactos` | Listar mensajes | JWT |
| GET | `/api/contactos/{id}` | Consultar por ID | JWT |
| PUT | `/api/contactos/{id}` | Actualizar por ID | JWT |
| DELETE | `/api/contactos/{id}` | Eliminar por ID | JWT |

Ejemplo de cuerpo para POST/PUT:

```json
{
  "nombreContacto": "Ana Pérez",
  "emailContacto": "ana@correo.cl",
  "mensaje": "Quisiera consultar por un videojuego."
}
```

## Alcance
Esta entrega contiene solo `service_contacto`. No incluye ni modifica los microservicios asignados a los demás integrantes.
