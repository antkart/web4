import { createRouter, createWebHashHistory } from "vue-router";
import LoginView from "./views/LoginView.vue";
import MainView from "./views/MainView.vue";
import { api } from "./api";

const router = createRouter({
    history: createWebHashHistory(),
    routes: [
        { path: "/", redirect: "/login" },
        { path: "/login", component: LoginView },
        { path: "/app", component: MainView, meta: { requiresAuth: true } },
    ],
});

router.beforeEach(async (to) => {
    if (!to.meta.requiresAuth) return true;
    try {
        await api("/api/auth/me");
        return true;
    } catch {
        return "/login";
    }
});

export default router;
