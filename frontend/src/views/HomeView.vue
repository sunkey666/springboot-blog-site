<template>
  <main class="container">
    <section class="hero card">
      <div>
        <p class="eyebrow">云栖博客</p>
        <h1>个人知识博客</h1>
        <p class="lead">支持账号登录、公开与私有文章管理，既能对外分享内容，也能保留仅自己可见的工作记录与草稿。</p>
      </div>
      <div class="hero-side">
        <div>
          <span class="muted-label">文章总数</span>
          <strong>{{ home.postCount }}</strong>
        </div>
        <div>
          <span class="muted-label">当前模式</span>
          <strong>Vue + API</strong>
        </div>
      </div>
    </section>

    <section v-if="home.featuredPost" class="featured-area">
      <div class="section-head">
        <div>
          <p class="eyebrow">Featured</p>
          <h2>主推文章</h2>
        </div>
      </div>

      <article class="featured-card card">
        <img class="featured-image" :src="home.featuredPost.coverImage" :alt="home.featuredPost.title" />
        <div class="featured-content">
          <p class="meta">{{ home.featuredPost.category }} / {{ home.featuredPost.author }}</p>
          <h3>{{ home.featuredPost.title }}</h3>
          <p>{{ home.featuredPost.summary }}</p>
          <RouterLink class="primary-button" :to="`/posts/${home.featuredPost.id}`">阅读全文</RouterLink>
        </div>
      </article>
    </section>

    <section v-if="loading" class="status-box card">
      <h3>正在加载文章...</h3>
    </section>

    <section v-else-if="error" class="status-box card">
      <h3>加载失败</h3>
      <p>{{ error }}</p>
    </section>

    <section v-else>
      <div class="section-head">
        <div>
          <p class="eyebrow">Latest Posts</p>
          <h2>最新文章</h2>
        </div>
        <p class="section-meta">共 {{ filteredPosts.length }} 篇文章</p>
      </div>

      <div class="post-grid">
        <article v-for="post in filteredPosts" :key="post.id" class="post-card card-lite">
          <RouterLink class="post-link" :to="`/posts/${post.id}`">
            <img class="post-image" :src="post.coverImage" :alt="post.title" />
            <div class="post-body">
              <p class="meta">{{ post.category }} / {{ post.publishedAt }}</p>
              <h3>{{ post.title }}</h3>
              <p>{{ post.summary }}</p>
            </div>
          </RouterLink>
        </article>
      </div>

      <div v-if="!filteredPosts.length" class="empty-box card">
        <h3>没有找到相关文章</h3>
        <p>试试别的关键词，或者去发布一篇新文章。</p>
      </div>
    </section>
  </main>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from "vue";
import { RouterLink, useRoute } from "vue-router";
import { fetchHome } from "../api.js";
import { authVersion } from "../auth-state.js";

const route = useRoute();
const home = reactive({ postCount: 0, featuredPost: null, posts: [] });
const loading = ref(true);
const error = ref("");

const filteredPosts = computed(() => {
  const term = typeof route.query.q === "string" ? route.query.q.trim().toLowerCase() : "";
  if (!term) {
    return home.posts;
  }
  return home.posts.filter((post) => {
    const source = `${post.title} ${post.summary} ${post.category} ${post.author}`.toLowerCase();
    return source.includes(term);
  });
});

async function loadHome() {
  loading.value = true;
  error.value = "";
  try {
    const data = await fetchHome();
    home.postCount = data.postCount;
    home.featuredPost = data.featuredPost;
    home.posts = data.posts;
  } catch (err) {
    error.value = err.message || "后端服务未启动";
  } finally {
    loading.value = false;
  }
}

onMounted(async () => {
  await loadHome();
});

watch(authVersion, async () => {
  await loadHome();
});
</script>
