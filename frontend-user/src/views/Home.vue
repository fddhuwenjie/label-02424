<template>
  <div class="home-page">
    <!-- Hero Section -->
    <section class="hero">
      <div class="hero-bg">
        <div class="hero-orb hero-orb-1"></div>
        <div class="hero-orb hero-orb-2"></div>
        <div class="hero-grid"></div>
      </div>
      <div class="container hero-content">
        <h1 class="hero-title">
          发现你的<span class="text-gradient">专属学习资源</span>
        </h1>
        <p class="hero-desc">探索海量优质学习资源，为你的成长之路赋能</p>
        <div class="hero-search">
          <div class="search-wrapper glass-card">
            <Search :size="20" class="search-icon" />
            <input
              v-model="searchKeyword"
              type="text"
              placeholder="搜索资源、标签、分类..."
              class="search-input"
              @keyup.enter="goSearch"
            />
            <button class="search-btn" @click="goSearch">搜索</button>
          </div>
        </div>
      </div>
    </section>

    <!-- 热门标签 -->
    <section class="section container">
      <div class="section-header">
        <h2 class="heading-md">
          <Flame :size="20" class="section-icon" />
          热门标签
        </h2>
      </div>
      <div class="tags-cloud">
        <button
          v-for="(tag, idx) in hotTags"
          :key="tag.id"
          class="tag-chip stagger-item"
          :style="{ animationDelay: `${idx * 60}ms` }"
          @click="goTagSearch(tag.id)"
        >
          <Hash :size="14" />
          <span>{{ tag.name }}</span>
          <span class="tag-count">{{ tag.useCount }}</span>
        </button>
      </div>
    </section>

    <!-- 分类导航 -->
    <section class="section container">
      <div class="section-header">
        <h2 class="heading-md">
          <Grid3x3 :size="20" class="section-icon" />
          分类导航
        </h2>
      </div>
      <div class="categories-grid">
        <button
          v-for="(cat, idx) in topCategories"
          :key="cat.id"
          class="category-card glass-card stagger-item"
          :style="{ animationDelay: `${idx * 80}ms` }"
          @click="goCategorySearch(cat.id)"
        >
          <div class="category-icon">
            <FolderOpen :size="22" />
          </div>
          <span class="category-name">{{ cat.name }}</span>
          <ChevronRight :size="16" class="category-arrow" />
        </button>
      </div>
    </section>

    <!-- 推荐资源 -->
    <section class="section container">
      <div class="section-header">
        <h2 class="heading-md">
          <Sparkles :size="20" class="section-icon" />
          为你推荐
        </h2>
        <router-link to="/resources" class="view-all">
          查看全部 <ArrowRight :size="16" />
        </router-link>
      </div>
      <div class="resources-grid">
        <ResourceCard
          v-for="(resource, idx) in recommendResources"
          :key="resource.id"
          :resource="resource"
          :style="{ animationDelay: `${idx * 80}ms` }"
          class="stagger-item"
        />
      </div>
      <div v-if="recommendLoading" class="loading-state">
        <Loader2 :size="24" class="spin" />
        <span>加载中...</span>
      </div>
      <div v-if="!recommendLoading && recommendResources.length === 0" class="empty-state">
        <PackageOpen :size="48" />
        <p>暂无推荐资源</p>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import {
  Search, Flame, Hash, Grid3x3, FolderOpen, ChevronRight,
  Sparkles, ArrowRight, Loader2, PackageOpen,
} from 'lucide-vue-next'
import { getRecommendResources, getHotTags, getCategories } from '@/api'
import ResourceCard from '@/components/ResourceCard.vue'

const router = useRouter()
const searchKeyword = ref('')
const hotTags = ref<any[]>([])
const topCategories = ref<any[]>([])
const recommendResources = ref<any[]>([])
const recommendLoading = ref(true)

onMounted(async () => {
  await Promise.all([
    loadHotTags(),
    loadCategories(),
    loadRecommend(),
  ])
})

async function loadHotTags() {
  try {
    const res = await getHotTags()
    const raw = res.data?.data ?? res.data
    hotTags.value = Array.isArray(raw) ? raw : []
  } catch { /* ignore */ }
}

async function loadCategories() {
  try {
    const res = await getCategories()
    const raw = res.data?.data ?? res.data
    const list = Array.isArray(raw) ? raw : []
    topCategories.value = list.slice(0, 8)
  } catch { /* ignore */ }
}

async function loadRecommend() {
  recommendLoading.value = true
  try {
    const res = await getRecommendResources()
    const raw = res.data?.data ?? res.data
    recommendResources.value = Array.isArray(raw) ? raw : []
  } catch { /* ignore */ }
  finally {
    recommendLoading.value = false
  }
}

function goSearch() {
  if (searchKeyword.value.trim()) {
    router.push({ path: '/resources', query: { keyword: searchKeyword.value.trim() } })
  }
}

function goTagSearch(tagId: number) {
  router.push({ path: '/resources', query: { tagId: String(tagId) } })
}

function goCategorySearch(categoryId: number) {
  router.push({ path: '/resources', query: { categoryId: String(categoryId) } })
}
</script>

<style lang="scss" scoped>
/* ── Hero ── */
.hero {
  position: relative;
  padding: var(--space-20) 0 var(--space-16);
  overflow: hidden;
}

