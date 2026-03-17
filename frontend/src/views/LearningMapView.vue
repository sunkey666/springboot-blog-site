<template>
  <main class="container">
    <section class="card">
      <p class="eyebrow">Code Walkthrough</p>
      <h1>发文章功能：代码级链路讲解</h1>
      <p class="lead">这页不只展示流程名，而是直接告诉你每一步对应的真实方法、输入输出对象和关键代码实现。</p>
    </section>

    <section class="card walkthrough-card">
      <div class="section-head">
        <div>
          <p class="eyebrow">Feature</p>
          <h2>POST /api/posts</h2>
        </div>
      </div>

      <article class="walk-step" v-for="(step, index) in steps" :key="step.title">
        <div class="walk-step-head">
          <span class="step-index">{{ index + 1 }}</span>
          <div>
            <h3>{{ step.title }}</h3>
            <p>{{ step.explain }}</p>
          </div>
        </div>

        <div class="step-meta-grid">
          <div>
            <span class="muted-label">文件路径</span>
            <code class="path-code">{{ step.path }}</code>
          </div>
          <div>
            <span class="muted-label">方法签名</span>
            <code class="path-code">{{ step.signature }}</code>
          </div>
          <div>
            <span class="muted-label">输入</span>
            <p>{{ step.input }}</p>
          </div>
          <div>
            <span class="muted-label">输出</span>
            <p>{{ step.output }}</p>
          </div>
        </div>

        <pre class="code-snippet"><code>{{ step.snippet }}</code></pre>
      </article>
    </section>

    <section class="card walkthrough-card">
      <p class="eyebrow">Data Objects</p>
      <h2>发文章涉及的核心数据对象</h2>
      <div class="object-grid">
        <article class="card-lite object-item">
          <h3>PostRequest</h3>
          <p>前端传入的请求体模型，包含标题、摘要、正文、可见性等字段。</p>
          <code class="path-code">backend/src/main/java/com/example/blog/api/PostRequest.java</code>
        </article>
        <article class="card-lite object-item">
          <h3>Post</h3>
          <p>JPA 实体，最终映射到 MySQL 的 posts 表并持久化。</p>
          <code class="path-code">backend/src/main/java/com/example/blog/model/Post.java</code>
        </article>
        <article class="card-lite object-item">
          <h3>PostResponse</h3>
          <p>接口返回给前端的响应模型，用于页面渲染和跳转。</p>
          <code class="path-code">backend/src/main/java/com/example/blog/api/PostResponse.java</code>
        </article>
      </div>
    </section>

    <section class="card walkthrough-card">
      <div class="section-head">
        <div>
          <p class="eyebrow">Visibility Flow</p>
          <h2>查看公开文章（未登录）链路</h2>
        </div>
      </div>

      <article class="walk-step" v-for="(step, index) in publicReadSteps" :key="step.title">
        <div class="walk-step-head">
          <span class="step-index">{{ index + 1 }}</span>
          <div>
            <h3>{{ step.title }}</h3>
            <p>{{ step.explain }}</p>
          </div>
        </div>

        <div class="step-meta-grid">
          <div>
            <span class="muted-label">文件路径</span>
            <code class="path-code">{{ step.path }}</code>
          </div>
          <div>
            <span class="muted-label">方法签名</span>
            <code class="path-code">{{ step.signature }}</code>
          </div>
        </div>

        <pre class="code-snippet"><code>{{ step.snippet }}</code></pre>
      </article>
    </section>

    <section class="card walkthrough-card">
      <div class="section-head">
        <div>
          <p class="eyebrow">Visibility Flow</p>
          <h2>查看私有文章（仅本人）链路</h2>
        </div>
      </div>

      <article class="walk-step" v-for="(step, index) in privateReadSteps" :key="step.title">
        <div class="walk-step-head">
          <span class="step-index">{{ index + 1 }}</span>
          <div>
            <h3>{{ step.title }}</h3>
            <p>{{ step.explain }}</p>
          </div>
        </div>

        <div class="step-meta-grid">
          <div>
            <span class="muted-label">文件路径</span>
            <code class="path-code">{{ step.path }}</code>
          </div>
          <div>
            <span class="muted-label">方法签名</span>
            <code class="path-code">{{ step.signature }}</code>
          </div>
        </div>

        <pre class="code-snippet"><code>{{ step.snippet }}</code></pre>
      </article>
    </section>
  </main>
</template>

