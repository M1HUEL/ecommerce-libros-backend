# Librería Raudskinna — API REST

API REST del ecommerce de libros **Librería Raudskinna**. Expone el catálogo
público, la autenticación con JWT, el carrito, las direcciones de envío, el
checkout, el historial de órdenes y la descarga de ejemplares digitales de
demostración.

El proyecto forma parte de un ecommerce separado en tres aplicaciones:

| Aplicación | Repositorio | Responsabilidad |
| --- | --- | --- |
| API REST | este repositorio | Reglas de negocio, persistencia y seguridad |
| Panel administrativo | `M1HUEL/ProyectoAplicacionesWeb` | Administración de catálogo, usuarios y órdenes |
| Storefront | `M1HUEL/ecommerce-libros-frontend` | Catálogo, carrito y compras del cliente |

## Tecnologías

- Java 21
- Spring Boot 4.2
- Spring Web MVC
- Spring Data JPA + Hibernate
- Spring Security con OAuth2 Resource Server (JWT HS256)
- MySQL 8
- Maven Wrapper (`mvnw` / `mvnw.cmd`)
- Almacenamiento local de archivos o Cloudinary

## Requisitos

- JDK 21 o superior
- MySQL 8 en ejecución
- Variables de entorno configuradas (ver la sección de configuración)

## Base de datos

Crea la base una sola vez:

```sql
CREATE DATABASE libreria_raudskinna
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_ai_ci;
```

Hibernate usa `spring.jpa.hibernate.ddl-auto=update`, por lo que las tablas se
crean o actualizan automáticamente al iniciar la aplicación.

La aplicación espera la base `libreria_raudskinna` en `localhost:3306`. La URL
JDBC se puede ajustar en `src/main/resources/application.properties`.

## Configuración

`src/main/resources/application.properties` toma los datos sensibles desde
variables de entorno:

| Variable | Obligatoria | Descripción |
| --- | --- | --- |
| `DB_USERNAME` | Sí | Usuario de MySQL |
| `DB_PASSWORD` | Sí | Contraseña de MySQL |
| `JWT_SECRET` | Sí | Clave en Base64 de al menos 256 bits para firmar los JWT |
| `RAUDSKINNA_ADMIN_PASSWORD` | Sí, si el administrador no existe | Contraseña inicial de `admin@raudskinna.com` |
| `CORS_ALLOWED_ORIGINS` | No | Orígenes permitidos, separados por coma. Valor por defecto: `http://localhost:5500,http://127.0.0.1:5500` |
| `ARCHIVOS_PROVEEDOR` | No | `local` (por defecto) o `cloudinary` |
| `CLOUDINARY_CLOUD_NAME` | Solo con Cloudinary | Nombre del cloud |
| `CLOUDINARY_API_KEY` | Solo con Cloudinary | API key |
| `CLOUDINARY_API_SECRET` | Solo con Cloudinary | API secret |
| `CLOUDINARY_SECURE_DISTRIBUTION` | No | Distribución segura de Cloudinary para archivos privados |

Genera una clave válida para `JWT_SECRET` con:

```bash
openssl rand -base64 48
```

### Ejemplo en PowerShell

```powershell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="tu_password"
$env:JWT_SECRET="<clave-base64-de-48-bytes>"
$env:RAUDSKINNA_ADMIN_PASSWORD="<contrasena-inicial-del-admin>"
```

## Ejecución

```powershell
.\mvnw.cmd spring-boot:run
```

La API queda disponible en `http://localhost:8080`.

### Catálogo de demostración

El catálogo inicial de 23 libros se carga con el perfil `demo`:

```powershell
.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=demo
```

La carga es idempotente: reutiliza autores, categorías, editoriales, libros y
formatos existentes, y no modifica precios ni existencias ya registradas. El
perfil `demo` no crea usuarios ni órdenes.

### Administrador inicial

Al iniciar, si no existe `admin@raudskinna.com`, se crea con rol `ADMIN` y la
contraseña indicada en `RAUDSKINNA_ADMIN_PASSWORD`. Si la cuenta no existe y la
variable está vacía, la aplicación no inicia. La contraseña se almacena como
hash BCrypt.

