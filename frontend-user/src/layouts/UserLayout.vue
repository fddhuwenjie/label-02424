<template>
  <div class="user-layout">
    <!-- 顶部导航栏 -->
    <header class="navbar">
      <div class="navbar-inner container">
        <router-link to="/" class="navbar-brand">
          <div class="brand-icon">
            <BookOpen :size="22" />
          </div>
          <span class="brand-text">学习资源平台</span>
        </router-link>

        <nav class="navbar-links">
          <router-link to="/" class="nav-link" exact-active-class="active">
            <Home :size="16" />
            <span>首页</span>
          </router-link>
          <router-link to="/resources" class="nav-link" active-class="active">
            <LayoutGrid :size="16" />
            <span>资源库</span>
          </router-link>
          <router-link v-if="userStore.isLoggedIn" to="/favorites" class="nav-link" active-class="active">
            <Heart :size="16" />
            <span>收藏</span>
          </router-link>
        </nav>

        <div class="navbar-actions">
          <template v-if="userStore.isLoggedIn">
            <router-link to="/profile" class="user-avatar-btn">
              <img
                v-if="userStore.userInfo?.avatar"
                :src="userStore.userInfo.avatar"
                class="avatar-img"
                alt="avatar"
              />
              <div v-else class="avatar-placeholder">
                {{ (userStore.userInfo?.nickname || userStore.userInfo?.username || 'U').charAt(0) }}
              </div>
              <span class="username-text">{{ userStore.userInfo?.nickname || userStore.userInfo?.username }}</span>
            </router-link>
            <button class="btn-logout" @click="handleLogout">
              <LogOut :size="16" />
            </button>
          </template>
          <template v-else>
            <router-link to="/login" class="btn-nav btn-login">登录</router-link>
            <router-link to="/register" class="btn-nav btn-register">注册</router-link>
          </template>
        </div>
      </div>
    </header>

    <!-- 主要内容区 -->
    <main class="main-content">
      <router-view v-slot="{ Component, route }">
        <transition name="fade-slide" mode="out-in">
          <component :is="Component" :key="route.path" />
        </transition>
      </router-view>
    </main>

    <!-- 页脚 -->
    <footer class="site-footer">
      <div class="container">
        <p class="footer-text">&copy; {{ new Date().getFullYear() }} 学习资源平台 &middot; 发现优质学习资源</p>
      </div>
    </footer>
  </div>
</template>

<script setup lang="ts">
import { onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { BookOpen, Home, LayoutGrid, Heart, LogOut } from 'lucide-vue-next'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const router = useRouter()

onMounted(() => {
  userStore.init()
})

function handleLogout() {
  userStore.logout()
  router.push('/')
}
</script>

<style lang="scss" scoped>
.user-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

/* ── Navbar ── */
.navbar {
  position: sticky;
  top: 0;
  z-index: 100;
  height: var(--navbar-height);
  background: rgba(15, 23, 42, 0.8);
  backdrop-filter: blur(16px) saturate(180%);
  border-bottom: 1px solid var(--border-subtle);
}

.navbar-inner {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: var(--space-8);
}

.navbar-brand {
  display: flex;
  align-items: center;
  gap: var(--space-3);
  text-decoration: none;
  flex-shrink: 0;

  .brand-icon {
    width: 36px;
    height: 36px;
    display: flex;
    align-items: center;
    justify-content: center;
    background: linear-gradient(135deg, var(--color-primary), var(--color-secondary));
    border-radius: var(--radius-md);
    color: #fff;
  }

  .brand-text {
    font-family: var(--font-heading);
    font-weight: var(--font-bold);
    font-size: var(--text-lg);
    color: var(--text-primary);
  }
}

.navbar-links {
  display: flex;
  align-items: center;
  gap: var(--space-1);

  .nav-link {
    display: flex;
    align-items: center;
    gap: var(--space-2);
    padding: var(--space-2) var(--space-4);
    border-radius: var(--radius-sm);
    font-size: var(--text-sm);
    font-weight: var(--font-medium);
    color: var(--text-secondary);
    text-decoration: none;
    transition: all var(--duration-normal) var(--ease-default);

    &:hover {
      color: var(--text-primary);
      background: var(--bg-elevated);
    }

    &.active {
      color: var(--color-primary-light);
      background: rgba(99, 102, 241, 0.1);
    }
  }
}

.navbar-actions {
  display: flex;
  align-items: center;
  gap: var(--space-3);
}

.user-avatar-btn {
  display: flex;
  align-items: center;
  gap: var(--space-2);
  padding: var(--space-1) var(--space-3) var(--space-1) var(--space-1);
  border-radius: var(--radius-full);
  background: var(--bg-elevated);
  border: 1px solid var(--border-subtle);
  text-decoration: none;
  transition: all var(--duration-normal) var(--ease-default);

  &:hover {
    background: var(--bg-elevated-hover);
    border-color: var(--border-hover);
  }

  .avatar-img {
    width: 30px;
    height: 30px;
    border-radius: 50%;
    object-fit: cover;
  }

  .avatar-placeholder {
    width: 30px;
    height: 30px;
    border-radius: 50%;
    background: linear-gradient(135deg, var(--color-primary), var(--color-secondary));
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: var(--text-sm);
    font-weight: var(--font-bold);
    color: #fff;
  }

  .username-text {
    font-size: var(--text-sm);
    font-weight: var(--font-medium);
    color: var(--text-primary);
  }
}

.btn-logout {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 34px;
  height: 34px;
  border-radius: var(--radius-sm);
  color: var(--text-tertiary);
  transition: all var(--duration-normal) var(--ease-default);

  &:hover {
    color: var(--color-danger);
    background: rgba(239, 68, 68, 0.1);
  }
}

.btn-nav {
  padding: var(--space-2) var(--space-5);
  border-radius: var(--radius-sm);
  font-size: var(--text-sm);
  font-weight: var(--font-medium);
  text-decoration: none;
  transition: all var(--duration-normal) var(--ease-default);
}

.btn-login {
  color: var(--text-secondary);

  &:hover {
    color: var(--text-primary);
  }
}

.btn-register {
  background: linear-gradient(135deg, var(--color-primary), var(--color-secondary));
  color: #fff;

  &:hover {
    transform: scale(1.02);
    box-shadow: var(--shadow-glow);
  }
}

/* ── Main Content ── */
.main-content {
  flex: 1;
  padding-top: var(--space-8);
  padding-bottom: var(--space-16);
}

/* ── Footer ── */
.site-footer {
  border-top: 1px solid var(--border-subtle);
  padding: var(--space-8) 0;

  .footer-text {
    text-align: center;
    font-size: var(--text-sm);
    color: var(--text-tertiary);
  }
}

/* ── Route Transition ── */
.fade-slide-enter-active,
.fade-slide-leave-active {
  transition: all 0.3s var(--ease-default);
}

.fade-slide-enter-from {
  opacity: 0;
  transform: translateY(12px);
}

.fade-slide-leave-to {
  opacity: 0;
  transform: translateY(-12px);
}
</style>
