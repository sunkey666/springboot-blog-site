import { createApp } from "vue";
import { createRouter, createWebHistory } from "vue-router";
import App from "./App.vue";
import HomeView from "./views/HomeView.vue";
import PostView from "./views/PostView.vue";
import CreateView from "./views/CreateView.vue";
import RecycleBinView from "./views/RecycleBinView.vue";
import LearningMapView from "./views/LearningMapView.vue";
import { fetchCurrentUser } from "./api.js";
import "./styles.css";

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: "/", component: HomeView },
    { path: "/posts/:id", component: PostView, props: true },
    { path: "/new", component: CreateView, meta: { requiresAuth: true } },
    { path: "/posts/:id/edit", component: CreateView, props: true, meta: { requiresAuth: true } },
    { path: "/recycle-bin", component: RecycleBinView, meta: { requiresAuth: true } },
    { path: "/learning-map", component: LearningMapView }
  ]
});

router.beforeEach(async (to) => {
  if (!to.meta.requiresAuth) {
    return true;
  }

  try {
    await fetchCurrentUser();
    return true;
  } catch {
    return { path: "/", query: { auth: "login" } };
  }
});

createApp(App).use(router).mount("#app");