## Autenticación

1. Envía `POST /api/auth/login` con correo y contraseña.
2. La respuesta incluye `accessToken`, `tokenType` (`Bearer`) y `expiresIn`
   (segundos; por defecto 3600).
3. Envía el token en las rutas protegidas:

```http
Authorization: Bearer <accessToken>
```

La API es *stateless*: no usa sesiones HTTP ni cookies. La identidad del
cliente se obtiene siempre del JWT validado, nunca del cuerpo de la petición.

### Rutas públicas

- `POST /api/auth/login`
- `POST /api/auth/registro`
- `GET /api/libros`
- `GET /api/libros/{id}`
- `GET /api/libros/{id}/formatos`
- `GET /api/catalogo`
- `GET /uploads/**` (portadas locales)

Todas las demás rutas requieren un token válido.

## Endpoints

### Autenticación

| Método | Ruta | Acceso | Descripción |
| --- | --- | --- | --- |
| `POST` | `/api/auth/login` | Público | Autentica y devuelve un JWT |
| `POST` | `/api/auth/registro` | Público | Registra un cliente con rol `USER` |

`POST /api/auth/login`

```json
{
  "correo": "cliente@ejemplo.com",
  "contrasena": "Cliente123!"
}
```

```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
  "tokenType": "Bearer",
  "expiresIn": 3600
}
```

`POST /api/auth/registro`

```json
{
  "nombre": "Cliente Ejemplo",
  "correo": "cliente@ejemplo.com",
  "contrasena": "Cliente123!",
  "telefono": "6441234567"
}
```

Validaciones: correo con formato válido, contraseña de al menos 8 caracteres y
teléfono de exactamente 10 dígitos.

### Catálogo público

| Método | Ruta | Acceso | Descripción |
| --- | --- | --- | --- |
| `GET` | `/api/libros` | Público | Catálogo paginado con búsqueda y filtro por categoría |
| `GET` | `/api/libros/{id}` | Público | Detalle de un libro con sus formatos |
| `GET` | `/api/libros/{id}/formatos` | Público | Formatos, precios y existencias de un libro |
| `GET` | `/api/catalogo` | Público | Catálogo con filtros completos y opciones de filtrado |

Parámetros de `GET /api/libros`:

| Parámetro | Tipo | Valor por defecto | Descripción |
| --- | --- | --- | --- |
| `q` | texto | — | Busca en título o autor |
| `categoria` | texto | — | Filtra por nombre de categoría |
| `page` | entero | `0` | Índice de página, desde cero |
| `size` | entero | `12` | Libros por página |

Parámetros de `GET /api/catalogo`:

| Parámetro | Tipo | Valor por defecto | Descripción |
| --- | --- | --- | --- |
| `q` o `busqueda` | texto | — | Término de búsqueda |
| `categoria` | texto | — | Filtro por categoría |
| `autor` | texto | — | Filtro por autor |
| `orden` | texto | `relevancia` | `relevancia`, `precio-asc`, `precio-desc` |
| `precioMin` | decimal | — | Precio mínimo del libro |
| `precioMax` | decimal | — | Precio máximo del libro |

Respuesta resumida de `/api/catalogo`:

```json
{
  "libros": [
    {
      "libro": {
        "id": 1,
        "titulo": "Clean Code",
        "sinopsis": "...",
        "portadaUrl": "/uploads/portadas/clean-code.jpg",
        "categoria": "Ingeniería de software",
        "editorial": "Prentice Hall",
        "autores": ["Robert C. Martin"]
      },
      "precioDesde": 450.0,
      "disponible": true
    }
  ],
  "categorias": ["Ingeniería de software", "..."],
  "autores": ["Robert C. Martin", "..."]
}
```

Cada formato de `/api/libros/{id}/formatos` tiene la forma:

```json
{
  "id": 1,
  "formato": "PASTA_BLANDA",
  "precio": 450.0,
  "disponible": true,
  "existencias": 12
}
```

`formato` puede ser `PASTA_DURA`, `PASTA_BLANDA` o `DIGITAL`. En formatos
digitales `existencias` es `null`, porque no manejan inventario físico.

### Carrito

