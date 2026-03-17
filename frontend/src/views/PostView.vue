<template>
  <div>
    <div class="progress-bar" :style="{ width: `${progress}%` }"></div>

    <main class="container">
      <section v-if="loading" class="status-box card">
        <h3>正在加载文章...</h3>
      </section>

      <section v-else-if="error" class="status-box card">
        <h3>文章加载失败</h3>
        <p>{{ error }}</p>
      </section>

      <article v-else class="article-card card">
        <p class="eyebrow">{{ post.category }}</p>
        <h1>{{ post.title }}</h1>
        <div v-if="canManage" class="article-actions">
          <RouterLink class="secondary-button" :to="`/posts/${post.id}/edit`">编辑文章</RouterLink>
          <button class="danger-button" type="button" @click="handleDelete">移到回收站</button>
        </div>
        <div class="article-meta-grid">
          <div>
            <span class="muted-label">作者</span>
            <strong>{{ post.author }}</strong>
          </div>
          <div>
            <span class="muted-label">发布日期</span>
            <strong>{{ post.publishedAt }}</strong>
          </div>
        </div>
        <p class="lead">{{ post.summary }}</p>
        <img class="article-image" :src="post.coverImage" :alt="post.title" />
        <div class="article-content">
          <p v-for="(paragraph, index) in paragraphs" :key="index">{{ paragraph }}</p>
        </div>
      </article>
    </main>

    <button class="floating-button" :class="{ 'is-visible': showTop }" type="button" @click="scrollToTop">
      Top
    </button>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, reactive, ref, watch } from "vue";
import { RouterLink, useRoute, useRouter } from "vue-router";
import { fetchCurrentUser, fetchPost, movePostToRecycleBin } from "../api.js";

const route = useRoute();
const router = useRouter();
const post = reactive({ id: null, title: "", category: "", author: "", publishedAt: "", summary: "", coverImage: "", content: "", ownerId: null });
const loading = ref(true);
const error = ref("");
const progress = ref(0);
const showTop = ref(false);
const currentUser = ref(null);

const paragraphs = computed(() => post.content.split(/\n\n+/).filter(Boolean));
const canManage = computed(() => currentUser.value && post.ownerId === currentUser.value.id);

function syncScroll() {
  const top = window.scrollY || document.documentElement.scrollTop;
  const height = document.documentElement.scrollHeight - window.innerHeight;
  progress.value = height > 0 ? (top / height) * 100 : 0;
  showTop.value = top > 360;
}

function scrollToTop() {
  window.scrollTo({ top: 0, behavior: "smooth" });
}

async function loadPost() {
  loading.value = true;
  error.value = "";
  try {
    const data = await fetchPost(route.params.id);
    Object.assign(post, data);
    document.title = `${data.title} - 云栖博客`;
  } catch (err) {
    error.value = err.message || "文章不存在";
  } finally {
    loading.value = false;
  }
}

async function loadCurrentUser() {
  try {
    currentUser.value = await fetchCurrentUser();
  } catch {
    currentUser.value = null;
  }
}

async function handleDelete() {
  const confirmed = window.confirm("确认将该文章移到回收站吗？");
  if (!confirmed) {
    return;
  }
  await movePostToRecycleBin(post.id);
  await router.push("/");
}

watch(() => route.params.id, loadPost);

onMounted(() => {
  loadCurrentUser();
  loadPost();
  window.addEventListener("scroll", syncScroll, { passive: true });
  syncScroll();
});

onBeforeUnmount(() => {
  window.removeEventListener("scroll", syncScroll);
});
</script>
