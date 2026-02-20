<template>
  <svg
      ref="svgEl"
      class="plot"
      :viewBox="`${-VIEW} ${-VIEW} ${2 * VIEW} ${2 * VIEW}`"
      @click="handleClick"
  >

    <rect v-if="R > 0" :x="0" :y="-R" :width="R" :height="R" class="shape" />
    <path v-if="R > 0" :d="`M 0 0 L ${-R} 0 L 0 ${R} Z`" class="shape" />
    <path v-if="R > 0" :d="sectorPath" class="shape" />


    <line :x1="-AXIS_MAX" y1="0" :x2="AXIS_MAX" y2="0" class="axis" />
    <line x1="0" :y1="-AXIS_MAX" x2="0" :y2="AXIS_MAX" class="axis" />


    <g class="ticks">
      <g v-for="t in TICKS" :key="'xt'+t">

        <line
            v-if="t !== 0"
            :x1="t"
            :y1="-TICK_LEN"
            :x2="t"
            :y2="TICK_LEN"
            class="tick"
        />

        <text
            v-if="t !== 0"
            :x="t"
            :y="X_LABEL_Y"
            text-anchor="middle"
            class="label"
        >
          {{ t }}
        </text>
      </g>
    </g>


    <g class="ticks">
      <g v-for="t in TICKS" :key="'yt'+t">

        <line
            v-if="t !== 0"
            :x1="-TICK_LEN"
            :y1="-t"
            :x2="TICK_LEN"
            :y2="-t"
            class="tick"
        />

        <text
            v-if="t !== 0"
            :x="Y_LABEL_X"
            :y="(-t) + Y_LABEL_DY"
            text-anchor="start"
            class="label"
        >
          {{ t }}
        </text>
      </g>
    </g>


    <circle
        v-for="p in points"
        :key="p.id"
        :cx="p.x"
        :cy="-p.y"
        r="0.08"
        :class="p.hit ? 'point-ok' : 'point-bad'"
    />
  </svg>
</template>

<script setup>
import { computed, ref } from "vue";

const props = defineProps({
  r: { type: Number, required: true },
  points: { type: Array, required: true },
});
const emit = defineEmits(["select-point"]);

const svgEl = ref(null);


const AXIS_MAX = 5;
const VIEW = 6;

const TICKS = [-5, -4, -3, -2, -1, 0, 1, 2, 3, 4, 5];


const TICK_LEN = 0.10;
const X_LABEL_Y = 0.38;
const Y_LABEL_X = 0.22;
const Y_LABEL_DY = 0.08;


const R = computed(() => Math.abs(props.r ?? 0));

const sectorPath = computed(() => {
  const r = R.value;
  return `M 0 0 L ${r} 0 A ${r} ${r} 0 0 1 0 ${r} Z`;
});

function svgPointFromMouse(evt) {
  const svg = svgEl.value;
  const pt = svg.createSVGPoint();
  pt.x = evt.clientX;
  pt.y = evt.clientY;
  const inv = svg.getScreenCTM().inverse();
  const p = pt.matrixTransform(inv);
  return { x: p.x, y: p.y };
}

function handleClick(evt) {
  const p = svgPointFromMouse(evt);
  emit("select-point", { x: p.x, y: -p.y });
}
</script>
