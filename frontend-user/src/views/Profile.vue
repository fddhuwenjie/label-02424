<template>
  <div class="profile-page container">
    <div class="page-header">
      <h1 class="heading-lg">
        <UserCircle :size="24" class="header-icon" />
        个人中心
      </h1>
    </div>

    <div v-if="!userStore.userInfo" class="profile-content" v-loading="true">
      <div class="profile-skeleton"></div>
    </div>

    <div v-else class="profile-content">
      <div class="profile-card glass-card">
        <!-- 头部背景 -->
        <div class="profile-banner">
          <div class="banner-pattern"></div>
          <div class="banner-glow"></div>
        </div>

        <!-- 头像 -->
        <div class="avatar-section">
          <div class="avatar-wrapper">
            <div class="avatar-ring"></div>
            <img
              v-if="userStore.userInfo.avatar"
              :src="userStore.userInfo.avatar"
              alt="avatar"
              class="avatar-img"
            />
            <div v-else class="avatar-placeholder">
              {{ (userStore.userInfo.nickname || userStore.userInfo.username || 'U').charAt(0) }}
            </div>
          </div>
        </div>

        <!-- 用户信息 -->
        <div class="profile-info">
          <h2 class="profile-name">{{ userStore.userInfo.nickname || userStore.userInfo.username }}</h2>
          <span class="profile-role">
            <Shield :size="14" />
            {{ userStore.userInfo.role === 'admin' ? '管理员' : '普通用户' }}
          </span>
        </div>

        <!-- 统计数据区域 -->
        <div class="stats-section">
          <div class="stat-card">
            <Heart :size="20" class="stat-icon" />
            <div class="stat-content">
              <span class="stat-value">{{ favoriteCount }}</span>
              <span class="stat-label">收藏资源</span>
            </div>
          </div>
          <div class="stat-card">
            <LayoutGrid :size="20" class="stat-icon" />
            <div class="stat-content">
              <span class="stat-value">{{ userStore.userInfo.role === 'admin' ? '管理' : '用户' }}</span>
              <span class="stat-label">账户类型</span>
            </div>
          </div>
        </div>

        <!-- 信息列表 -->
        <div class="info-list">
          <div class="info-item">
            <div class="info-label">
              <UserIcon :size="16" />
              用户名
            </div>
            <div class="info-value">{{ userStore.userInfo.username }}</div>
          </div>

          <div class="info-item">
            <div class="info-label">
              <Smile :size="16" />
              昵称
            </div>
            <div class="info-value">{{ userStore.userInfo.nickname || '-' }}</div>
          </div>

          <div class="info-item" v-if="userStore.userInfo.email">
            <div class="info-label">
              <Mail :size="16" />
              邮箱
            </div>
            <div class="info-value">{{ userStore.userInfo.email }}</div>
          </div>

          <div class="info-item">
            <div class="info-label">
              <Shield :size="16" />
              角色
            </div>
            <div class="info-value">{{ userStore.userInfo.role === 'admin' ? '管理员' : '普通用户' }}</div>
          </div>
        </div>
      </div>

      <!-- 兴趣偏好设置 -->
      <div class="interests-card glass-card">
        <h3 class="interests-title">
          <Sparkles :size="18" class="interests-icon" />
          兴趣偏好设置
        </h3>
        <p class="interests-desc">选择您感兴趣的分类，系统将据此为您推荐个性化内容</p>
        <div class="interests-tags">
          <button
            v-for="cat in allCategories"
            :key="cat.id"
            class="interest-tag"
            :class="{ active: selectedInterests.includes(cat.id) }"
            @click="toggleInterest(cat.id)"
          >
            {{ cat.name }}
          </button>
        </div>
        <div class="interests-actions">
          <button class="save-btn" :disabled="savingInterests" @click="saveInterests">
            <Check :size="16" v-if="!savingInterests" />
            <Loader :size="16" class="spin" v-else />
            {{ savingInterests ? '保存中...' : '保存偏好' }}
          </button>
        </div>
      </div>

      <!-- 快捷操作 -->
      <div class="quick-actions">
        <router-link to="/favorites" class="action-card glass-card">
          <Heart :size="24" class="action-icon fav-icon" />
          <span class="action-label">我的收藏</span>
          <ChevronRight :size="16" class="action-arrow" />
        </router-link>
        <router-link to="/resources" class="action-card glass-card">
          <LayoutGrid :size="24" class="action-icon res-icon" />
          <span class="action-label">浏览资源</span>
          <ChevronRight :size="16" class="action-arrow" />
        </router-link>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import {
  UserCircle, Shield, User as UserIcon, Smile, Mail,
  Heart, LayoutGrid, ChevronRight, Sparkles, Check, Loader,
} from 'lucide-vue-next'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { getFavorites, getCategories, updateInterests } from '@/api'