.hero-bg {
  position: absolute;
  inset: 0;
  pointer-events: none;

  .hero-orb-1 {
    position: absolute;
    width: 500px;
    height: 500px;
    background: radial-gradient(circle, var(--color-primary) 0%, transparent 70%);
    top: -200px;
    left: -100px;
    opacity: 0.15;
    filter: blur(60px);
  }

  .hero-orb-2 {
    position: absolute;
    width: 400px;
    height: 400px;
    background: radial-gradient(circle, var(--color-secondary) 0%, transparent 70%);
    bottom: -150px;
    right: -100px;
    opacity: 0.12;
    filter: blur(60px);
  }

  .hero-grid {
    position: absolute;
    inset: 0;
    background-image:
      linear-gradient(rgba(255,255,255,0.03) 1px, transparent 1px),
      linear-gradient(90deg, rgba(255,255,255,0.03) 1px, transparent 1px);
    background-size: 48px 48px;
    mask-image: radial-gradient(ellipse 60% 60% at 50% 50%, black 30%, transparent 100%);
  }
}

.hero-content {
  position: relative;
  text-align: center;
}

.hero-title {
  font-family: var(--font-heading);
  font-size: clamp(2rem, 5vw, var(--text-5xl));
  font-weight: var(--font-extrabold);
  line-height: var(--leading-tight);
  color: var(--text-primary);
  margin-bottom: var(--space-4);
}

.hero-desc {
  font-size: var(--text-lg);
  color: var(--text-secondary);
  margin-bottom: var(--space-10);
}

.hero-search {
  max-width: 560px;
  margin: 0 auto;
}

.search-wrapper {
  display: flex;
  align-items: center;
  gap: var(--space-3);
  padding: var(--space-2) var(--space-2) var(--space-2) var(--space-5);
  border: 1px solid var(--border-default);
  transition: all var(--duration-normal) var(--ease-default);

  &:focus-within {
    border-color: var(--color-primary);
    box-shadow: 0 0 0 3px rgba(99, 102, 241, 0.15), var(--shadow-glow);
  }

  .search-icon {
    color: var(--text-tertiary);
    flex-shrink: 0;
  }

  .search-input {
    flex: 1;
    border: none;
    background: none;
    outline: none;
    font-size: var(--text-base);
    color: var(--text-primary);

    &::placeholder {
      color: var(--text-tertiary);
    }
  }

  .search-btn {
    padding: var(--space-2) var(--space-6);
    background: linear-gradient(135deg, var(--color-primary), var(--color-secondary));
    color: #fff;
    font-weight: var(--font-semibold);
    font-size: var(--text-sm);
    border-radius: var(--radius-md);
    transition: all var(--duration-normal) var(--ease-default);
    white-space: nowrap;

    &:hover {
      transform: scale(1.02);
      box-shadow: var(--shadow-glow);
    }
  }
}

/* ── Sections ── */
.section {
  margin-top: var(--space-12);
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: var(--space-6);

  .heading-md {
    display: flex;
    align-items: center;
    gap: var(--space-2);
  }

  .section-icon {
    color: var(--color-primary-light);
  }

  .view-all {
    display: flex;
    align-items: center;
    gap: var(--space-1);
    font-size: var(--text-sm);
    color: var(--text-tertiary);
    text-decoration: none;
    transition: color var(--duration-normal) var(--ease-default);

    &:hover {
      color: var(--color-primary-light);
    }
  }
}

/* ── Tags Cloud ── */
.tags-cloud {
  display: flex;
  flex-wrap: wrap;
  gap: var(--space-3);
}

.tag-chip {
  display: flex;
  align-items: center;
  gap: var(--space-2);
  padding: var(--space-2) var(--space-4);
  background: var(--glass-bg);
  backdrop-filter: var(--glass-blur);
  border: 1px solid var(--border-subtle);
  border-radius: var(--radius-full);
  font-size: var(--text-sm);
  color: var(--text-secondary);
  transition: all var(--duration-normal) var(--ease-default);
  cursor: pointer;

  &:hover {
    color: var(--color-primary-light);
    border-color: rgba(99, 102, 241, 0.3);
    background: rgba(99, 102, 241, 0.08);
    transform: translateY(-1px);
  }

  .tag-count {
    font-size: var(--text-xs);
    color: var(--text-tertiary);
    background: rgba(255, 255, 255, 0.06);
    padding: 1px 6px;
    border-radius: var(--radius-full);
  }
}

/* ── Categories Grid ── */
.categories-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  gap: var(--space-4);
}

.category-card {
  display: flex;
  align-items: center;
  gap: var(--space-3);
  padding: var(--space-4) var(--space-5);
  cursor: pointer;
  transition: all var(--duration-normal) var(--ease-default);

  &:hover {
    background: var(--bg-elevated-hover);
    border-color: var(--border-hover);
    transform: translateY(-2px);

    .category-arrow {
      transform: translateX(4px);
      color: var(--color-primary-light);
    }
  }

  .category-icon {
    width: 40px;
    height: 40px;
    display: flex;
    align-items: center;
    justify-content: center;
    background: rgba(99, 102, 241, 0.1);
    border-radius: var(--radius-md);
    color: var(--color-primary-light);
    flex-shrink: 0;
  }

  .category-name {
    flex: 1;
    font-weight: var(--font-medium);
    font-size: var(--text-sm);
    color: var(--text-primary);
  }

  .category-arrow {
    color: var(--text-tertiary);
    transition: all var(--duration-normal) var(--ease-default);
  }
}

/* ── Resources Grid ── */
.resources-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: var(--space-5);
}

/* ── States ── */
.loading-state,
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: var(--space-3);
  padding: var(--space-12) 0;
  color: var(--text-tertiary);

  p {
    font-size: var(--text-sm);
  }
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.spin {
  animation: spin 1s linear infinite;
}
</style>