<script setup>
const steps = [
  {
    title: "前端页面收集表单并提交",
    explain: "用户点击发布后，页面把表单内容组装为 JSON，然后调用 API 层。",
    path: "frontend/src/views/CreateView.vue",
    signature: "async function submitForm()",
    input: "页面表单状态 form",
    output: "调用 createPost(payload)",
    snippet: `const saved = await createPost({ ...form });\nsubmitMessage.value = "发布成功，正在跳转详情页...";\nrouter.push(\`/posts/\${saved.id}\`);`
  },
  {
    title: "前端 API 封装发送 HTTP 请求",
    explain: "createPost 统一封装请求地址、方法和 JSON 体，并携带 Cookie 会话。",
    path: "frontend/src/api.js",
    signature: "export function createPost(payload)",
    input: "payload(JSON)",
    output: "POST /api/posts 响应数据",
    snippet: `return request("/posts", {\n  method: "POST",\n  body: JSON.stringify(payload)\n});`
  },
  {
    title: "后端 Controller 接口入口",
    explain: "控制器接收请求体，并先校验当前会话是否已登录。",
    path: "backend/src/main/java/com/example/blog/api/PostApiController.java",
    signature: "public PostResponse create(PostRequest request, HttpSession session)",
    input: "PostRequest + Session",
    output: "PostResponse",
    snippet: `Long userId = sessionUserSupport.requiredUserId(session);\nreturn toResponse(postService.createPost(request, userId));`
  },
  {
    title: "Service 执行业务规则",
    explain: "把请求对象转成实体对象，补齐 ownerId、visibility、默认封面并保存。",
    path: "backend/src/main/java/com/example/blog/service/PostService.java",
    signature: "public Post createPost(PostRequest request, Long ownerId)",
    input: "PostRequest + ownerId",
    output: "已保存 Post 实体",
    snippet: `post.setTitle(request.getTitle().trim());\npost.setOwnerId(ownerId);\npost.setVisibility(resolveVisibility(request.getVisibility()));\nreturn postRepository.save(post);`
  },
  {
    title: "Repository 持久化到数据库",
    explain: "调用 JpaRepository.save，由 Hibernate 生成 SQL 并写入 MySQL。",
    path: "backend/src/main/java/com/example/blog/repository/PostRepository.java",
    signature: "extends JpaRepository<Post, Long>",
    input: "Post 实体",
    output: "数据库 posts 表新增记录",
    snippet: `public interface PostRepository extends JpaRepository<Post, Long> {\n  // save() 来自 JpaRepository\n}`
  },
  {
    title: "Controller 组装响应返回前端",
    explain: "把 Post 实体转换成 PostResponse，返回给前端用于页面跳转和展示。",
    path: "backend/src/main/java/com/example/blog/api/PostApiController.java",
    signature: "private PostResponse toResponse(Post post)",
    input: "Post",
    output: "PostResponse(JSON)",
    snippet: `return new PostResponse(\n  post.getId(), post.getTitle(), post.getSummary(),\n  post.getContent(), post.getAuthor(), post.getCategory(),\n  post.getPublishedAt(), post.getCoverImage(), post.getVisibility(),\n  post.getOwnerId(), post.getDeleted(), post.getDeletedAt()\n);`
  }
];

const publicReadSteps = [
  {
    title: "首页请求 /api/home",
    explain: "未登录时首页也会请求文章数据。",
    path: "frontend/src/views/HomeView.vue",
    signature: "async function loadHome()",
    snippet: `const data = await fetchHome();\nhome.posts = data.posts;`
  },
  {
    title: "Controller 读取会话用户",
    explain: "未登录时 currentUserIdOrNull 返回 null。",
    path: "backend/src/main/java/com/example/blog/api/PostApiController.java",
    signature: "public HomeResponse home(HttpSession session)",
    snippet: `Long userId = sessionUserSupport.currentUserIdOrNull(session);\nList<PostResponse> posts = postService.findVisiblePosts(userId)...`
  },
  {
    title: "Service 分支到公开查询",
    explain: "userId 为 null 时只走公开文章查询。",
    path: "backend/src/main/java/com/example/blog/service/PostService.java",
    signature: "public List<Post> findVisiblePosts(Long userId)",
    snippet: `if (userId == null) {\n  return postRepository.findPublicVisiblePosts();\n}`
  },
  {
    title: "Repository 过滤公开文章",
    explain: "只返回 PUBLIC 或旧数据兼容项，且排除回收站。",
    path: "backend/src/main/java/com/example/blog/repository/PostRepository.java",
    signature: "List<Post> findPublicVisiblePosts()",
    snippet: `where (p.visibility = 'PUBLIC' or p.visibility is null or p.ownerId is null)\n  and (p.deleted = false or p.deleted is null)`
  }
];

const privateReadSteps = [
  {
    title: "登录后请求文章详情",
    explain: "前端访问 /posts/{id}，请求 GET /api/posts/{id}。",
    path: "frontend/src/views/PostView.vue",
    signature: "async function loadPost()",
    snippet: `const data = await fetchPost(route.params.id);\nObject.assign(post, data);`
  },
  {
    title: "Controller 带上当前用户",
    explain: "接口拿到 session userId 后交给业务层判断可见性。",
    path: "backend/src/main/java/com/example/blog/api/PostApiController.java",
    signature: "public PostResponse detail(Long id, HttpSession session)",
    snippet: `Long userId = sessionUserSupport.currentUserIdOrNull(session);\nreturn toResponse(postService.findVisiblePost(id, userId));`
  },
  {
    title: "Service 权限判定",
    explain: "私有文章仅 ownerId 与当前用户一致才允许查看。",
    path: "backend/src/main/java/com/example/blog/service/PostService.java",
    signature: "public Post findVisiblePost(Long id, Long userId)",
    snippet: `if (canView(post, userId)) return post;\nthrow new UnauthorizedException("无权访问该文章");`
  },
  {
    title: "canView 私有规则",
    explain: "visibility=PRIVATE 且 ownerId!=当前用户时拒绝访问。",
    path: "backend/src/main/java/com/example/blog/service/PostService.java",
    signature: "private boolean canView(Post post, Long userId)",
    snippet: `if (visibility == null || "PUBLIC".equalsIgnoreCase(visibility)) return true;\nreturn userId != null && post.getOwnerId().equals(userId);`
  }
];
</script>
