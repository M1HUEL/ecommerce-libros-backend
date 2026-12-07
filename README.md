# Librería Raudskinna — API REST

Backend del ecommerce de libros **Librería Raudskinna**. Expone la API REST que
consume el storefront público y concentra las reglas de negocio, la persistencia
y la seguridad del sistema.

- **Catálogo público:** libros, formatos, precios, disponibilidad y filtros.
- **Autenticación:** registro e inicio de sesión con JWT.
- **Clientes:** carrito, direcciones de envío, perfil e historial de órdenes.
- **Compras:** checkout transaccional y descarga de ejemplares digitales.
- **Administración:** catálogo inicial de demostración y cuenta administradora.

El storefront vive en el repositorio separado `ecommerce-libros-frontend`. El
panel administrativo vive en el repositorio `ProyectoAplicacionesWeb`.

## Requisitos previos para la instalación

- JDK 21.
- MySQL 8 o compatible, con el servicio en ejecución.
- Maven Wrapper incluido en el repositorio (`mvnw` / `mvnw.cmd`).
- Variables de entorno para la base de datos, el JWT y el administrador.

## Pasos para configurar el entorno de desarrollo

1. Crear la base de datos:

   ```sql
   CREATE DATABASE libreria_raudskinna
       CHARACTER SET utf8mb4
       COLLATE utf8mb4_0900_ai_ci;
   ```

2. Definir las variables de entorno antes de iniciar:

   | Variable | Descripción |
   |---|---|
   | `DB_USERNAME` | Usuario de MySQL |
   | `DB_PASSWORD` | Contraseña de MySQL |
   | `JWT_SECRET` | Clave Base64 para firmar los JWT (mínimo 32 bytes) |
   | `RAUDSKINNA_ADMIN_PASSWORD` | Contraseña inicial del administrador |
   | `CORS_ALLOWED_ORIGINS` | Opcional; orígenes permitidos separados por coma |
   | `ARCHIVOS_PROVEEDOR` | Opcional; por defecto `local` |
   | `CLOUDINARY_CLOUD_NAME`, `CLOUDINARY_API_KEY`, `CLOUDINARY_API_SECRET` | Solo al usar Cloudinary |

   En PowerShell: `$env:DB_USERNAME = "valor"`. En Bash: `export DB_USERNAME=valor`.

   Generar una clave válida para `JWT_SECRET`:

   ```bash
   openssl rand -base64 48
   ```

3. Hibernate crea y actualiza las tablas automáticamente
   (`spring.jpa.hibernate.ddl-auto=update`).

4. Configurar CORS según el origen del storefront. Por defecto se permiten
   `http://localhost:5500` y `http://127.0.0.1:5500`.

## Instrucciones para ejecutar la aplicación

Desde la raíz de este repositorio:

```powershell
.\mvnw.cmd spring-boot:run
```

```bash
bash ./mvnw spring-boot:run
```

La API queda disponible en `http://localhost:8080/api`.

Catálogo de demostración (opcional, perfil `demo`):

```powershell
.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=demo
```

La carga es idempotente: reutiliza autores, categorías, editoriales, libros y
formatos existentes, y no modifica precios ni existencias ya registradas.

## Credenciales de prueba (cuando sean necesarias)

- **Administrador:** `admin@raudskinna.com`; contraseña igual al valor de
  `RAUDSKINNA_ADMIN_PASSWORD`. Se crea al iniciar si no existe.
- **Clientes:** registrar desde `http://localhost:5500/pages/registro.html` o con
  `POST /api/auth/registro`. Iniciar sesión con `POST /api/auth/login` y enviar
  el JWT como `Authorization: Bearer <token>`.

## Autenticación

1. Enviar `POST /api/auth/login` con `{ correo, contrasena }`.
2. La respuesta incluye `accessToken`, `tokenType` (`Bearer`) y `expiresIn`
   (por defecto 3600 segundos).
3. Enviar el token en las rutas protegidas:

   ```http
   Authorization: Bearer <accessToken>
   ```

La API es *stateless*: no usa sesiones HTTP ni cookies. La identidad del cliente
se obtiene siempre del JWT validado, nunca del cuerpo de la petición.

Son públicas las rutas de registro, login, catálogo y `/uploads/**`. Todas las
demás requieren un token válido.

## Endpoints principales

| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| `POST` | `/api/auth/login` | Público | Autentica y devuelve un JWT |
| `POST` | `/api/auth/registro` | Público | Registra un cliente |
| `GET` | `/api/libros` | Público | Catálogo paginado con búsqueda y categoría |
| `GET` | `/api/libros/{id}` | Público | Detalle de un libro con sus formatos |
| `GET` | `/api/libros/{id}/formatos` | Público | Formatos, precios y existencias |
| `GET` | `/api/catalogo` | Público | Catálogo con filtros completos |
| `GET` | `/api/carrito` | JWT | Consulta el carrito del cliente |
| `POST` | `/api/carrito/items` | JWT | Agrega un formato al carrito |
| `PUT` | `/api/carrito/items/{formatoLibroId}` | JWT | Cambia la cantidad |
| `DELETE` | `/api/carrito/items/{formatoLibroId}` | JWT | Elimina un artículo |
| `GET` | `/api/direcciones` | JWT | Lista las direcciones propias |
| `GET` | `/api/direcciones/{direccionId}` | JWT | Consulta una dirección propia |
| `POST` | `/api/direcciones` | JWT | Registra una dirección |
| `PUT` | `/api/direcciones/{direccionId}` | JWT | Actualiza una dirección propia |
| `DELETE` | `/api/direcciones/{direccionId}` | JWT | Elimina una dirección propia |
| `POST` | `/api/ordenes` | JWT | Confirma el carrito y crea la orden |
| `GET` | `/api/ordenes` | JWT | Historial de órdenes del cliente |
| `GET` | `/api/ordenes/{id}` | JWT | Detalle de una orden propia |
| `GET` | `/api/ordenes/{ordenId}/descargar/{formatoId}` | JWT | Descarga un ejemplar digital |
| `GET` | `/api/perfil` | JWT | Consulta el perfil autenticado |
| `PUT` | `/api/perfil` | JWT | Actualiza nombre y teléfono |
| `PUT` | `/api/perfil/contrasena` | JWT | Cambia la contraseña |

Filtros de `GET /api/catalogo`: `q` o `busqueda`, `categoria`, `autor`, `orden`
(`relevancia`, `precio-asc`, `precio-desc`), `precioMin` y `precioMax`.

El checkout recibe `{ direccionId, metodoPago }`. `metodoPago` es obligatorio
(`TRANSFERENCIA`, `TARJETA` o `EFECTIVO`) y `direccionId` es obligatorio cuando
el carrito incluye formatos físicos; puede ser `null` en compras exclusivamente
digitales.

Reglas relevantes:

- El total, los precios y los subtotales se calculan siempre en el servidor.
- El inventario físico se descuenta dentro de la transacción del checkout.
- Los formatos digitales no manejan inventario ni límite de compra.
- La descarga digital se permite al dueño de la orden si incluye el formato
  `DIGITAL` y la orden no está `CANCELADO`, incluso en órdenes mixtas.
- Cada cliente solo puede consultar y modificar sus propios recursos.

Los errores usan el formato `{ fechaHora, estado, error, mensaje, ruta }`.

## Tecnologías utilizadas

Java 21, Spring Boot 4, Spring Web MVC, Spring Security con JWT (OAuth2 Resource
Server), Spring Data JPA, Hibernate, MySQL, Maven Wrapper, almacenamiento local y
Cloudinary.

## Estructura general del proyecto

```text
.
├── pom.xml, mvnw, mvnw.cmd
├── README.md
└── src/
    └── main/
        ├── java/com/itson/ecommerce/api/
        │   ├── config/              seguridad, JWT, CORS e inicializadores
        │   ├── controller/          endpoints de la API REST
        │   ├── dto/                 contratos de entrada y salida
        │   ├── exception/           manejo centralizado de errores
        │   ├── model/               entidades JPA y enums
        │   ├── repository/          persistencia
        │   ├── service/             reglas de negocio
        │   └── storage/             almacenamiento local y Cloudinary
        └── resources/
            ├── application.properties
            └── descargas/           PDF de demostración para formatos digitales
```

## Datos de demostración

El repositorio `ProyectoAplicacionesWeb` incluye `docs/datos-demo.sql`, un script
autosuficiente con catálogo, usuarios cliente, direcciones, carritos, órdenes,
pagos e inventario de ejemplo. Consulta `docs/DATOS-DEMO.md` en ese repositorio
para las credenciales y el detalle de los datos.
