## Executar localmente

Requisitos:

- Java 21
- Docker Desktop

```powershell
docker compose up -d postgres
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
$env:POSTGRES_DB = "restaurant_db"
$env:POSTGRES_USER = "restaurant_user"
$env:POSTGRES_PASSWORD = "tc_dev_password"
.\mvnw.cmd spring-boot:run
```