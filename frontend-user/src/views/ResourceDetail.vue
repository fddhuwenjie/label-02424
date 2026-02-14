<template>
  <div class="resource-detail-page container">
    <div v-if="loading" class="loading-state">
      <Loader2 :size="24" class="spin" />
      <span>加载中...</span>
    </div>

    <template v-else-if="resource">
      <!-- 面包屑 -->
      <div class="breadcrumb">
        <router-link to="/resources" class="breadcrumb-link">资源库</router-link>
        <ChevronRight :size="14" />
        <span class="breadcrumb-current">{{ resource.title }}</span>
      </div>

      <div class="detail-layout">
        <!-- 左侧：资源信息 -->
        <div class="detail-main">
          <!-- 封面图 -->
          <div class="cover-wrapper glass-card">
            <img
              v-if="resource.coverImage"
              :src="resource.coverImage"
              :alt="resource.title"
              class="cover-img"
            />
            <div v-else class="cover-placeholder">
              <FileText :size="64" />
            </div>
          </div>

          <!-- 资源信息 -->
          <div class="info-card glass-card">
            <div class="info-header">
              <h1 class="resource-title">{{ resource.title }}</h1>
              <button
                class="fav-btn"
                :class="{ active: isFavorited }"
                @click="toggleFavorite"
              >
                <Heart :size="20" :fill="isFavorited ? 'currentColor' : 'none'" />
              </button>
            </div>

            <div class="meta-row">
              <span class="meta-item" v-if="resource.categoryName">
                <FolderOpen :size="14" />
                {{ resource.categoryName }}
              </span>
              <span class="meta-item" v-if="resource.uploaderName">
                <UserIcon :size="14" />
                {{ resource.uploaderName }}
              </span>
              <span class="meta-item" v-if="resource.fileType">
                <FileIcon :size="14" />
                {{ resource.fileType }}
              </span>
              <span class="meta-item" v-if="resource.fileSize">
                <HardDrive :size="14" />
                {{ formatFileSize(resource.fileSize) }}
              </span>
              <span class="meta-item" v-if="resource.viewCount !== undefined">
                <Eye :size="14" />
                {{ resource.viewCount }} 次浏览
              </span>
            </div>

            <!-- 标签 -->
            <div class="tags-row" v-if="resourceTagList.length">
              <span
                v-for="(tag, idx) in resourceTagList"
                :key="idx"
                class="detail-tag"
              >
                <Hash :size="12" />
                {{ tag }}
              </span>
            </div>

            <!-- 评分摘要 -->
            <div class="rating-summary">
              <StarRating :score="detailScore" :readonly="true" :size="20" />
              <span class="rating-text">{{ detailScore.toFixed(1) }} 分</span>
              <span class="rating-count">{{ ratings.length }} 人评分</span>
            </div>

            <!-- 描述 -->
            <div class="description" v-if="resource.description">
              <h3 class="desc-title">资源描述</h3>
              <p class="desc-text">{{ resource.description }}</p>
            </div>

            <!-- 资源链接 -->
            <div class="resource-link" v-if="resource.url">
              <a :href="resource.url" target="_blank" rel="noopener noreferrer" class="link-btn">
                <ExternalLink :size="16" />
                访问资源
              </a>
            </div>
          </div>
        </div>

        <!-- 右侧：评分 + 评论 -->
        <div class="detail-aside">
          <!-- 提交评分 -->
          <div class="rating-card glass-card">
            <h3 class="card-title">我的评分</h3>
            <div class="rating-input">
              <StarRating v-model:score="myScore" :readonly="false" :size="28" />
            </div>
            <el-input
              v-model="myComment"
              type="textarea"
              placeholder="写下你的评价..."
              :rows="3"
              resize="none"
              class="comment-input"
            />
            <el-button
              type="primary"
              size="default"
              :loading="submittingRating"
              :disabled="!myScore"
              class="submit-rating-btn"
              @click="handleSubmitRating"
            >
              提交评价
            </el-button>
          </div>

          <!-- 评论列表 -->
          <div class="comments-card glass-card">
            <h3 class="card-title">
              评价列表
              <span class="comment-count">{{ ratings.length }}</span>
            </h3>
            <div v-if="ratings.length" class="comments-list">
              <div
                v-for="(rating, idx) in ratings"
                :key="idx"
                class="comment-item"
              >
                <div class="comment-avatar">
                  <img v-if="rating.avatar" :src="rating.avatar" alt="" class="avatar-img" />
                  <div v-else class="avatar-placeholder">
                    {{ (rating.username || 'U').charAt(0) }}
                  </div>
                </div>
                <div class="comment-body">
                  <div class="comment-header">
                    <span class="comment-user">{{ rating.username }}</span>
                    <StarRating :score="rating.score" :readonly="true" :size="14" />
                  </div>
                  <p class="comment-text" v-if="rating.comment">{{ rating.comment }}</p>
                </div>
              </div>
            </div>
            <div v-else class="empty-comments">
              <MessageSquare :size="32" />
              <p>暂无评价</p>
            </div>
          </div>
        </div>
      </div>
    </template>

    <div v-else class="empty-state">
      <PackageOpen :size="48" />
      <p>资源不存在</p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import {
  ChevronRight, Heart, FolderOpen, User as UserIcon, FileText,
  FileIcon, HardDrive, Eye, Hash, ExternalLink, Loader2,
  PackageOpen, MessageSquare,
} from 'lucide-vue-next'
import { ElMessage } from 'element-plus'
import {
  getResourceById, checkFavorite, addFavorite, removeFavorite,
  getResourceRatings, submitRating,
} from '@/api'
import { useUserStore } from '@/stores/user'
import StarRating from '@/components/StarRating.vue'

