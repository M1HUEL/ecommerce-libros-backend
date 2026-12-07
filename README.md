# Librería Raudskinna — API REST

Backend del ecommerce de libros **Librería Raudskinna**. Expone la API REST que
consume el storefront público y concentra las reglas de negocio, la persistencia
y la seguridad del sistema.

Incluye catálogo, autenticación con JWT, carrito, direcciones, checkout,
historial de órdenes, perfil y descarga de ejemplares digitales. El storefront
vive en `ecommerce-libros-frontend` y el panel administrativo en
`ProyectoAplicacionesWeb`.

## Requisitos previos para la instalación

- JDK 21.
- MySQL 8 o compatible, con el servicio en ejecución.
- Maven Wrapper incluido en el repositorio (`mvnw` / `mvnw.cmd`).

## Pasos para configurar el entorno de desarrollo

1. Crear la base de datos:

   ```sql
   CREATE DATABASE IF NOT EXISTS libreria_raudskinna;
   ```

2. Definir las variables de entorno antes de iniciar:

   | Variable | Descripción |
   |---|---|
   | `DB_USERNAME` | Usuario de MySQL |
   | `DB_PASSWORD` | Contraseña de MySQL |
   | `JWT_SECRET` | Clave Base64 para firmar los JWT (mínimo 32 bytes) |
   | `RAUDSKINNA_ADMIN_PASSWORD` | Contraseña inicial del administrador |
   | `ARCHIVOS_PROVEEDOR` | Opcional; por defecto `local` |

   En PowerShell: `$env:DB_USERNAME = "valor"`. En Bash: `export DB_USERNAME=valor`.

3. Hibernate crea y actualiza las tablas automáticamente
   (`spring.jpa.hibernate.ddl-auto=update`).

## Instrucciones para ejecutar la aplicación

```powershell
.\mvnw.cmd spring-boot:run
```

```bash
bash ./mvnw spring-boot:run
```

La API queda disponible en `http://localhost:8080/api`.

Catálogo de demostración (opcional):

```powershell
.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=demo
```

## Credenciales de prueba (cuando sean necesarias)

- **Administrador:** `admin@raudskinna.com`; contraseña igual al valor de
  `RAUDSKINNA_ADMIN_PASSWORD`. Se crea al iniciar si no existe.
- **Clientes:** registrar con `POST /api/auth/registro`, iniciar sesión con
  `POST /api/auth/login` y enviar el JWT como `Authorization: Bearer <token>`.

Las rutas de registro, login y catálogo son públicas; las demás requieren JWT.

## Tecnologías utilizadas

Java 21, Spring Boot 4, Spring Security con JWT, Spring Data JPA, Hibernate,
MySQL, Maven Wrapper, almacenamiento local y Cloudinary.

## Estructura general del proyecto

```text
.
├── pom.xml, mvnw, mvnw.cmd
├── README.md
└── src/main/
    ├── java/com/itson/ecommerce/api/
    │   ├── config/          seguridad, JWT, CORS e inicializadores
    │   ├── controller/      endpoints de la API REST
    │   ├── dto/             contratos de entrada y salida
    │   ├── exception/       manejo de errores
    │   ├── model/           entidades JPA
    │   ├── repository/      persistencia
    │   ├── service/         reglas de negocio
    │   └── storage/         almacenamiento local y Cloudinary
    └── resources/
        ├── application.properties
        └── descargas/       PDF de demostración
```

## Datos de demostración

El repositorio `ProyectoAplicacionesWeb` incluye `docs/datos-demo.sql` con
catálogo, usuarios, direcciones, órdenes, pagos e inventario de ejemplo.