const userStore = useUserStore()
const favoriteCount = ref(0)
const allCategories = ref<any[]>([])
const selectedInterests = ref<number[]>([])
const savingInterests = ref(false)

function parseInterests(str?: string): number[] {
  if (!str) return []
  return str.split(',').map(Number).filter(Boolean)
}

function toggleInterest(id: number) {
  const idx = selectedInterests.value.indexOf(id)
  if (idx >= 0) {
    selectedInterests.value.splice(idx, 1)
  } else {
    selectedInterests.value.push(id)
  }
}

async function saveInterests() {
  savingInterests.value = true
  try {
    const val = selectedInterests.value.join(',')
    await updateInterests(val)
    if (userStore.userInfo) {
      userStore.userInfo.interests = val
    }
    ElMessage.success('偏好已保存')
  } catch {
    ElMessage.error('保存失败')
  } finally {
    savingInterests.value = false
  }
}

onMounted(async () => {
  if (!userStore.userInfo) {
    await userStore.fetchUserInfo()
  }
  selectedInterests.value = parseInterests(userStore.userInfo?.interests)
  try {
    const res = await getFavorites({ page: 1, size: 1 })
    const data = res.data?.data ?? res.data
    favoriteCount.value = data?.total ?? 0
  } catch { /* ignore */ }
  try {
    const res = await getCategories()
    const raw = res.data?.data ?? res.data
    const list = Array.isArray(raw) ? raw : []
    const flat: any[] = []
    list.forEach((c: any) => {
      flat.push(c)
      if (c.children) c.children.forEach((ch: any) => flat.push(ch))
    })
    allCategories.value = flat
  } catch { /* ignore */ }
})
</script>

<style lang="scss" scoped>
.profile-page {
  padding-top: var(--space-2);
  max-width: 640px;
  margin: 0 auto;
}

.page-header {
  margin-bottom: var(--space-8);

  .heading-lg {
    display: flex;
    align-items: center;
    gap: var(--space-3);
  }

  .header-icon {
    color: var(--color-primary-light);
  }
}

.profile-card {
  overflow: hidden;
  margin-bottom: var(--space-6);
}

/* ── Banner ── */
.profile-banner {
  height: 140px;
  background: linear-gradient(135deg, var(--color-primary), var(--color-secondary));
  position: relative;
  overflow: hidden;

  .banner-pattern {
    position: absolute;
    inset: 0;
    background-image:
      radial-gradient(circle at 2px 2px, rgba(255,255,255,0.1) 1px, transparent 0);
    background-size: 16px 16px;
  }

  .banner-glow {
    position: absolute;
    bottom: -40px;
    left: 50%;
    transform: translateX(-50%);
    width: 200px;
    height: 80px;
    background: radial-gradient(ellipse, rgba(99, 102, 241, 0.4) 0%, transparent 70%);
    pointer-events: none;
  }
}

/* ── Avatar ── */
.avatar-section {
  display: flex;
  justify-content: center;
  margin-top: -48px;
  position: relative;
  z-index: 1;
}

.avatar-wrapper {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  border: 4px solid var(--bg-surface);
  overflow: hidden;
  background: var(--bg-surface);
  position: relative;
  box-shadow: var(--shadow-glow), 0 0 0 2px rgba(99, 102, 241, 0.25);

  .avatar-img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }

  .avatar-placeholder {
    width: 100%;
    height: 100%;
    display: flex;
    align-items: center;
    justify-content: center;
    background: linear-gradient(135deg, var(--color-primary), var(--color-secondary));
    font-size: var(--text-3xl);
    font-weight: var(--font-bold);
    color: #fff;
  }
}

/* ── Stats Section ── */
.stats-section {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: var(--space-4);
  padding: 0 var(--space-6) var(--space-4);
}

.stat-card {
  display: flex;
  align-items: center;
  gap: var(--space-4);
  padding: var(--space-4);
  background: var(--bg-elevated);
  border: 1px solid var(--border-subtle);
  border-radius: var(--radius-lg);
  transition: all var(--duration-normal) var(--ease-default);

  &:hover {
    background: var(--bg-elevated-hover);
    border-color: var(--border-hover);
    transform: translateY(-2px);
    box-shadow: var(--shadow-md);
  }

  .stat-icon {
    color: var(--color-primary-light);
    flex-shrink: 0;
  }

  .stat-content {
    display: flex;
    flex-direction: column;
    gap: 2px;
  }

  .stat-value {
    font-size: var(--text-lg);
    font-weight: var(--font-bold);
    color: var(--text-primary);
  }

  .stat-label {
    font-size: var(--text-xs);
    color: var(--text-tertiary);
  }
}

