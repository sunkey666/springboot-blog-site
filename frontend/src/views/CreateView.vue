<template>
  <main class="container editor-layout">
    <section class="editor-intro card">
      <p class="eyebrow">Author Workspace</p>
      <h1>在这里创建你的文章，并决定内容是公开发布还是仅自己可见。</h1>
      <p class="lead">发布请求会携带当前登录身份写入数据库，系统会自动应用可见性规则，确保不同账号的数据访问边界清晰可靠。</p>
      <div class="tip-list">
        <div>
          <span class="muted-label">Request</span>
          <p>{{ isEditMode ? 'PUT /api/posts/{id}' : 'POST /api/posts' }}</p>
        </div>
        <div>
          <span class="muted-label">Content-Type</span>
          <p>application/json</p>
        </div>
      </div>
    </section>

    <section class="card">
      <div class="section-head">
        <div>
          <p class="eyebrow">Compose</p>
          <h2>{{ isEditMode ? '编辑文章' : '发布新文章' }}</h2>
        </div>
      </div>

      <form class="post-form" @submit.prevent="submitForm">
        <p v-if="loading" class="field-meta">正在加载文章内容...</p>
        <label>
          <span class="field-label">标题</span>
          <input v-model="form.title" type="text" placeholder="例如：前后端分离博客改造记录" />
          <small class="field-error">{{ errors.title }}</small>
        </label>

        <label>
          <span class="field-label">摘要</span>
          <textarea v-model="form.summary" rows="3" placeholder="概括文章主旨"></textarea>
          <small class="field-meta">{{ form.summary.length }} / 240</small>
          <small class="field-error">{{ errors.summary }}</small>
        </label>

        <div class="field-row">
          <label>
            <span class="field-label">作者</span>
            <input v-model="form.author" type="text" placeholder="你的名字" />
            <small class="field-error">{{ errors.author }}</small>
          </label>

          <label>
            <span class="field-label">分类</span>
            <input v-model="form.category" type="text" placeholder="Spring Boot / Java / 前端" />
            <small class="field-error">{{ errors.category }}</small>
          </label>
        </div>

        <label>
          <span class="field-label">封面图链接</span>
          <input v-model="form.coverImage" type="text" placeholder="可选，不填使用默认封面" />
          <small class="field-error">{{ errors.coverImage }}</small>
        </label>

        <label>
          <span class="field-label">可见范围</span>
          <div class="visibility-group">
            <label class="visibility-option">
              <input v-model="form.visibility" type="radio" value="PUBLIC" />
              <span>公开（所有人可见）</span>
            </label>
            <label class="visibility-option">
              <input v-model="form.visibility" type="radio" value="PRIVATE" />
              <span>私有（仅自己可见）</span>
            </label>
          </div>
          <small class="field-error">{{ errors.visibility }}</small>
        </label>

        <div class="preview-box">
          <img :src="previewImage" alt="封面预览" @error="useDefaultPreview" />
          <div>
            <span class="muted-label">Live Preview</span>
            <p>这里会实时展示封面链接对应的预览效果。</p>
          </div>
        </div>

        <label>
          <span class="field-label">正文</span>
          <textarea v-model="form.content" rows="12" placeholder="支持空行分段"></textarea>
          <small class="field-meta">预计阅读 {{ readingMinutes }} 分钟</small>
          <small class="field-error">{{ errors.content }}</small>
        </label>

        <div class="form-actions">
          <button class="primary-button" type="submit" :disabled="loading">{{ isEditMode ? '保存修改' : '发布文章' }}</button>
          <RouterLink class="secondary-button" to="/">返回首页</RouterLink>
        </div>

        <p class="submit-message" :class="{ 'is-success': submitSuccess }">{{ submitMessage }}</p>
      </form>
    </section>
  </main>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from "vue";
import { RouterLink, useRoute, useRouter } from "vue-router";
import { createPost, fetchPost, updatePost } from "../api.js";

const router = useRouter();
const route = useRoute();
const defaultCover = "https://images.unsplash.com/photo-1499750310107-5fef28a66643?auto=format&fit=crop&w=1200&q=80";
const fallbackPreview = ref(defaultCover);
const submitMessage = ref("");
const submitSuccess = ref(false);
const loading = ref(false);

const isEditMode = computed(() => Boolean(route.params.id));

const form = reactive({
  title: "",
  summary: "",
  author: "",
  category: "",
  coverImage: "",
  visibility: "PUBLIC",
  content: ""
});

const errors = reactive({
  title: "",
  summary: "",
  author: "",
  category: "",
  coverImage: "",
  visibility: "",
  content: ""
});

const previewImage = computed(() => form.coverImage.trim() || fallbackPreview.value);

const readingMinutes = computed(() => {
  const length = form.content.trim().replace(/\s+/g, "").length;
  return length ? Math.max(1, Math.ceil(length / 320)) : 0;
});

function clearErrors() {
  Object.keys(errors).forEach((key) => {
    errors[key] = "";
  });
}

function useDefaultPreview() {
  fallbackPreview.value = defaultCover;
}

async function submitForm() {
  clearErrors();
  submitMessage.value = isEditMode.value ? "正在保存..." : "正在发布...";
  submitSuccess.value = false;

  try {
    const saved = isEditMode.value
      ? await updatePost(route.params.id, { ...form })
      : await createPost({ ...form });
    submitMessage.value = isEditMode.value ? "保存成功，正在跳转详情页..." : "发布成功，正在跳转详情页...";
    submitSuccess.value = true;
    window.setTimeout(() => {
      router.push(`/posts/${saved.id}`);
    }, 700);
  } catch (error) {
    submitMessage.value = error.message || "发布失败";
    Object.entries(error.errors || {}).forEach(([key, value]) => {
      if (key in errors) {
        errors[key] = value;
      }
    });
  }
}

async function loadForEdit() {
  if (!isEditMode.value) {
    return;
  }
  loading.value = true;
  try {
    const data = await fetchPost(route.params.id);
    form.title = data.title || "";
    form.summary = data.summary || "";
    form.author = data.author || "";
    form.category = data.category || "";
    form.coverImage = data.coverImage || "";
    form.visibility = data.visibility || "PUBLIC";
    form.content = data.content || "";
  } catch (error) {
    submitMessage.value = error.message || "文章加载失败";
  } finally {
    loading.value = false;
  }
}

onMounted(async () => {
  await loadForEdit();
});
</script>