Requiere JWT. Todas las operaciones afectan únicamente el carrito del cliente
autenticado.

| Método | Ruta | Descripción |
| --- | --- | --- |
| `GET` | `/api/carrito` | Consulta el carrito |
| `POST` | `/api/carrito/items` | Agrega un formato al carrito |
| `PUT` | `/api/carrito/items/{formatoLibroId}` | Cambia la cantidad de un artículo |
| `DELETE` | `/api/carrito/items/{formatoLibroId}` | Elimina un artículo |

`POST /api/carrito/items`

```json
{
  "formatoLibroId": 1,
  "cantidad": 2
}
```

`PUT /api/carrito/items/{formatoLibroId}`

```json
{
  "cantidad": 3
}
```

Respuesta del carrito:

```json
{
  "carritoId": 1,
  "items": [
    {
      "formatoLibroId": 1,
      "titulo": "Clean Code",
      "formato": "PASTA_BLANDA",
      "cantidad": 2,
      "precioUnitario": 450.0,
      "subtotal": 900.0
    }
  ],
  "total": 900.0
}
```

La cantidad debe ser al menos 1. En formatos físicos se valida la existencia
disponible; los formatos digitales no tienen límite de inventario.

### Direcciones de envío

Requiere JWT. El propietario se obtiene del token.

| Método | Ruta | Descripción |
| --- | --- | --- |
| `GET` | `/api/direcciones` | Lista las direcciones propias |
| `GET` | `/api/direcciones/{direccionId}` | Consulta una dirección propia |
| `POST` | `/api/direcciones` | Registra una dirección |
| `PUT` | `/api/direcciones/{direccionId}` | Actualiza una dirección propia |
| `DELETE` | `/api/direcciones/{direccionId}` | Elimina una dirección propia |

Cuerpo para registrar o actualizar:

```json
{
  "nombreDestinatario": "Cliente Ejemplo",
  "calle": "Av. Universidad",
  "numeroExterior": "123",
  "numeroInterior": "A",
  "colonia": "Centro",
  "codigoPostal": "83000",
  "ciudad": "Hermosillo",
  "estado": "Sonora",
  "pais": "México",
  "referencias": "Entre calles 1 y 2"
}
```

### Órdenes y checkout

Requiere JWT. Cada cliente solo puede consultar sus propias órdenes.

| Método | Ruta | Descripción |
| --- | --- | --- |
| `POST` | `/api/ordenes` | Confirma el carrito y crea la orden |
| `GET` | `/api/ordenes` | Historial de órdenes del cliente |
| `GET` | `/api/ordenes/{id}` | Detalle de una orden propia |
| `GET` | `/api/ordenes/{ordenId}/descargar/{formatoId}` | Descarga un ejemplar digital adquirido |

`POST /api/ordenes`

```json
{
  "direccionId": 1,
  "metodoPago": "TARJETA"
}
```

- `metodoPago` es obligatorio: `TRANSFERENCIA`, `TARJETA` o `EFECTIVO`.
- `direccionId` es obligatorio si el carrito incluye al menos un formato físico.
- Puede ser `null` en compras exclusivamente digitales.

La respuesta es `201 Created`:

```json
{
  "ordenId": 1,
  "fecha": "2026-12-06T10:30:00",
  "estado": "PENDIENTE",
  "total": 900.0
}
```

El total, los precios y los subtotales siempre se calculan en el servidor. El
checkout descuenta el inventario físico dentro de la misma transacción, registra
el pago y vacía el carrito.

Estados de una orden:

| Estado | Significado |
| --- | --- |
| `PENDIENTE` | Orden creada, pendiente de procesamiento |
| `PROCESANDO` | En preparación |
| `ENVIADO` | Enviada al cliente |
| `ENTREGADO` | Entregada |
| `LISTO_PARA_DESCARGAR` | Orden sin envío, disponible para descarga digital |
| `CANCELADO` | Orden cancelada |

Transiciones permitidas:

```text
PENDIENTE → PROCESANDO | CANCELADO
PROCESANDO → ENVIADO | CANCELADO
ENVIADO → ENTREGADO
LISTO_PARA_DESCARGAR → ENTREGADO | CANCELADO
```

