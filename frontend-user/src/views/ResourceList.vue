<template>
  <div class="resource-list-page container">
    <!-- 搜索栏 -->
    <div class="search-bar glass-card">
      <Search :size="20" class="search-bar-icon" />
      <input
        v-model="keyword"
        type="text"
        placeholder="搜索资源..."
        class="search-bar-input"
        @input="debouncedSearch"
        @keyup.enter="doSearch"
      />
      <button v-if="keyword" class="search-clear" @click="clearSearch">
        <X :size="16" />
      </button>
    </div>

    <div class="list-layout">
      <!-- 左侧侧栏 -->
      <aside class="sidebar">
        <!-- 分类过滤 -->
        <div class="sidebar-section glass-card">
          <h3 class="sidebar-title">
            <FolderOpen :size="16" />
            资源分类
          </h3>
          <div class="category-list">
            <button
              class="category-item"
              :class="{ active: !selectedCategoryId }"
              @click="selectCategory(null)"
            >
              <span>全部分类</span>
            </button>
            <template v-for="cat in categories" :key="cat.id">
              <button
                class="category-item"
                :class="{ active: selectedCategoryId === cat.id }"
                @click="selectCategory(cat.id)"
              >
                <span>{{ cat.name }}</span>
              </button>
              <button
                v-for="child in cat.children"
                :key="child.id"
                class="category-item category-child"
                :class="{ active: selectedCategoryId === child.id }"
                @click="selectCategory(child.id)"
              >
                <span>{{ child.name }}</span>
              </button>
            </template>
          </div>
        </div>

        <!-- 标签过滤 -->
        <div class="sidebar-section glass-card">
          <h3 class="sidebar-title">
            <Tag :size="16" />
            标签筛选
          </h3>
          <div class="tags-list">
            <button
              v-for="tag in tags"
              :key="tag.id"
              class="tag-btn"
              :class="{ active: selectedTagId === tag.id }"
              @click="selectTag(tag.id)"
            >
              {{ tag.name }}
            </button>
          </div>
        </div>
      </aside>

      <!-- 资源网格 -->
      <div class="resources-main" v-loading="loading" element-loading-background="rgba(15, 23, 42, 0.6)">
        <div class="results-info">
          <span class="results-count">共 {{ total }} 个资源</span>
          <div class="active-filters" v-if="selectedCategoryId || selectedTagId || keyword">
            <span
              v-if="keyword"
              class="filter-chip"
              @click="clearSearch"
            >
              搜索: {{ keyword }} <X :size="12" />
            </span>
            <span
              v-if="selectedCategoryId"
              class="filter-chip"
              @click="selectCategory(null)"
            >
              分类: {{ selectedCategoryName }} <X :size="12" />
            </span>
            <span
              v-if="selectedTagId"
              class="filter-chip"
              @click="selectTag(null)"
            >
              标签: {{ selectedTagName }} <X :size="12" />
            </span>
          </div>
        </div>

        <div v-if="resources.length" class="resources-grid">
          <ResourceCard
            v-for="(resource, idx) in resources"
            :key="resource.id"
            :resource="resource"
            :style="firstLoad ? { animationDelay: `${idx * 80}ms` } : undefined"
            :class="{ 'stagger-item': firstLoad }"
          />
        </div>

        <div v-if="!loading && !resources.length" class="empty-state">
          <PackageOpen :size="48" />
          <p>没有找到相关资源</p>
        </div>

        <div class="pagination-wrapper" v-if="total > pageSize">
          <el-pagination
            v-model:current-page="currentPage"
            :page-size="pageSize"
            :total="total"
            layout="prev, pager, next"
            @current-change="handlePageChange"
          />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Search, X, FolderOpen, Tag, PackageOpen } from 'lucide-vue-next'
import { getResources, getCategories, getTags } from '@/api'
import ResourceCard from '@/components/ResourceCard.vue'

const route = useRoute()
const router = useRouter()

