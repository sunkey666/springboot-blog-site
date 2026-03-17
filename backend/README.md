# Backend

这是 Spring Boot API 后端，默认使用 MySQL。

## 数据库准备

先确保本机 MySQL 已启动，并创建数据库：

```sql
CREATE DATABASE blogdb DEFAULT CHARACTER SET utf8mb4;
```

默认配置：

- Host: `localhost`
- Port: `3306`
- Database: `blogdb`
- Username: `root`
- Password: `123456`

也可以通过环境变量覆盖：

- `MYSQL_HOST`
- `MYSQL_PORT`
- `MYSQL_DATABASE`
- `MYSQL_USERNAME`
- `MYSQL_PASSWORD`

## 启动

```bash
scripts/start.bat
```

或：

```bash
mvn package
java -jar target/springboot-blog-site-0.0.1-SNAPSHOT.jar
```

默认端口：`8090`