const route = useRoute()
const userStore = useUserStore()

const loading = ref(true)
const resource = ref<any>(null)
const isFavorited = ref(false)
const ratings = ref<any[]>([])
const myScore = ref(0)
const myComment = ref('')
const submittingRating = ref(false)

const resourceId = route.params.id as string

// 后端 tagNames 为逗号分隔字符串，转为数组便于展示
const resourceTagList = computed(() => {
  const r = resource.value
  if (!r?.tagNames) return []
  const s = typeof r.tagNames === 'string' ? r.tagNames : String(r.tagNames)
  return s.split(',').map((t: string) => t.trim()).filter(Boolean)
})
const detailScore = computed(() => {
  const r = resource.value
  const v = r?.avgRating ?? r?.averageScore
  return Number(v) || 0
})

onMounted(async () => {
  await loadResource()
  await Promise.all([loadFavoriteStatus(), loadRatings()])
})

async function loadResource() {
  loading.value = true
  try {
    const res = await getResourceById(resourceId)
    resource.value = res.data?.data ?? res.data
  } catch { /* ignore */ }
  finally {
    loading.value = false
  }
}

async function loadFavoriteStatus() {
  if (!userStore.isLoggedIn) return
  try {
    const res = await checkFavorite(resourceId)
    const val = res.data?.data ?? res.data
    isFavorited.value = !!val
  } catch { /* ignore */ }
}

async function loadRatings() {
  try {
    const res = await getResourceRatings(resourceId)
    const raw = res.data?.data ?? res.data
    ratings.value = Array.isArray(raw) ? raw : []
  } catch { /* ignore */ }
}

async function toggleFavorite() {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    return
  }
  try {
    if (isFavorited.value) {
      await removeFavorite(resourceId)
      isFavorited.value = false
      ElMessage.success('已取消收藏')
    } else {
      await addFavorite(resourceId)
      isFavorited.value = true
      ElMessage.success('已收藏')
    }
  } catch { /* ignore */ }
}

async function handleSubmitRating() {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    return
  }
  if (!myScore.value) {
    ElMessage.warning('请选择评分')
    return
  }
  submittingRating.value = true
  try {
    await submitRating({
      resourceId,
      score: myScore.value,
      comment: myComment.value,
    })
    ElMessage.success('评价提交成功')
    myScore.value = 0
    myComment.value = ''
    await loadRatings()
    await loadResource()
  } catch { /* ignore */ }
  finally {
    submittingRating.value = false
  }
}

