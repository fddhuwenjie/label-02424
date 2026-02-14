<template>
  <router-link :to="`/resources/${resource.id}`" class="resource-card glass-card">
    <!-- 封面图 -->
    <div class="card-cover">
      <img
        v-if="resource.coverImage"
        :src="resource.coverImage"
        :alt="resource.title"
        class="cover-img"
        loading="lazy"
      />
      <div v-else class="cover-placeholder">
        <FileText :size="32" />
      </div>
      <div class="cover-overlay">
        <span v-if="resource.fileType" class="file-type-badge">{{ resource.fileType }}</span>
      </div>
    </div>

    <!-- 卡片内容 -->
    <div class="card-body">
      <h3 class="card-title">{{ resource.title }}</h3>

      <!-- 标签 -->
      <div class="card-tags" v-if="displayTags.length">
        <span v-for="(tag, idx) in displayTags" :key="idx" class="card-tag">
          {{ tag }}
        </span>
      </div>

      <!-- 底部信息 -->
      <div class="card-footer">
        <div class="card-rating">
          <Star :size="14" class="star-icon" />
          <span>{{ cardScore.toFixed(1) }}</span>
        </div>
        <div class="card-views" v-if="resource.viewCount !== undefined">
          <Eye :size="14" />
          <span>{{ resource.viewCount }}</span>
        </div>
      </div>
    </div>
  </router-link>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { FileText, Star, Eye } from 'lucide-vue-next'

const props = defineProps<{
  resource: any
}>()

const displayTags = computed(() => {
  const raw = props.resource?.tagNames ?? props.resource?.tags
  if (Array.isArray(raw)) return raw.slice(0, 3)
  if (typeof raw === 'string') return raw.split(',').map((s: string) => s.trim()).filter(Boolean).slice(0, 3)
  return []
})
const cardScore = computed(() => Number(props.resource?.avgRating ?? props.resource?.averageScore) || 0)
</script>

<style lang="scss" scoped>
.resource-card {
  display: flex;
  flex-direction: column;
  text-decoration: none;
  overflow: hidden;
  transition: all var(--duration-normal) var(--ease-default);

  &:hover {
    transform: translateY(-4px);
    border-color: var(--border-hover);
    box-shadow: var(--shadow-lg);

    .cover-img {
      transform: scale(1.05);
    }

    .cover-overlay {
      opacity: 1;
    }

    .card-title {
      color: var(--color-primary-light);
    }
  }
}

/* ── Cover ── */
.card-cover {
  position: relative;
  aspect-ratio: 16 / 10;
  overflow: hidden;
  background: rgba(255, 255, 255, 0.02);

  .cover-img {
    width: 100%;
    height: 100%;
    object-fit: cover;
    transition: transform var(--duration-slow) var(--ease-default);
  }

  .cover-placeholder {
    width: 100%;
    height: 100%;
    display: flex;
    align-items: center;
    justify-content: center;
    color: var(--text-tertiary);
    background: linear-gradient(135deg, rgba(99, 102, 241, 0.05), rgba(139, 92, 246, 0.05));
  }

  .cover-overlay {
    position: absolute;
    inset: 0;
    background: linear-gradient(to top, rgba(0, 0, 0, 0.4) 0%, transparent 60%);
    display: flex;
    align-items: flex-end;
    padding: var(--space-3);
    opacity: 0;
    transition: opacity var(--duration-normal) var(--ease-default);
  }

  .file-type-badge {
    padding: 2px var(--space-2);
    background: rgba(0, 0, 0, 0.5);
    backdrop-filter: blur(4px);
    border-radius: var(--radius-sm);
    font-size: var(--text-xs);
    color: #fff;
    text-transform: uppercase;
    letter-spacing: 0.05em;
  }
}

/* ── Body ── */
.card-body {
  padding: var(--space-4);
  display: flex;
  flex-direction: column;
  gap: var(--space-3);
  flex: 1;
}

.card-title {
  font-family: var(--font-heading);
  font-size: var(--text-sm);
  font-weight: var(--font-semibold);
  color: var(--text-primary);
  line-height: var(--leading-tight);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  transition: color var(--duration-normal) var(--ease-default);
}

.card-tags {
  display: flex;
  flex-wrap: wrap;
  gap: var(--space-1);
}

.card-tag {
  padding: 1px var(--space-2);
  border-radius: var(--radius-full);
  font-size: 11px;
  color: var(--text-tertiary);
  background: rgba(255, 255, 255, 0.04);
  border: 1px solid var(--border-subtle);
}

.card-footer {
  display: flex;
  align-items: center;
  gap: var(--space-4);
  margin-top: auto;
  padding-top: var(--space-2);
  border-top: 1px solid var(--border-subtle);
}

.card-rating {
  display: flex;
  align-items: center;
  gap: 3px;
  font-size: var(--text-xs);
  font-weight: var(--font-medium);
  color: var(--color-accent);

  .star-icon {
    fill: var(--color-accent);
  }
}

.card-views {
  display: flex;
  align-items: center;
  gap: 3px;
  font-size: var(--text-xs);
  color: var(--text-tertiary);
}
</style>
