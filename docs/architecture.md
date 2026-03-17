# Architecture

## Overview

- `frontend`: Vue 3 + Vite + Vue Router
- `backend`: Spring Boot + Spring Data JPA + MySQL
- Auth mode: Session + Cookie
- Data visibility: `PUBLIC` / `PRIVATE` + `ownerId`

## Backend Layers

- `api`: REST entry, request/response models, exception handlers
- `service`: business rules (auth, visibility, recycle bin)
- `repository`: JPA data access
- `model`: entity models (`Post`, `UserAccount`)

## Core Flows

- Register/Login: `AuthApiController -> AuthService -> UserAccountRepository`
- Create post: `PostApiController -> PostService -> PostRepository`
- Read visibility: service checks session user and `visibility/ownerId`
- Recycle bin: soft delete (`deleted`, `deletedAt`), restore, permanent delete