const keyword = ref((route.query.keyword as string) || '')
const selectedCategoryId = ref<number | null>(route.query.categoryId ? Number(route.query.categoryId) : null)
const selectedTagId = ref<number | null>(route.query.tagId ? Number(route.query.tagId) : null)
const currentPage = ref(1)
const pageSize = ref(12)
const total = ref(0)
const resources = ref<any[]>([])
const categories = ref<any[]>([])
const tags = ref<any[]>([])
const loading = ref(true)
const firstLoad = ref(true)

let debounceTimer: ReturnType<typeof setTimeout> | null = null

const selectedCategoryName = computed(() => {
  if (!selectedCategoryId.value) return ''
  for (const cat of categories.value) {
    if (cat.id === selectedCategoryId.value) return cat.name
    if (cat.children) {
      const child = cat.children.find((c: any) => c.id === selectedCategoryId.value)
      if (child) return child.name
    }
  }
  return ''
})

const selectedTagName = computed(() => {
  if (!selectedTagId.value) return ''
  return tags.value.find((t) => t.id === selectedTagId.value)?.name || ''
})

onMounted(async () => {
  await Promise.all([loadCategories(), loadTags()])
  await loadResources()
})

// Watch route query changes（从 URL 同步到本地并重新拉取列表）
watch(
  () => route.query,
  (q) => {
    keyword.value = (q.keyword as string) || ''
    selectedCategoryId.value = q.categoryId ? Number(q.categoryId) : null
    selectedTagId.value = q.tagId ? Number(q.tagId) : null
    currentPage.value = 1
    loadResources()
  },
  { deep: true }
)

async function loadResources() {
  loading.value = true
  try {
    const params: any = {
      page: currentPage.value,
      size: pageSize.value,
    }
    if (keyword.value) params.keyword = keyword.value
    if (selectedCategoryId.value) params.categoryId = selectedCategoryId.value
    if (selectedTagId.value) params.tagId = selectedTagId.value

    const res = await getResources(params)
    const data = res.data?.data ?? res.data
    resources.value = data?.records ?? data?.list ?? []
    total.value = data?.total ?? 0
  } catch { /* ignore */ }
  finally {
    loading.value = false
    firstLoad.value = false
  }
}

async function loadCategories() {
  try {
    const res = await getCategories()
    const raw = res.data?.data ?? res.data
    categories.value = Array.isArray(raw) ? raw : []
  } catch { /* ignore */ }
}

async function loadTags() {
  try {
    const res = await getTags()
    const raw = res.data?.data ?? res.data
    tags.value = Array.isArray(raw) ? raw : []
  } catch { /* ignore */ }
}

function debouncedSearch() {
  if (debounceTimer) clearTimeout(debounceTimer)
  debounceTimer = setTimeout(() => {
    doSearch()
  }, 300)
}

function doSearch() {
  currentPage.value = 1
  updateQuery()
}

function clearSearch() {
  keyword.value = ''
  currentPage.value = 1
  updateQuery()
}

function selectCategory(id: number | null) {
  selectedCategoryId.value = id
  currentPage.value = 1
  updateQuery()
}

function selectTag(id: number | null) {
  if (selectedTagId.value === id) {
    selectedTagId.value = null
  } else {
    selectedTagId.value = id
  }
  currentPage.value = 1
  updateQuery()
}

