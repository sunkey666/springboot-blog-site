# Frontend

这是独立的 Vue 前端项目，和 Spring Boot 后端分开运行。

## 启动方式

```bash
npm install
npm run dev
```

默认访问地址：`http://localhost:5173`

页面路由：

- `/`
- `/posts/:id`
- `/new`
- `/posts/:id/edit`
- `/recycle-bin`
- `/learning-map`

## 依赖的后端接口

- `GET /api/home`
- `GET /api/posts`
- `GET /api/posts/{id}`
- `POST /api/posts`
- `PUT /api/posts/{id}`
- `DELETE /api/posts/{id}`
- `GET /api/posts/recycle-bin`
- `POST /api/posts/{id}/restore`
- `DELETE /api/posts/{id}/permanent`
- `POST /api/auth/register`
- `POST /api/auth/login`
- `GET /api/auth/me`
- `POST /api/auth/logout`

启动前请先确保后端 Spring Boot 服务运行在 `http://localhost:8090`。
