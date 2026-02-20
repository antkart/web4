<template>
  <div class="page">
    <header class="header header--row">
      <div>
        <div class="header__title">Проверка попадания точки</div>
        <div class="header__meta">Пользователь: {{ me || "..." }}</div>
      </div>
      <button @click="logout">Выйти</button>
    </header>

    <main class="main-grid">
      <section class="card">
        <h2>Ввод данных</h2>

        <form class="form" @submit.prevent="submit">
          <label>
            X
            <select v-model.number="x">
              <option v-for="v in allowed" :key="'x'+v" :value="v">{{ v }}</option>
            </select>
          </label>

          <label>
            Y (-5..3)
            <input v-model="yRaw" type="text" placeholder="например: -1.25" />
          </label>

          <label>
            R
            <select v-model.number="r">
              <option v-for="v in allowed" :key="'r'+v" :value="v">{{ v }}</option>
            </select>
          </label>

          <button type="submit">Проверить</button>

          <p v-if="error" class="error">{{ error }}</p>
        </form>
      </section>

      <section class="card">
        <h2>График</h2>
        <Plot :r="r" :points="results" @select-point="onPlotClick" />
      </section>

      <section class="card table-card">
        <h2>История</h2>
        <div class="table-wrap">
          <table>
            <thead>
            <tr>
              <th>X</th>
              <th>Y</th>
              <th>R</th>
              <th>Попадание</th>
              <th>Текущее время</th>
              <th>Время исполнения</th>
            </tr>
            </thead>
            <tbody>
            <tr v-for="row in results" :key="row.id">
              <td>{{ row.x }}</td>
              <td>{{ row.y }}</td>
              <td>{{ row.r }}</td>
              <td :class="row.hit ? 'ok' : 'bad'">{{ row.hit ? "Попадает" : "Не попадает" }}</td>
              <td>{{ formatTime(row.createdAt) }}</td>
              <td>{{ formatExec(row.execTimeMicros) }}</td>
            </tr>
            </tbody>
          </table>
        </div>
      </section>
    </main>
  </div>
</template>

<script setup>
import { onMounted, ref, watch } from "vue";
import { useRouter } from "vue-router";
import { api } from "../api";
import Plot from "../components/Plot.vue";

const router = useRouter();
const me = ref("");

const allowed = [-2, -1.5, -1, -0.5, 0, 0.5, 1, 1.5, 2];

const x = ref(0);
const yRaw = ref("0");
const r = ref(1);

const results = ref([]);
const error = ref("");

function formatExec(execTimeMicros) {
  if (execTimeMicros === null || execTimeMicros === undefined) return "";
  return (execTimeMicros / 1000).toFixed(3);
}


function parseY() {
  const s = yRaw.value.replace(",", ".").trim();
  if (!s) return NaN;
  const v = Number(s);
  return v;
}

function formatTime(iso) {
  try {
    return new Date(iso).toLocaleString();
  } catch {
    return iso;
  }
}

async function loadMe() {
  me.value = await api("/api/auth/me");
}

async function loadHistory() {
  results.value = await api("/api/results");
}

function validateClient(xv, yv, rv) {
  if (!allowed.includes(xv)) throw new Error("X должен быть из списка");
  if (!Number.isFinite(yv)) throw new Error("Y должен быть числом");
  if (yv < -5 || yv > 3) throw new Error("Y вне диапазона [-5;3]");

  if (!allowed.includes(rv)) throw new Error("R должен быть из списка");
  if (rv <= 0) throw new Error("R должен быть > 0");
}

async function submit() {
  error.value = "";
  try {
    const yv = parseY();
    validateClient(x.value, yv, r.value);

    const newRow = await api("/api/results", {
      method: "POST",
      body: JSON.stringify({ x: x.value, y: yv, r: r.value }),
    });

    results.value = [newRow, ...results.value];
  } catch (e) {
    error.value = e.message;
  }
}



async function onPlotClick(p) {
  error.value = "";
  try {
    if (r.value <= 0) throw new Error("R должен быть > 0");

    const newRow = await api("/api/results/graph", {
      method: "POST",
      body: JSON.stringify({ x: p.x, y: p.y, r: r.value }),
    });

    results.value = [newRow, ...results.value];
  } catch (e) {
    error.value = e.message;
  }
}


async function logout() {
  try {
    await api("/api/auth/logout", { method: "POST" });
  } finally {
    router.push("/login");
  }
}

onMounted(async () => {
  await loadMe();
  await loadHistory();
});




watch(r, () => (error.value = ""));
</script>
