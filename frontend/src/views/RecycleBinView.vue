<template>
  <main class="container">
    <section class="section-head">
      <div>
        <p class="eyebrow">Recycle Bin</p>
        <h2>回收站</h2>
      </div>
      <p class="section-meta">共 {{ posts.length }} 篇</p>
    </section>

    <section v-if="loading" class="status-box card">
      <h3>正在加载回收站...</h3>
    </section>

    <section v-else-if="error" class="status-box card">
      <h3>加载失败</h3>
      <p>{{ error }}</p>
    </section>

    <section v-else>
      <div v-if="!posts.length" class="empty-box card">
        <h3>回收站是空的</h3>
        <p>你删除的文章会先进入这里，可以恢复或彻底删除。</p>
      </div>

      <div class="post-grid" v-else>
        <article v-for="post in posts" :key="post.id" class="post-card card-lite">
          <img class="post-image" :src="post.coverImage" :alt="post.title" />
          <div class="post-body">
            <p class="meta">{{ post.category }} / 删除于 {{ formatDate(post.deletedAt) }}</p>
            <h3>{{ post.title }}</h3>
            <p>{{ post.summary }}</p>
            <div class="card-actions">
              <button class="secondary-button" type="button" @click="handleRestore(post.id)">恢复</button>
              <button class="danger-button" type="button" @click="handlePermanentDelete(post.id)">彻底删除</button>
            </div>
          </div>
        </article>
      </div>
    </section>
  </main>
</template>

<script setup>
import { onMounted, ref } from "vue";
import { fetchRecycleBinPosts, permanentDeletePost, restorePost } from "../api.js";

const posts = ref([]);
const loading = ref(true);
const error = ref("");

function formatDate(value) {
  if (!value) {
    return "-";
  }
  return value.replace("T", " ").slice(0, 16);
}

async function loadRecycleBin() {
  loading.value = true;
  error.value = "";
  try {
    posts.value = await fetchRecycleBinPosts();
  } catch (err) {
    error.value = err.message || "加载失败";
  } finally {
    loading.value = false;
  }
}

async function handleRestore(id) {
  await restorePost(id);
  await loadRecycleBin();
}

async function handlePermanentDelete(id) {
  const confirmed = window.confirm("彻底删除后将无法恢复，确定继续吗？");
  if (!confirmed) {
    return;
  }
  await permanentDeletePost(id);
  await loadRecycleBin();
}

onMounted(async () => {
  await loadRecycleBin();
});
</script>
