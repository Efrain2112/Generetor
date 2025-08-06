# Generador de Endpoints Dinámicos

Una aplicación Spring Boot que genera automáticamente endpoints CRUD para cualquier tabla de PostgreSQL. El sistema detecta las tablas existentes en la base de datos y crea endpoints REST dinámicos para realizar operaciones CRUD sin necesidad de escribir código adicional.

## Características

- 🚀 **CRUD automático**: Genera endpoints para cualquier tabla de PostgreSQL
- 🔄 **Detección dinámica**: Descubre automáticamente las tablas en la base de datos
- 📊 **API REST**: Endpoints RESTful estándar para todas las operaciones
- 🐳 **Docker Ready**: Configuración completa con Docker Compose
- ⚡ **Sin configuración**: No necesitas definir entidades ni repositorios

## Requisitos

- Java 17+
- Maven 3.6+
- Docker y Docker Compose

## Cómo ejecutar el programa

### Opción 1: Usando Docker Compose (Recomendado)

1. **Clona el repositorio y navega al directorio:**
   ```bash
   cd tu-proyecto
   ```

2. **Ejecuta todo el stack (base de datos + aplicación):**
   ```bash
   docker-compose up -d
   ```

3. **Verifica que todo esté funcionando:**
   ```bash
   docker-compose logs app
   ```

4. **La aplicación estará disponible en:** `http://localhost:8080`

### Opción 2: Desarrollo local

1. **Inicia solo la base de datos:**
   ```bash
   docker-compose up -d db
   ```

2. **Compila y ejecuta la aplicación:**
   ```bash
   mvn clean package -Dmaven.test.skip=true
   java -jar target/dynamicendpoint-0.0.1-SNAPSHOT.jar
   ```

## Crear tablas de ejemplo

Para probar la aplicación, puedes crear una tabla de ejemplo:

```bash
# Conectarse a la base de datos
docker exec -it generetor-db-1 psql -U tu_usuario -d tu_base_de_datos

# Crear tabla de usuarios
CREATE TABLE usuarios (
    id SERIAL PRIMARY KEY,
    nombre VARCHAR(100),
    email VARCHAR(100)
);

# Insertar datos de prueba
INSERT INTO usuarios (nombre, email) VALUES 
    ('Juan Pérez', 'juan@email.com'),
    ('María García', 'maria@email.com');
```

## Endpoints disponibles

La aplicación genera automáticamente los siguientes endpoints para cada tabla:

### Patrón de URLs
```
GET    /api/{tabla}        - Lista todos los registros
GET    /api/{tabla}/{id}   - Obtiene un registro por ID
POST   /api/{tabla}        - Crea un nuevo registro
DELETE /api/{tabla}/{id}   - Elimina un registro por ID
```

### Ejemplos con la tabla `usuarios`

#### 1. Listar todos los usuarios
```bash
curl http://localhost:8080/api/usuarios
```

**Respuesta:**
```json
[
  {"id":1,"nombre":"Juan Pérez","email":"juan@email.com"},
  {"id":2,"nombre":"María García","email":"maria@email.com"}
]
```

#### 2. Obtener un usuario por ID
```bash
curl http://localhost:8080/api/usuarios/1
```

**Respuesta:**
```json
{"id":1,"nombre":"Juan Pérez","email":"juan@email.com"}
```

#### 3. Crear un nuevo usuario
```bash
curl -X POST http://localhost:8080/api/usuarios \
  -H "Content-Type: application/json" \
  -d '{"nombre":"Carlos Lopez","email":"carlos@email.com"}'
```

**Respuesta:**
```
OK
```

#### 4. Eliminar un usuario
```bash
curl -X DELETE http://localhost:8080/api/usuarios/3
```

**Respuesta:**
```
Deleted
```

## Probar con PowerShell (Windows)

Si estás usando PowerShell, usa estos comandos:

```powershell
# Listar usuarios
Invoke-RestMethod -Uri "http://localhost:8080/api/usuarios"

# Obtener usuario por ID
Invoke-RestMethod -Uri "http://localhost:8080/api/usuarios/1"

# Crear usuario
Invoke-RestMethod -Uri "http://localhost:8080/api/usuarios" -Method POST -ContentType "application/json" -Body '{"nombre":"Carlos Lopez","email":"carlos@email.com"}'

# Eliminar usuario
Invoke-RestMethod -Uri "http://localhost:8080/api/usuarios/3" -Method DELETE
```

## Comandos útiles

```bash
# Ver logs de la aplicación
docker-compose logs app

# Ver logs en tiempo real
docker-compose logs -f app

# Reiniciar la aplicación
docker-compose restart app

# Parar todo
docker-compose down

# Parar y eliminar volúmenes (borra la base de datos)
docker-compose down -v
```

## Configuración

La aplicación se configura automáticamente usando las variables de entorno definidas en `docker-compose.yml`:

- **Base de datos:** `tu_base_de_datos`
- **Usuario:** `tu_usuario`
- **Contraseña:** `tu_password`
- **Puerto de la app:** `8080`
- **Puerto de PostgreSQL:** `5432`

## Estructura del proyecto

```
├── src/main/java/com/example/dynamicendpoint/
│   ├── DynamicEndpointApplication.java      # Clase principal
│   └── controller/
│       └── GenericCrudController.java       # Controlador dinámico
├── src/main/resources/
│   └── application.properties               # Configuración
├── docker-compose.yml                       # Configuración Docker
├── Dockerfile                              # Imagen de la aplicación
└── pom.xml                                 # Dependencias Maven
```

## Cómo funciona

1. **Al iniciar**, la aplicación consulta `information_schema.tables` para descubrir todas las tablas en el esquema `public`
2. **Genera endpoints dinámicamente** para cada tabla encontrada
3. **Valida las peticiones** verificando que la tabla existe antes de ejecutar consultas
4. **Ejecuta consultas SQL dinámicas** usando JdbcTemplate de Spring

## Limitaciones actuales

- Solo funciona con tablas que tienen una columna `id` como clave primaria
- No soporta operaciones UPDATE (PUT/PATCH)
- No incluye validación de datos de entrada
- No maneja relaciones entre tablas

## Próximas mejoras

- [ ] Soporte para operaciones UPDATE
- [ ] Validación de esquemas
- [ ] Manejo de relaciones
- [ ] Paginación de resultados
- [ ] Filtros y búsquedas
- [ ] Documentación automática con Swagger