Las órdenes que solo contienen formatos digitales se crean como
`LISTO_PARA_DESCARGAR`; las que incluyen formatos físicos se crean como
`PENDIENTE`.

### Descarga digital

`GET /api/ordenes/{ordenId}/descargar/{formatoId}`

Devuelve un PDF de demostración (`application/pdf`) con
`Content-Disposition: attachment`. La descarga se autoriza cuando:

- la orden pertenece al cliente autenticado;
- la orden incluye el formato solicitado;
- el formato es `DIGITAL`;
- la orden no está en estado `CANCELADO`.

También se permite en órdenes mixtas, siempre que incluyan el formato digital.
El libro digital completo no se almacena: se entrega el PDF de demostración
empaquetado en `src/main/resources/descargas/`.

### Perfil

Requiere JWT. Cada cliente solo puede consultar y modificar su propia cuenta.

| Método | Ruta | Descripción |
| --- | --- | --- |
| `GET` | `/api/perfil` | Consulta el perfil autenticado |
| `PUT` | `/api/perfil` | Actualiza nombre y teléfono |
| `PUT` | `/api/perfil/contrasena` | Cambia la contraseña |

`PUT /api/perfil`

```json
{
  "nombre": "Cliente Ejemplo",
  "telefono": "6441234567"
}
```

`PUT /api/perfil/contrasena`

```json
{
  "contrasenaActual": "Cliente123!",
  "contrasenaNueva": "NuevaClave123!"
}
```

El perfil nunca expone la contraseña ni su hash.

## Errores

Los errores usan el mismo formato JSON en toda la API:

```json
{
  "fechaHora": "2026-12-06T10:30:00",
  "estado": 400,
  "error": "Bad Request",
  "mensaje": "Descripción del error",
  "ruta": "/api/carrito/items"
}
```

| Código | Situación |
| --- | --- |
| `400 Bad Request` | Datos inválidos o regla de negocio incumplida |
| `401 Unauthorized` | Token ausente, inválido o expirado |
| `403 Forbidden` | Sin permisos sobre el recurso |
| `404 Not Found` | Recurso inexistente o ajeno al cliente |
| `409 Conflict` | Conflicto de estado o inventario insuficiente |

## Archivos y portadas

- Los archivos locales se guardan bajo `app.uploads.dir` (por defecto
  `uploads/`) y se publican en `/uploads/**`.
- El tamaño máximo por archivo es de 5 MB (6 MB por petición).
- Con `ARCHIVOS_PROVEEDOR=cloudinary` las portadas y descargas usan Cloudinary.
- Las portadas aceptan una URL pública o una clave interna resuelta por el
  proveedor de almacenamiento.

## Estructura del proyecto

```text
src/main/java/com/itson/ecommerce/api
├── config        Seguridad, JWT, CORS, recursos y datos iniciales
├── controller    Endpoints REST
├── dto           Contratos de entrada y salida
├── exception     Manejo centralizado de errores
├── model         Entidades JPA y enums
├── repository    Repositorios Spring Data
├── service       Reglas de negocio y transacciones
└── storage       Almacenamiento local o Cloudinary
```

Reglas de diseño del proyecto:

- Las entidades JPA no se exponen directamente: las respuestas usan DTO.
- Las validaciones y reglas de negocio viven en la capa `service`.
- La identidad del cliente proviene del JWT, nunca del cuerpo de la petición.
- Las operaciones de checkout son transaccionales.

## Datos de demostración

El repositorio del panel incluye `docs/datos-demo.sql`, un script
autosuficiente con catálogo, usuarios cliente, direcciones, carritos, órdenes,
pagos e inventario de ejemplo. El script es idempotente y complementa la carga
del perfil `demo`. Consulta `docs/DATOS-DEMO.md` en ese repositorio para las
credenciales y el detalle de los datos.

## Comprobación rápida

```bash
# Catálogo público
curl http://localhost:8080/api/catalogo

# Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"correo":"cliente@ejemplo.com","contrasena":"Cliente123!"}'

# Carrito autenticado
curl http://localhost:8080/api/carrito \
  -H "Authorization: Bearer <accessToken>"
```
