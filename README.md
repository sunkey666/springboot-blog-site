# blog-system

这是整理后的前后端分离博客项目，目录已经拆成更常见的结构。

后端默认已切换为 MySQL，前端仍然是 Vue。

## 目录结构

```text
springboot-blog-site
├─ docs      # 架构与接口文档
├─ backend   # Spring Boot API 后端
└─ frontend  # Vue 前端
```

## 启动方式

### 启动后端

先确保本机 MySQL 已启动，并存在一个库名为 `blogdb` 的数据库。

默认连接参数：

- Host: `localhost`
- Port: `3306`
- Database: `blogdb`
- Username: `root`
- Password: `123456`

也可以通过环境变量覆盖：`MYSQL_HOST`、`MYSQL_PORT`、`MYSQL_DATABASE`、`MYSQL_USERNAME`、`MYSQL_PASSWORD`

```bash
cd backend
scripts/start.bat
```

或者：

```bash
cd backend
mvn package
java -jar target/springboot-blog-site-0.0.1-SNAPSHOT.jar
```

后端地址：`http://localhost:8090`

### 启动前端

```bash
cd frontend
npm install
npm run dev
```

前端地址：`http://localhost:5173`

## API

- `GET /api/home`
- `GET /api/posts`
- `GET /api/posts/{id}`
- `POST /api/posts`（需登录）
- `PUT /api/posts/{id}`（需登录，仅作者）
- `DELETE /api/posts/{id}`（需登录，仅作者，移到回收站）
- `GET /api/posts/recycle-bin`（需登录）
- `POST /api/posts/{id}/restore`（需登录，仅作者）
- `DELETE /api/posts/{id}/permanent`（需登录，仅作者）
- `POST /api/auth/register`
- `POST /api/auth/login`
- `GET /api/auth/me`
- `POST /api/auth/logout`

### `POST /api/posts` 请求体示例（需登录）

```json
{
  "title": "前后端分离实践记录",
  "summary": "记录从模板项目到可用产品的改造过程。",
  "content": "第一段内容...\n\n第二段内容...",
  "author": "OpenCode",
  "category": "Spring Boot",
  "coverImage": "https://images.unsplash.com/photo-1499750310107-5fef28a66643?auto=format&fit=crop&w=1200&q=80",
  "visibility": "PUBLIC"
}
```

说明：

- `visibility` 可选值：`PUBLIC`（公开）/ `PRIVATE`（私有）
- `coverImage` 可为空；为空时后端使用默认封面

### `POST /api/auth/register` 请求体示例

```json
{
  "username": "demo_user",
  "password": "12345678",
  "displayName": "演示用户"
}
```

### `POST /api/auth/login` 请求体示例

```json
{
  "username": "demo_user",
  "password": "12345678"
}
```

### `GET /api/auth/me` 响应示例

```json
{
  "id": 1,
  "username": "demo_user",
  "displayName": "演示用户",
  "createdAt": "2026-03-16T14:05:00"
}
```

## 账号与数据隔离

- 用户注册后自动登录（基于 Session Cookie）
- 未登录无法进入发文页、无法调用发文接口
- 发文时可选公开或私有
- 登录后文章数据按规则隔离：可见公开文章 + 自己的私有文章
- 未登录时仅可见公开文章

## 文档

- 架构说明：`docs/architecture.md`
- 接口清单：`docs/api.md`
- 学习地图说明：`docs/learning-map.md`
