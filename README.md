# Oreo Insight - Backend

## Integrantes
1. Luciano Gabriel Rivera Valentín - 202410149  
2. Aaron Adriano Romano Castro - 202410322  
3. Anthony Yair Caypane Ramírez - 202410690  
4. Pablo Mario Rodríguez Poémape - 202410047  
5. José Fabricio Cruz Trejo - 202420083  

## Variables de Entorno
Para ejecutar la aplicación, crea un archivo `.env` en el root del proyecto con las siguientes variables:

```
GITHUB_TOKEN=ghp_XXXXXXXXXXXXXXXXXXXX
GITHUB_MODELS_URL=https://api.github.com/models
MODEL_ID=gpt-5-mini
JWT_SECRET=super_secret_change_this
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
MAIL_USERNAME=your-email@gmail.com
MAIL_PASSWORD=your-app-password
DB_URL=jdbc:postgresql://localhost:5432/oreo_insight
DB_USER=oreo_user
DB_PASS=oreo_pass
```

> Nota: reemplaza `XXXX` y las credenciales por tus datos reales.

## Instrucciones para ejecutar el proyecto

1. Clonar el repositorio:

```
git clone <URL_REPO>
cd <NOMBRE_PROYECTO>
```

2. Configurar las variables de entorno en `.env` (ver sección anterior).  
3. Asegurarse de tener PostgreSQL corriendo y crear la base de datos:

```sql
CREATE DATABASE oreo_insight;
CREATE USER oreo_user WITH PASSWORD 'oreo_pass';
GRANT ALL PRIVILEGES ON DATABASE oreo_insight TO oreo_user;
```

4. Ejecutar la aplicación con Maven o desde IntelliJ:

```
./mvnw spring-boot:run
```

5. La API estará disponible en `http://localhost:8080`.

## Instrucciones para correr el Postman workflow

1. Abrir Postman y cargar el archivo `OreoInsight.postman_collection.json` desde el root del proyecto.  
2. Crear un archivo de entorno en Postman con las mismas variables que `.env`.  
3. Ejecutar la colección para probar los endpoints.

## Explicación de la implementación asíncrona

- Algunos endpoints utilizan procesamiento asíncrono para no bloquear el hilo principal.  
- Se usó `@Async` de Spring Boot para ejecutar tareas de manera paralela, como envío de correos o procesamiento de grandes consultas.  
- Esto permite que el servidor responda rápidamente mientras realiza tareas de fondo.

## Documentación del endpoint premium (Reto)

- **URL:** `/api/premium/analyze`  
- **Método:** `POST`  
- **Body:** JSON con la información de ventas a analizar.  
- **Response:** JSON con resultados agregados de ventas y recomendaciones.  
- Requiere JWT válido en el header `Authorization: Bearer <token>`.

## Tests

- Los tests unitarios están en `SalesAggregationServiceTest.java`.  
- Se utilizan `Mockito` y `AssertJ` para mocking y assertions.  
- Para ejecutar tests:

```
./mvnw test
```

---