function handlePageChange(page: number) {
  currentPage.value = page
  loadResources()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

function updateQuery() {
  const query: any = {}
  if (keyword.value) query.keyword = keyword.value
  if (selectedCategoryId.value) query.categoryId = String(selectedCategoryId.value)
  if (selectedTagId.value) query.tagId = String(selectedTagId.value)
  router.replace({ path: '/resources', query })
}
</script>

<style lang="scss" scoped>
.resource-list-page {
  padding-top: var(--space-2);
}

/* ── Search Bar ── */
.search-bar {
  display: flex;
  align-items: center;
  gap: var(--space-3);
  padding: var(--space-3) var(--space-5);
  margin-bottom: var(--space-6);
  transition: all var(--duration-normal) var(--ease-default);

  &:focus-within {
    border-color: var(--color-primary);
    box-shadow: 0 0 0 3px rgba(99, 102, 241, 0.15);
  }

  .search-bar-icon {
    color: var(--text-tertiary);
    flex-shrink: 0;
  }

  .search-bar-input {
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

  .search-clear {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 28px;
    height: 28px;
    border-radius: var(--radius-sm);
    color: var(--text-tertiary);
    transition: all var(--duration-fast) var(--ease-default);

    &:hover {
      background: var(--bg-elevated-hover);
      color: var(--text-primary);
    }
  }
}

/* ── Layout ── */
.list-layout {
  display: grid;
  grid-template-columns: 240px 1fr;
  gap: var(--space-6);
}

/* ── Sidebar ── */
.sidebar {
  display: flex;
  flex-direction: column;
  gap: var(--space-5);
}

.sidebar-section {
  padding: var(--space-5);
}

.sidebar-title {
  display: flex;
  align-items: center;
  gap: var(--space-2);
  font-family: var(--font-heading);
  font-size: var(--text-sm);
  font-weight: var(--font-semibold);
  color: var(--text-secondary);
  margin-bottom: var(--space-4);
  text-transform: uppercase;
  letter-spacing: 0.05em;
}

.category-list {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.category-item {
  display: flex;
  align-items: center;
  padding: var(--space-2) var(--space-3);
  border-radius: var(--radius-sm);
  font-size: var(--text-sm);
  color: var(--text-secondary);
  text-align: left;
  transition: all var(--duration-fast) var(--ease-default);

  &:hover {
    background: var(--bg-elevated);
    color: var(--text-primary);
  }

  &.active {
    background: rgba(99, 102, 241, 0.1);
    color: var(--color-primary-light);
    font-weight: var(--font-medium);
  }

  &.category-child {
    padding-left: var(--space-6);
    font-size: var(--text-xs);
  }
}

.tags-list {
  display: flex;
  flex-wrap: wrap;
  gap: var(--space-2);
}

.tag-btn {
  padding: var(--space-1) var(--space-3);
  border-radius: var(--radius-full);
  font-size: var(--text-xs);
  color: var(--text-tertiary);
  border: 1px solid var(--border-subtle);
  transition: all var(--duration-fast) var(--ease-default);

  &:hover {
    color: var(--text-secondary);
    border-color: var(--border-hover);
  }

  &.active {
    color: var(--color-primary-light);
    border-color: var(--color-primary);
    background: rgba(99, 102, 241, 0.1);
  }
}

/* ── Resources Main ── */
.results-info {
  display: flex;
  align-items: center;
  gap: var(--space-4);
  margin-bottom: var(--space-5);
  flex-wrap: wrap;

  .results-count {
    font-size: var(--text-sm);
    color: var(--text-tertiary);
  }

  .active-filters {
    display: flex;
    gap: var(--space-2);
    flex-wrap: wrap;
  }

  .filter-chip {
    display: inline-flex;
    align-items: center;
    gap: var(--space-1);
    padding: 2px var(--space-3);
    border-radius: var(--radius-full);
    font-size: var(--text-xs);
    color: var(--color-primary-light);
    background: rgba(99, 102, 241, 0.1);
    border: 1px solid rgba(99, 102, 241, 0.2);
    cursor: pointer;
    transition: all var(--duration-fast) var(--ease-default);

    &:hover {
      background: rgba(99, 102, 241, 0.15);
    }
  }
}

.resources-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: var(--space-5);
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: var(--space-8);
}

/* ── States ── */
.loading-state,
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: var(--space-3);
  padding: var(--space-16) 0;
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

/* ── Responsive ── */
@media (max-width: 768px) {
  .list-layout {
    grid-template-columns: 1fr;
  }

  .sidebar {
    flex-direction: row;
    overflow-x: auto;
    gap: var(--space-3);
  }

  .sidebar-section {
    min-width: 200px;
    flex-shrink: 0;
  }
}
</style>
