# API Quick List

Base: `http://localhost:8090/api`

## Auth

- `POST /auth/register`
- `POST /auth/login`
- `GET /auth/me`
- `POST /auth/logout`

## Posts

- `GET /home`
- `GET /posts`
- `GET /posts/{id}`
- `POST /posts` (login required)
- `PUT /posts/{id}` (login + owner required)
- `DELETE /posts/{id}` (login + owner required, move to recycle bin)
- `GET /posts/recycle-bin` (login required)
- `POST /posts/{id}/restore` (login + owner required)
- `DELETE /posts/{id}/permanent` (login + owner required)

## Post body example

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