function formatFileSize(bytes: number): string {
  if (bytes < 1024) return bytes + ' B'
  if (bytes < 1048576) return (bytes / 1024).toFixed(1) + ' KB'
  if (bytes < 1073741824) return (bytes / 1048576).toFixed(1) + ' MB'
  return (bytes / 1073741824).toFixed(1) + ' GB'
}
</script>

<style lang="scss" scoped>
.resource-detail-page {
  padding-top: var(--space-2);
}

/* ── Breadcrumb ── */
.breadcrumb {
  display: flex;
  align-items: center;
  gap: var(--space-2);
  margin-bottom: var(--space-6);
  font-size: var(--text-sm);
  color: var(--text-tertiary);

  .breadcrumb-link {
    color: var(--text-tertiary);
    text-decoration: none;
    transition: color var(--duration-fast) var(--ease-default);

    &:hover {
      color: var(--color-primary-light);
    }
  }

  .breadcrumb-current {
    color: var(--text-secondary);
  }
}

/* ── Layout ── */
.detail-layout {
  display: grid;
  grid-template-columns: 1fr 360px;
  gap: var(--space-6);
}

/* ── Cover ── */
.cover-wrapper {
  overflow: hidden;
  margin-bottom: var(--space-5);

  .cover-img {
    width: 100%;
    max-height: 400px;
    object-fit: cover;
  }

  .cover-placeholder {
    height: 240px;
    display: flex;
    align-items: center;
    justify-content: center;
    color: var(--text-tertiary);
    background: rgba(255, 255, 255, 0.02);
  }
}

/* ── Info Card ── */
.info-card {
  padding: var(--space-6);
}

.info-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: var(--space-4);
  margin-bottom: var(--space-4);

  .resource-title {
    font-family: var(--font-heading);
    font-size: var(--text-2xl);
    font-weight: var(--font-bold);
    color: var(--text-primary);
    line-height: var(--leading-tight);
  }
}

.fav-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 42px;
  height: 42px;
  border-radius: var(--radius-md);
  background: var(--glass-bg);
  border: 1px solid var(--border-subtle);
  color: var(--text-tertiary);
  flex-shrink: 0;
  transition: all var(--duration-normal) var(--ease-spring);

  &:hover {
    border-color: var(--border-hover);
    color: var(--color-danger);
    transform: scale(1.05);
  }

  &.active {
    color: var(--color-danger);
    background: rgba(239, 68, 68, 0.1);
    border-color: rgba(239, 68, 68, 0.3);
    animation: heartBounce 0.4s var(--ease-spring);
  }
}

@keyframes heartBounce {
  0% { transform: scale(1); }
  30% { transform: scale(1.25); }
  60% { transform: scale(0.95); }
  100% { transform: scale(1); }
}

.meta-row {
  display: flex;
  flex-wrap: wrap;
  gap: var(--space-4);
  margin-bottom: var(--space-4);

  .meta-item {
    display: flex;
    align-items: center;
    gap: var(--space-1);
    font-size: var(--text-sm);
    color: var(--text-tertiary);
  }
}

.tags-row {
  display: flex;
  flex-wrap: wrap;
  gap: var(--space-2);
  margin-bottom: var(--space-5);

  .detail-tag {
    display: inline-flex;
    align-items: center;
    gap: 3px;
    padding: 2px var(--space-3);
    border-radius: var(--radius-full);
    font-size: var(--text-xs);
    color: var(--color-primary-light);
    background: rgba(99, 102, 241, 0.1);
    border: 1px solid rgba(99, 102, 241, 0.15);
  }
}

.rating-summary {
  display: flex;
  align-items: center;
  gap: var(--space-3);
  margin-bottom: var(--space-6);
  padding: var(--space-4);
  background: rgba(255, 255, 255, 0.03);
  border-radius: var(--radius-md);

  .rating-text {
    font-size: var(--text-lg);
    font-weight: var(--font-bold);
    color: var(--color-accent);
  }

  .rating-count {
    font-size: var(--text-sm);
    color: var(--text-tertiary);
  }
}

