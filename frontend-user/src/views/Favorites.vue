<template>
  <div class="favorites-page container">
    <div class="page-header">
      <h1 class="heading-lg">
        <Heart :size="24" class="header-icon" />
        我的收藏
      </h1>
      <p class="page-desc">你收藏的所有学习资源</p>
    </div>

    <div class="favorites-content" v-loading="loading">
      <div v-if="resources.length" class="resources-grid">
        <ResourceCard
          v-for="(resource, idx) in resources"
          :key="resource.id"
          :resource="resource"
          :style="{ animationDelay: `${idx * 80}ms` }"
          class="stagger-item"
        />
      </div>

      <div v-else class="empty-state">
        <HeartOff :size="48" />
        <p>还没有收藏任何资源</p>
        <router-link to="/resources" class="empty-link">去发现资源</router-link>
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
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { Heart, HeartOff } from 'lucide-vue-next'
import { getFavorites } from '@/api'
import ResourceCard from '@/components/ResourceCard.vue'

const loading = ref(true)
const resources = ref<any[]>([])
const currentPage = ref(1)
const pageSize = ref(12)
const total = ref(0)

onMounted(() => {
  loadFavorites()
})

async function loadFavorites() {
  loading.value = true
  try {
    const res = await getFavorites({ page: currentPage.value, size: pageSize.value })
    const data = res.data?.data ?? res.data
    resources.value = data?.records ?? data?.list ?? []
    total.value = data?.total ?? 0
  } catch { /* ignore */ }
  finally {
    loading.value = false
  }
}

function handlePageChange(page: number) {
  currentPage.value = page
  loadFavorites()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}
</script>

<style lang="scss" scoped>
.favorites-page {
  padding-top: var(--space-2);
}

.page-header {
  margin-bottom: var(--space-8);

  .heading-lg {
    display: flex;
    align-items: center;
    gap: var(--space-3);
    margin-bottom: var(--space-2);
  }

  .header-icon {
    color: var(--color-danger);
  }

  .page-desc {
    font-size: var(--text-sm);
    color: var(--text-tertiary);
    margin-left: calc(24px + var(--space-3));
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

  .empty-link {
    margin-top: var(--space-2);
    font-size: var(--text-sm);
    color: var(--color-primary-light);
    text-decoration: none;

    &:hover {
      text-decoration: underline;
    }
  }
}

</style>
