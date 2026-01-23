# GFT Technical Test - Price Service API

API REST para consultar precios aplicables de productos según fecha, producto y marca, implementada con **arquitectura hexagonal**.

## 📋 Tabla de Contenidos

- [Requisitos](#-requisitos)
- [Tecnologías](#-tecnologías)
- [Arquitectura](#-arquitectura)
- [Instalación](#-instalación)
- [Ejecución Local](#-ejecución-local)
- [Ejecución con Docker](#-ejecución-con-docker)
- [Endpoints API](#-endpoints-api)
- [Testing](#-testing)
- [Base de Datos](#-base-de-datos)

---

## 🔧 Requisitos

### Ejecución Local
- **Java 21** o superior
- **Maven 3.9+** (o usar el wrapper incluido `./mvnw`)

### Ejecución con Docker
- **Docker** 20.10+
- **Docker Compose** 2.0+

---

## 🛠 Tecnologías

- **Spring Boot 4.0.1** - Framework principal
- **Java 21** - Lenguaje de programación
- **H2 Database** - Base de datos en memoria
- **Spring Data JPA** - Persistencia
- **SpringDoc OpenAPI** - Documentación Swagger
- **ArchUnit** - Tests de arquitectura
- **JUnit 5** - Testing

---

## 🏗 Arquitectura

Implementación de **Arquitectura Hexagonal (Ports & Adapters)** con **3 capas claramente separadas**:

### Estructura de Paquetes

```
src/main/java/com/gft/candidate/challenge/
│
├── domain/                                    # 🔵 CAPA DE DOMINIO
│   ├── model/
│   │   └── Price.java                         # Entidad de dominio (POJO puro)
│   └── exception/
│       └── BrandNotFoundException.java        # Excepciones de dominio
│
├── application/                               # 🟢 CAPA DE APLICACIÓN
│   ├── port/
│   │   ├── in/
│   │   │   └── GetApplicablePricePort.java    # Puerto de entrada (use case)
│   │   └── out/
│   │       ├── PriceQueryPort.java            # Puerto de salida (repositorio)
│   │       └── BrandValidationPort.java       # Puerto de salida (validación)
│   └── usecases/
│       └── GetApplicablePriceUseCase.java     # Implementación del caso de uso
│
└── infrastructure/                            # 🟡 CAPA DE INFRAESTRUCTURA
    ├── in/
    │   └── rest/
    │       ├── controller/
    │       │   └── PriceController.java       # Adaptador REST (entrada)
    │       │   └── exception/
    │       │       └── GlobalExceptionHandler.java
    │       └── dto/
    │           ├── PriceResponse.java         # DTO de respuesta HTTP
    │           └── ErrorResponse.java         # DTO de error HTTP
    ├── out/
    │   └── persistence/
    │       ├── adapter/
    │       │   ├── PriceQueryAdapter.java     # Adaptador JPA (salida)
    │       │   └── BrandValidationAdapter.java
    │       ├── entity/
    │       │   ├── PriceEntity.java           # Entidad JPA
    │       │   └── BrandEntity.java           # Entidad JPA
    │       └── repository/
    │           ├── PriceJpaRepository.java    # Repositorio Spring Data
    │           └── BrandJpaRepository.java    # Repositorio Spring Data
    └── configuration/
        └── WebConfig.java                     # Configuración Spring MVC
```

### Principios de las 3 Capas

#### 1️⃣ **DOMAIN** (Dominio)
- ✅ Contiene **lógica de negocio pura**
- ✅ Entidades y objetos de valor (POJOs sin anotaciones de framework)
- ✅ Excepciones de dominio
- ❌ **NO depende** de ninguna capa
- ❌ **SIN** anotaciones de Spring, JPA, Jackson, etc.

#### 2️⃣ **APPLICATION** (Aplicación)
- ✅ Define **puertos de entrada** (interfaces de casos de uso)
- ✅ Define **puertos de salida** (interfaces que el dominio necesita)
- ✅ Implementa **casos de uso** (orquestación de dominio)
- ✅ Solo depende de **domain**
- ❌ **NO conoce** detalles de REST, JPA, etc.

#### 3️⃣ **INFRASTRUCTURE** (Infraestructura)
- ✅ **Adaptadores de entrada**: Controllers REST, eventos, mensajería
- ✅ **Adaptadores de salida**: Repositorios JPA, clientes HTTP, etc.
- ✅ Implementa los **puertos** definidos en application
- ✅ Contiene **detalles técnicos**: anotaciones JPA, configuración Spring
- ✅ Depende de **application** y **domain**

### Flujo de Datos

```
HTTP Request
    ↓
[PriceController] (Infrastructure - Adapter IN)
    ↓
[GetApplicablePricePort] (Application - Port IN)
    ↓
[GetApplicablePriceUseCase] (Application - Use Case)
    ↓
[PriceQueryPort] (Application - Port OUT)
    ↓
[PriceQueryAdapter] (Infrastructure - Adapter OUT)
    ↓
[PriceJpaRepository] (Infrastructure - Spring Data)
    ↓
Database (H2)
```

### Validación con ArchUnit

La arquitectura está **validada automáticamente** con ArchUnit en cada build:

- ✅ Domain no depende de ninguna capa
- ✅ Application solo depende de domain
- ✅ Infrastructure depende de application y domain
- ✅ Ports (interfaces) están en application
- ✅ Adapters (implementaciones) están en infrastructure
- ✅ Domain no tiene anotaciones de frameworks

Ejecutar tests de arquitectura:
```bash
./mvnw test -Dtest=ArchitectureTest
```

---

## 💾 Instalación

### 1. Clonar el repositorio
```bash
git clone <repository-url>
cd "GFT Technical Test"
```

### 2. Compilar el proyecto
```bash
./mvnw clean install
```

---

## 🚀 Ejecución Local

### Opción 1: Con Maven Wrapper (Recomendado)
```bash
./mvnw spring-boot:run
```

### Opción 2: Con Maven instalado
```bash
mvn spring-boot:run
```

### Opción 3: Ejecutar el JAR
```bash
./mvnw clean package
java -jar target/technical-test-0.0.1-SNAPSHOT.jar
```

### Verificar que está funcionando
La aplicación estará disponible en: **http://localhost:8080**

```bash
# Health check
curl http://localhost:8080/actuator/health
```

---

## 🐳 Ejecución con Docker

### Opción 1: Docker Compose (Recomendado)

```bash
# Construir y ejecutar
docker-compose up --build

# Ejecutar en segundo plano
docker-compose up -d

# Ver logs
docker-compose logs -f

# Detener
docker-compose down
```

### Opción 2: Docker manual

```bash
# Construir imagen
docker build -t gft-technical-test:latest .

# Ejecutar contenedor
docker run -p 8080:8080 --name gft-app gft-technical-test:latest

# Detener y eliminar
docker stop gft-app && docker rm gft-app
```

### Verificar contenedor funcionando
```bash
docker ps
curl http://localhost:8080/actuator/health
```

---

## 📡 Endpoints API

### 1. Consultar Precio Aplicable

**Endpoint:** `GET /prices`

**Parámetros:**
- `date` (requerido): Fecha de aplicación en formato ISO `yyyy-MM-dd'T'HH:mm:ss`
- `productId` (requerido): Identificador del producto
- `brandId` (requerido): Identificador de la marca (1 = ZARA)

**Ejemplo de petición:**
```bash
curl "http://localhost:8080/prices?date=2020-06-14T10:00:00&productId=35455&brandId=1"
```

**Respuesta exitosa (200 OK):**
```json
{
  "productId": 35455,
  "brandId": 1,
  "priceList": 1,
  "startDate": "2020-06-14T00:00:00",
  "endDate": "2020-12-31T23:59:59",
  "price": 35.50,
  "curr": "EUR"
}
```

**Respuesta sin datos (404 Not Found):**
```json
{
  "message": "No applicable price found",
  "timestamp": "2024-01-18T10:30:00",
  "status": 404,
  "path": "/prices"
}
```

### 2. Casos de Prueba del Enunciado

```bash
# Test 1: 14/06/2020 10:00 - Precio: 35.50 (tarifa 1)
curl "http://localhost:8080/prices?date=2020-06-14T10:00:00&productId=35455&brandId=1"

# Test 2: 14/06/2020 16:00 - Precio: 25.45 (tarifa 2)
curl "http://localhost:8080/prices?date=2020-06-14T16:00:00&productId=35455&brandId=1"

# Test 3: 14/06/2020 21:00 - Precio: 35.50 (tarifa 1)
curl "http://localhost:8080/prices?date=2020-06-14T21:00:00&productId=35455&brandId=1"

# Test 4: 15/06/2020 10:00 - Precio: 30.50 (tarifa 3)
curl "http://localhost:8080/prices?date=2020-06-15T10:00:00&productId=35455&brandId=1"

# Test 5: 16/06/2020 21:00 - Precio: 38.95 (tarifa 4)
curl "http://localhost:8080/prices?date=2020-06-16T21:00:00&productId=35455&brandId=1"
```

---

## 📚 Documentación Swagger

Acceder a la interfaz Swagger UI:
- **URL**: http://localhost:8080/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8080/v3/api-docs

---

## 🧪 Testing

### Ejecutar todos los tests
```bash
./mvnw test
```

### Ejecutar tests específicos

```bash
# Solo tests de integración
./mvnw test -Dtest=PriceEndpointIT

# Solo tests de arquitectura (ArchUnit)
./mvnw test -Dtest=ArchitectureTest

# Solo tests unitarios
./mvnw test -Dtest=*ServiceTest

# Solo tests web slice
./mvnw test -Dtest=PriceControllerSliceTest
```

### Tests E2E con Postman/Newman

El proyecto incluye una colección Postman con casos E2E completos del endpoint `GET /prices`.

#### Archivos incluidos
- `postman/gft-price-service-e2e.postman_collection.json` - Colección de tests E2E
- `postman/local.postman_environment.json` - Variables de entorno para ejecución local

#### Ejecutar tests E2E en local

**1. Arrancar la API** (en puerto 8080):
```bash
# Opción 1: Con Maven
./mvnw spring-boot:run

# Opción 2: Con Docker Compose
docker-compose up --build
```

**2. Ejecutar la colección con Newman**:
```bash
# Instalar Newman (solo primera vez)
npm install -g newman

# Ejecutar tests E2E
newman run postman/gft-price-service-e2e.postman_collection.json -e postman/local.postman_environment.json
```

#### Casuísticas E2E cubiertas

**Casos exitosos (200 OK):**
1. ✅ `14/06/2020 10:00` → Precio: 35.50 (tarifa 1)
2. ✅ `14/06/2020 16:00` → Precio: 25.45 (tarifa 2)
3. ✅ `14/06/2020 21:00` → Precio: 35.50 (tarifa 1)
4. ✅ `15/06/2020 10:00` → Precio: 30.50 (tarifa 3)
5. ✅ `16/06/2020 21:00` → Precio: 38.95 (tarifa 4)

**Casos de error:**
- ✅ `400 Bad Request` - Parámetros faltantes o inválidos
- ✅ `404 Not Found` - Brand no existente
- ✅ `404 Not Found` - Sin precio aplicable para la fecha

#### Importar en Postman UI

También puedes importar la colección en Postman Desktop:
1. Abrir Postman
2. `File` → `Import`
3. Seleccionar `postman/gft-price-service-e2e.postman_collection.json`
4. Importar también `postman/local.postman_environment.json`
5. Seleccionar el environment "Local"
6. Ejecutar la colección

### Cobertura de Tests

El proyecto incluye:
- ✅ **12 tests de integración** - 5 casos del enunciado + 7 tests de errores (404, 400) con MockMvc
- ✅ **10 tests de arquitectura** - Validan arquitectura hexagonal con ArchUnit
- ✅ **3 tests web slice** - Tests del controlador con MockMvc standalone
- ✅ **6 tests unitarios del servicio** - Lógica de negocio + validación de brands
- ✅ **5 tests unitarios del modelo** - Validaciones del dominio
- ✅ **2 tests del exception handler** - Manejo de errores
- ✅ **1 test del puerto (UseCase)** - Validación de interfaz
- ✅ **12 tests E2E (Postman/Newman)** - Casos funcionales completos sobre el endpoint real

**Total: ~51 tests** (39 JUnit + 12 E2E)


---

## 💾 Base de Datos

### H2 Console (solo en desarrollo)

- **URL**: http://localhost:8080/h2-console
- **JDBC URL**: `jdbc:h2:mem:testdb`
- **Usuario**: `sa`
- **Password**: _(vacío)_

### Modelo de Datos

#### Tabla BRANDS
```sql
CREATE TABLE brands (
    id BIGINT PRIMARY KEY,
    name VARCHAR(100) NOT NULL
);
```

#### Tabla PRICES
```sql
CREATE TABLE prices (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    brand_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    price_list INTEGER NOT NULL,
    start_date TIMESTAMP NOT NULL,
    end_date TIMESTAMP NOT NULL,
    priority INTEGER NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    curr VARCHAR(3) NOT NULL,
    CONSTRAINT fk_price_brand FOREIGN KEY (brand_id) REFERENCES brands(id)
);
```

### Datos Precargados

- **Brand**: ZARA (ID: 1)
- **Producto**: 35455
- **4 tarifas** con diferentes rangos de fechas y prioridades

---

## 📊 Actuator Endpoints

Spring Boot Actuator expone endpoints de monitorización:

```bash
# Health check
curl http://localhost:8080/actuator/health

# Info de la aplicación
curl http://localhost:8080/actuator/info

# Métricas
curl http://localhost:8080/actuator/metrics
```

---

## 🏛 Decisiones de Arquitectura

### 1. Arquitectura Hexagonal
- **Dominio aislado** de frameworks y tecnologías
- **Puertos (interfaces)** definen contratos
- **Adaptadores** implementan los puertos
- **DTOs** para transferir datos entre capas

### 2. Separación de Responsabilidades
- **PriceController**: Adaptador de entrada (web)
- **PriceService**: Lógica de negocio (seleccionar precio con mayor prioridad)
- **PriceQueryAdapter**: Adaptador de salida (persistencia)
- **PriceDto**: DTO que viaja entre puerto y adaptador

### 3. Inversión de Dependencias
- Los adaptadores dependen de los puertos
- El dominio NO depende de adaptadores
- Validado con ArchUnit

### 4. Base de Datos
- **H2 en memoria** para desarrollo y tests
- **JPA/Hibernate** para persistencia
- **Relación FK** entre PRICES y BRANDS (integridad referencial)

---

## 📝 Notas Adicionales

### Puerto de la aplicación
Por defecto: **8080**

Para cambiar el puerto:
```bash
# Opción 1: Variable de entorno
export SERVER_PORT=9090
./mvnw spring-boot:run

# Opción 2: Argumento
./mvnw spring-boot:run -Dspring-boot.run.arguments=--server.port=9090

# Opción 3: En application.properties
server.port=9090
```

### Perfiles de Spring
```bash
# Activar perfil específico
./mvnw spring-boot:run -Dspring-boot.run.profiles=prod
```

---

## 👤 Autor

Proyecto realizado como parte del proceso de selección técnica de GFT.

---

## 📄 Licencia

Este proyecto es parte de una prueba técnica.