.description {
  margin-bottom: var(--space-6);

  .desc-title {
    font-family: var(--font-heading);
    font-size: var(--text-base);
    font-weight: var(--font-semibold);
    color: var(--text-primary);
    margin-bottom: var(--space-3);
  }

  .desc-text {
    font-size: var(--text-sm);
    color: var(--text-secondary);
    line-height: var(--leading-relaxed);
    white-space: pre-wrap;
  }
}

.resource-link {
  .link-btn {
    display: inline-flex;
    align-items: center;
    gap: var(--space-2);
    padding: var(--space-3) var(--space-6);
    background: linear-gradient(135deg, var(--color-primary), var(--color-secondary));
    color: #fff;
    font-weight: var(--font-semibold);
    font-size: var(--text-sm);
    border-radius: var(--radius-sm);
    text-decoration: none;
    transition: all var(--duration-normal) var(--ease-default);

    &:hover {
      transform: scale(1.02);
      box-shadow: var(--shadow-glow);
    }
  }
}

/* ── Aside Cards ── */
.detail-aside {
  display: flex;
  flex-direction: column;
  gap: var(--space-5);
}

.card-title {
  font-family: var(--font-heading);
  font-size: var(--text-base);
  font-weight: var(--font-semibold);
  color: var(--text-primary);
  margin-bottom: var(--space-4);
  display: flex;
  align-items: center;
  gap: var(--space-2);

  .comment-count {
    font-size: var(--text-xs);
    color: var(--text-tertiary);
    background: var(--bg-elevated);
    padding: 1px 8px;
    border-radius: var(--radius-full);
  }
}

.rating-card {
  padding: var(--space-5);

  .rating-input {
    display: flex;
    justify-content: center;
    margin-bottom: var(--space-4);
  }

  .comment-input {
    margin-bottom: var(--space-4);

    :deep(.el-textarea__inner) {
      background: rgba(255, 255, 255, 0.04) !important;
      border: 1px solid var(--border-default) !important;
      border-radius: var(--radius-sm) !important;
      color: var(--text-primary) !important;
      resize: none;

      &::placeholder {
        color: var(--text-tertiary) !important;
      }

      &:focus {
        border-color: var(--color-primary) !important;
        box-shadow: 0 0 0 3px rgba(99, 102, 241, 0.15) !important;
      }
    }
  }

  .submit-rating-btn {
    width: 100%;
  }
}

.comments-card {
  padding: var(--space-5);
}

.comments-list {
  display: flex;
  flex-direction: column;
  gap: var(--space-4);
}

.comment-item {
  display: flex;
  gap: var(--space-3);
  padding-bottom: var(--space-4);
  border-bottom: 1px solid var(--border-subtle);

  &:last-child {
    border-bottom: none;
    padding-bottom: 0;
  }

  .comment-avatar {
    flex-shrink: 0;

    .avatar-img {
      width: 32px;
      height: 32px;
      border-radius: 50%;
      object-fit: cover;
    }

    .avatar-placeholder {
      width: 32px;
      height: 32px;
      border-radius: 50%;
      background: linear-gradient(135deg, var(--color-primary), var(--color-secondary));
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: var(--text-xs);
      font-weight: var(--font-bold);
      color: #fff;
    }
  }

  .comment-body {
    flex: 1;
    min-width: 0;
  }

  .comment-header {
    display: flex;
    align-items: center;
    gap: var(--space-2);
    margin-bottom: var(--space-1);

    .comment-user {
      font-size: var(--text-sm);
      font-weight: var(--font-medium);
      color: var(--text-primary);
    }
  }

  .comment-text {
    font-size: var(--text-sm);
    color: var(--text-secondary);
    line-height: var(--leading-relaxed);
  }
}

.empty-comments {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--space-2);
  padding: var(--space-8) 0;
  color: var(--text-tertiary);

  p {
    font-size: var(--text-sm);
  }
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
  .detail-layout {
    grid-template-columns: 1fr;
  }
}
</style>