/* ── Profile Info ── */
.profile-info {
  text-align: center;
  padding: var(--space-4) var(--space-6) var(--space-2);

  .profile-name {
    font-family: var(--font-heading);
    font-size: var(--text-xl);
    font-weight: var(--font-bold);
    color: var(--text-primary);
    margin-bottom: var(--space-2);
  }

  .profile-role {
    display: inline-flex;
    align-items: center;
    gap: var(--space-1);
    font-size: var(--text-xs);
    color: var(--color-primary-light);
    background: rgba(99, 102, 241, 0.1);
    padding: 2px var(--space-3);
    border-radius: var(--radius-full);
  }
}

/* ── Info List ── */
.info-list {
  padding: var(--space-4) var(--space-6) var(--space-6);

  .info-item {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: var(--space-4) 0;
    border-bottom: 1px solid var(--border-subtle);

    &:last-child {
      border-bottom: none;
    }
  }

  .info-label {
    display: flex;
    align-items: center;
    gap: var(--space-2);
    font-size: var(--text-sm);
    color: var(--text-tertiary);
  }

  .info-value {
    font-size: var(--text-sm);
    font-weight: var(--font-medium);
    color: var(--text-primary);
  }
}

/* ── Quick Actions ── */
.quick-actions {
  display: flex;
  flex-direction: column;
  gap: var(--space-3);
}

.action-card {
  display: flex;
  align-items: center;
  gap: var(--space-4);
  padding: var(--space-4) var(--space-5);
  text-decoration: none;
  transition: all var(--duration-normal) var(--ease-default);

  &:hover {
    background: var(--bg-elevated-hover);
    border-color: var(--border-hover);
    transform: translateX(4px);

    .action-arrow {
      transform: translateX(4px);
      color: var(--color-primary-light);
    }
  }

  .action-icon {
    flex-shrink: 0;
  }

  .fav-icon {
    color: var(--color-danger);
  }

  .res-icon {
    color: var(--color-primary-light);
  }

  .action-label {
    flex: 1;
    font-size: var(--text-sm);
    font-weight: var(--font-medium);
    color: var(--text-primary);
  }

  .action-arrow {
    color: var(--text-tertiary);
    transition: all var(--duration-normal) var(--ease-default);
  }
}

/* ── Interests ── */
.interests-card {
  padding: var(--space-6);
  margin-bottom: var(--space-6);
}

.interests-title {
  display: flex;
  align-items: center;
  gap: var(--space-2);
  font-family: var(--font-heading);
  font-size: var(--text-base);
  font-weight: var(--font-bold);
  color: var(--text-primary);
  margin-bottom: var(--space-2);

  .interests-icon {
    color: var(--color-primary-light);
  }
}

.interests-desc {
  font-size: var(--text-xs);
  color: var(--text-tertiary);
  margin-bottom: var(--space-4);
}

.interests-tags {
  display: flex;
  flex-wrap: wrap;
  gap: var(--space-2);
  margin-bottom: var(--space-4);
}

.interest-tag {
  padding: var(--space-2) var(--space-4);
  border-radius: var(--radius-full);
  font-size: var(--text-sm);
  color: var(--text-secondary);
  border: 1px solid var(--border-subtle);
  background: transparent;
  cursor: pointer;
  transition: all var(--duration-fast) var(--ease-default);

  &:hover {
    color: var(--text-primary);
    border-color: var(--border-hover);
  }

  &.active {
    color: #fff;
    background: var(--color-primary);
    border-color: var(--color-primary);
  }
}

.interests-actions {
  display: flex;
  justify-content: flex-end;
}

.save-btn {
  display: inline-flex;
  align-items: center;
  gap: var(--space-2);
  padding: var(--space-2) var(--space-5);
  border-radius: var(--radius-md);
  font-size: var(--text-sm);
  font-weight: var(--font-medium);
  color: #fff;
  background: var(--color-primary);
  border: none;
  cursor: pointer;
  transition: all var(--duration-fast) var(--ease-default);

  &:hover:not(:disabled) {
    opacity: 0.9;
    transform: translateY(-1px);
  }

  &:disabled {
    opacity: 0.6;
    cursor: not-allowed;
  }
}

@keyframes spin {
  to { transform: rotate(360deg); }
}
.spin {
  animation: spin 1s linear infinite;
}

/* ── States ── */
.profile-skeleton {
  min-height: 320px;
}
</style>
