<template>
  <div
    class="star-rating"
    :class="{ readonly: readonly, interactive: !readonly }"
    @mouseleave="handleMouseLeave"
  >
    <button
      v-for="i in 5"
      :key="i"
      type="button"
      class="star-btn"
      :class="{
        filled: i <= displayScore,
        hovered: !readonly && hoverScore >= i,
      }"
      :style="{ '--star-size': size + 'px' }"
      :disabled="readonly"
      @mouseenter="handleMouseEnter(i)"
      @click="handleClick(i)"
    >
      <svg
        :width="size"
        :height="size"
        viewBox="0 0 24 24"
        fill="none"
        xmlns="http://www.w3.org/2000/svg"
        class="star-svg"
      >
        <path
          d="M12 2L15.09 8.26L22 9.27L17 14.14L18.18 21.02L12 17.77L5.82 21.02L7 14.14L2 9.27L8.91 8.26L12 2Z"
          :fill="i <= displayScore ? 'currentColor' : 'none'"
          stroke="currentColor"
          stroke-width="1.5"
          stroke-linecap="round"
          stroke-linejoin="round"
        />
      </svg>
    </button>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'

const props = withDefaults(defineProps<{
  score: number
  readonly?: boolean
  size?: number
}>(), {
  readonly: false,
  size: 20,
})

const emit = defineEmits<{
  (e: 'update:score', value: number): void
}>()

const hoverScore = ref(0)

const displayScore = computed(() => {
  if (!props.readonly && hoverScore.value > 0) {
    return hoverScore.value
  }
  return Math.round(props.score)
})

function handleMouseEnter(i: number) {
  if (!props.readonly) {
    hoverScore.value = i
  }
}

function handleMouseLeave() {
  hoverScore.value = 0
}

function handleClick(i: number) {
  if (!props.readonly) {
    emit('update:score', i)
  }
}
</script>

<style lang="scss" scoped>
.star-rating {
  display: inline-flex;
  align-items: center;
  gap: 2px;
}

.star-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0;
  background: none;
  border: none;
  cursor: default;
  color: var(--text-tertiary);
  transition: all var(--duration-fast) var(--ease-spring);

  &.filled {
    color: var(--color-accent);
  }

  &.hovered {
    color: var(--color-accent-light);
  }
}

.interactive .star-btn {
  cursor: pointer;

  &:hover {
    transform: scale(1.2);
  }

  &:active {
    transform: scale(0.95);
  }
}

.star-svg {
  display: block;
}
</style>
