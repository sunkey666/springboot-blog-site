<template>
  <div class="site-shell">
    <header class="page-header">
      <nav class="nav-bar">
        <RouterLink class="brand" to="/">云栖博客</RouterLink>

        <form class="top-search" @submit.prevent="submitSearch">
          <input
            v-model="searchKeyword"
            type="search"
            placeholder="搜索标题、摘要、分类、作者"
            @input="handleSearchInput"
          />
          <button v-if="searchKeyword" class="clear-search-button" type="button" @click="clearSearch">清空</button>
        </form>

        <div class="topbar-right">
          <div class="nav-links">
            <RouterLink to="/">首页</RouterLink>
            <RouterLink to="/new">写文章</RouterLink>
            <RouterLink to="/recycle-bin">回收站</RouterLink>
            <RouterLink to="/learning-map">学习地图</RouterLink>
          </div>

          <div class="user-menu-wrap" ref="menuRef">
            <button class="avatar-button" type="button" @click="toggleUserPanel">
              <span>{{ avatarText }}</span>
            </button>

            <div v-if="showUserPanel && currentUser" class="user-panel card-lite">
              <div class="user-panel-header">
                <strong>{{ currentUser.displayName }}</strong>
                <p>@{{ currentUser.username }}</p>
              </div>
              <p class="muted-label">注册时间：{{ formatDate(currentUser.createdAt) }}</p>
              <button class="secondary-button" type="button" @click="handleLogout">退出登录</button>
            </div>

            <div v-if="showUserPanel && !currentUser" class="user-panel card-lite">
              <p class="muted-label">还未登录，先登录后再管理账号。</p>
              <button class="primary-button" type="button" @click="openAuthModal('login')">去登录</button>
            </div>
          </div>
        </div>
      </nav>
    </header>

    <RouterView />

    <div v-if="showAuthModal" class="modal-mask" @click.self="closeAuthModal">
      <section class="auth-modal card">
        <div class="auth-head">
          <h3>{{ authMode === 'login' ? '账号登录' : '注册账号' }}</h3>
          <button class="close-button" type="button" @click="closeAuthModal">x</button>
        </div>

        <div class="auth-tabs">
          <button :class="{ active: authMode === 'login' }" type="button" @click="switchAuthMode('login')">登录</button>
          <button :class="{ active: authMode === 'register' }" type="button" @click="switchAuthMode('register')">注册</button>
        </div>

        <form class="auth-form" @submit.prevent="submitAuth">
          <label>
            <span class="field-label">用户名</span>
            <input v-model="authForm.username" type="text" placeholder="4-50位字母或数字" />
          </label>

          <label>
            <span class="field-label">密码</span>
            <input v-model="authForm.password" type="password" placeholder="至少6位" />
          </label>

          <label v-if="authMode === 'register'">
            <span class="field-label">昵称（可选）</span>
            <input v-model="authForm.displayName" type="text" placeholder="用于头像菜单展示" />
          </label>

          <p class="field-error">{{ authError }}</p>

          <button class="primary-button" type="submit" :disabled="authSubmitting">
            {{ authSubmitting ? '提交中...' : authMode === 'login' ? '登录' : '注册并登录' }}
          </button>
        </form>
      </section>
    </div>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, reactive, ref, watch } from "vue";
import { RouterLink, RouterView, useRoute, useRouter } from "vue-router";
import { fetchCurrentUser, login, logout, register } from "./api.js";
import { bumpAuthVersion } from "./auth-state.js";

const route = useRoute();
const router = useRouter();
const currentUser = ref(null);
const showUserPanel = ref(false);
const showAuthModal = ref(false);
const authMode = ref("login");
const authSubmitting = ref(false);
const authError = ref("");
const menuRef = ref(null);
const searchKeyword = ref("");

const authForm = reactive({
  username: "",
  password: "",
  displayName: ""
});

const avatarText = computed(() => {
  if (!currentUser.value) {
    return "?";
  }
  const source = currentUser.value.displayName || currentUser.value.username || "U";
  return source.slice(0, 1).toUpperCase();
});

function resetAuthForm() {
  authForm.username = "";
  authForm.password = "";
  authForm.displayName = "";
  authError.value = "";
}

function switchAuthMode(mode) {
  authMode.value = mode;
  authError.value = "";
}

function openAuthModal(mode = "login") {
  showUserPanel.value = false;
  showAuthModal.value = true;
  switchAuthMode(mode);
}

function closeAuthModal() {
  showAuthModal.value = false;
  resetAuthForm();
}

function toggleUserPanel() {
  if (!currentUser.value) {
    openAuthModal("login");
    return;
  }
  showUserPanel.value = !showUserPanel.value;
}

function formatDate(value) {
  if (!value) {
    return "-";
  }
  return value.replace("T", " ").slice(0, 16);
}

async function loadCurrentUser() {
  try {
    currentUser.value = await fetchCurrentUser();
  } catch {
    currentUser.value = null;
  }
}

async function submitAuth() {
  authSubmitting.value = true;
  authError.value = "";

  const payload = {
    username: authForm.username,
    password: authForm.password,
    displayName: authForm.displayName
  };

  try {
    if (authMode.value === "login") {
      currentUser.value = await login(payload);
    } else {
      currentUser.value = await register(payload);
    }
    bumpAuthVersion();
    closeAuthModal();
  } catch (error) {
    authError.value = error.message || "提交失败";
  } finally {
    authSubmitting.value = false;
  }
}

async function handleLogout() {
  try {
    await logout();
  } finally {
    currentUser.value = null;
    bumpAuthVersion();
    showUserPanel.value = false;
  }
}

function handleOutsideClick(event) {
  if (!showUserPanel.value || !menuRef.value) {
    return;
  }
  if (!menuRef.value.contains(event.target)) {
    showUserPanel.value = false;
  }
}

function syncSearchFromRoute() {
  searchKeyword.value = typeof route.query.q === "string" ? route.query.q : "";
}

function pushSearch(keyword) {
  const value = keyword.trim();
  const nextQuery = { ...route.query };
  if (value) {
    nextQuery.q = value;
  } else {
    delete nextQuery.q;
  }
  router.replace({ path: "/", query: nextQuery });
}

function handleSearchInput() {
  if (route.path !== "/") {
    return;
  }
  pushSearch(searchKeyword.value);
}

function submitSearch() {
  pushSearch(searchKeyword.value);
}

function clearSearch() {
  searchKeyword.value = "";
  pushSearch("");
}

onMounted(() => {
  loadCurrentUser();
  syncSearchFromRoute();
  document.addEventListener("click", handleOutsideClick);
});

onBeforeUnmount(() => {
  document.removeEventListener("click", handleOutsideClick);
});

watch(
  () => route.query.auth,
  (auth) => {
    if (auth === "login" && !currentUser.value) {
      openAuthModal("login");
      const nextQuery = { ...route.query };
      delete nextQuery.auth;
      router.replace({ query: nextQuery });
    }
  },
  { immediate: true }
);

watch(
  () => route.fullPath,
  () => {
    syncSearchFromRoute();
  }
);
</script>
