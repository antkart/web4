<template>
  <div class="page">
    <header class="header">
      <div class="header__title">ФИО: Картомышев Антон Романович</div>
      <div class="header__meta">Группа: P3213 · Вариант: 1762</div>
    </header>

    <main class="card">
      <h2>Вход</h2>

      <form @submit.prevent="onLogin" class="form">
        <label>
          Логин
          <input v-model.trim="username" type="text" autocomplete="username" required />
        </label>

        <label>
          Пароль
          <input v-model="password" type="password" autocomplete="current-password" required />
        </label>

        <div class="row">
          <button type="submit">Войти</button>
          <button type="button" @click="onRegister">Регистрация</button>
        </div>

        <p v-if="error" class="error">{{ error }}</p>
      </form>
    </main>
  </div>
</template>

<script setup>
import { ref } from "vue";
import { useRouter } from "vue-router";
import { api } from "../api";

const router = useRouter();
const username = ref("");
const password = ref("");
const error = ref("");

async function onLogin() {
  error.value = "";
  try {
    await api("/api/auth/login", {
      method: "POST",
      body: JSON.stringify({ username: username.value, password: password.value }),
    });
    router.push("/app");
  } catch (e) {
    error.value = e.message;
  }
}

async function onRegister() {
  error.value = "";
  try {
    await api("/api/auth/register", {
      method: "POST",
      body: JSON.stringify({ username: username.value, password: password.value }),
    });

    await onLogin();
  } catch (e) {
    error.value = e.message;
  }
}
</script>
