<template>
  <el-container class="main-layout">
    <!-- 侧边栏 -->
    <el-aside :width="isCollapse ? '64px' : '220px'" class="sidebar">
      <div class="logo">
        <img src="@/assets/logo.svg" alt="Logo" class="logo-img" />
        <span v-show="!isCollapse" class="logo-text">OA办公系统</span>
      </div>
      <el-scrollbar>
        <el-menu
          :default-active="activeMenu"
          :collapse="isCollapse"
          :collapse-transition="false"
          background-color="#304156"
          text-color="#bfcbd9"
          active-text-color="#409EFF"
          router
        >
          <template v-for="route in menuList" :key="route.path">
            <!-- 有子菜单 -->
            <el-sub-menu v-if="route.children && route.children.length > 1" :index="route.path">
              <template #title>
                <el-icon><component :is="route.meta?.icon || 'Menu'" /></el-icon>
                <span>{{ route.meta?.title }}</span>
              </template>
              <el-menu-item
                v-for="child in route.children"
                :key="child.path"
                :index="child.path"
              >
                <el-icon><component :is="child.meta?.icon || 'Menu'" /></el-icon>
                <span>{{ child.meta?.title }}</span>
              </el-menu-item>
            </el-sub-menu>
            <!-- 单个菜单 -->
            <el-menu-item v-else-if="route.children && route.children.length === 1" :index="route.children[0].path">
              <el-icon><component :is="route.children[0].meta?.icon || route.meta?.icon || 'Menu'" /></el-icon>
              <span>{{ route.children[0].meta?.title || route.meta?.title }}</span>
            </el-menu-item>
            <!-- 无子菜单 -->
            <el-menu-item v-else :index="route.path">
              <el-icon><component :is="route.meta?.icon || 'Menu'" /></el-icon>
              <span>{{ route.meta?.title }}</span>
            </el-menu-item>
          </template>
        </el-menu>
      </el-scrollbar>
    </el-aside>

    <!-- 主体内容 -->
    <el-container class="main-container">
      <!-- 顶部导航 -->
      <el-header class="header">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="toggleCollapse">
            <component :is="isCollapse ? 'Expand' : 'Fold'" />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item v-for="item in breadcrumb" :key="item.path">
              {{ item.meta?.title }}
            </el-breadcrumb-item>
          </el-breadcrumb>
        </div>

        <div class="header-right">
          <!-- 消息通知 -->
          <el-badge :value="unreadCount" :hidden="unreadCount === 0" class="message-badge">
            <el-icon class="header-icon" @click="goMessage">
              <Bell />
            </el-icon>
          </el-badge>

          <!-- 暗色模式切换 -->
          <el-tooltip :content="isDark ? '切换到浅色模式' : '切换到暗色模式'" placement="bottom">
            <el-icon class="header-icon" @click="toggleDark">
              <component :is="isDark ? 'Sunny' : 'Moon'" />
            </el-icon>
          </el-tooltip>

          <!-- 主题设置 -->
          <el-tooltip content="主题设置" placement="bottom">
            <el-icon class="header-icon" @click="showThemeSettings = true">
              <Setting />
            </el-icon>
          </el-tooltip>

          <!-- 用户下拉菜单 -->
          <el-dropdown @command="handleCommand">
            <div class="user-info">
              <el-avatar :size="32" :src="userStore.avatar || defaultAvatar">
                {{ userStore.realName?.charAt(0) }}
              </el-avatar>
              <span class="user-name">{{ userStore.realName }}</span>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>个人中心
                </el-dropdown-item>
                <el-dropdown-item command="password">
                  <el-icon><Lock /></el-icon>修改密码
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <!-- 内容区域 -->
      <el-main class="main">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>

    <!-- 主题设置抽屉 -->
    <ThemeSettings v-model="showThemeSettings" />
  </el-container>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessageBox } from 'element-plus'
import { useDark, useToggle } from '@vueuse/core'
import ThemeSettings from '@/components/ThemeSettings.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

// 主题设置抽屉
const showThemeSettings = ref(false)

// 暗色模式
const isDark = useDark()
const toggleDark = useToggle(isDark)

// 默认头像
const defaultAvatar = 'data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHZpZXdCb3g9IjAgMCAxMDAgMTAwIj48Y2lyY2xlIGN4PSI1MCIgY3k9IjUwIiByPSI1MCIgZmlsbD0iIzQwOWVmZiIvPjx0ZXh0IHg9IjUwIiB5PSI2NSIgZm9udC1zaXplPSI0MCIgZmlsbD0iI2ZmZiIgdGV4dC1hbmNob3I9Im1pZGRsZSI+5aSqPC90ZXh0Pjwvc3ZnPg=='

// 侧边栏折叠
const isCollapse = ref(false)
const toggleCollapse = () => {
  isCollapse.value = !isCollapse.value
}

// 当前激活菜单
const activeMenu = computed(() => route.path)

// 面包屑
const breadcrumb = computed(() => {
  const matched = route.matched.filter(item => item.meta?.title)
  return matched
})

// 未读消息数
const unreadCount = ref(0)

// 菜单列表（根据权限过滤）
const menuList = computed(() => {
  const routes = router.options.routes
  const permissions = userStore.permissions
  const isAdmin = userStore.isAdmin

  // 递归过滤菜单
  const filterMenu = (routes) => {
    return routes
      .filter(route => {
        // 排除登录页和404页
        if (route.path === '/login' || route.path === '/:pathMatch(.*)*') {
          return false
        }
        // 检查权限
        if (route.meta?.permission) {
          // 管理员拥有所有权限
          if (isAdmin) return true
          // 检查用户是否有该权限
          return permissions.includes(route.meta.permission)
        }
        // 没有权限要求的菜单默认显示
        return true
      })
      .map(route => {
        // 递归处理子菜单
        if (route.children && route.children.length > 0) {
          const filteredChildren = filterMenu(route.children.map(child => ({
            ...child,
            path: route.path === '/' ? '/' + child.path : route.path + '/' + child.path
          })))
          return {
            ...route,
            children: filteredChildren
          }
        }
        return route
      })
      .filter(route => {
        // 如果子菜单全部被过滤掉，则隐藏父菜单
        if (route.children && route.children.length === 0) {
          return false
        }
        return true
      })
  }

  return filterMenu(routes)
})

// 跳转消息中心
const goMessage = () => {
  router.push('/office/message')
}

// 下拉菜单命令
const handleCommand = (command) => {
  switch (command) {
    case 'profile':
      router.push('/profile/info')
      break
    case 'password':
      router.push('/profile/password')
      break
    case 'logout':
      ElMessageBox.confirm('确定要退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        userStore.logout()
      })
      break
  }
}
</script>

<style lang="scss" scoped>
@use '@/assets/styles/variables' as *;

.main-layout {
  height: 100vh;
}

.sidebar {
  background: $sidebar-bg;
  transition: width 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  overflow: hidden;
  box-shadow: 2px 0 8px rgba(0, 0, 0, 0.15);

  .logo {
    height: $header-height;
    display: flex;
    align-items: center;
    justify-content: center;
    background: rgba(255, 255, 255, 0.05);
    border-bottom: 1px solid rgba(255, 255, 255, 0.1);

    .logo-img {
      width: 36px;
      height: 36px;
      filter: brightness(1.2);
    }

    .logo-text {
      margin-left: 12px;
      font-size: 18px;
      font-weight: 600;
      color: $sidebar-active-text;
      white-space: nowrap;
      letter-spacing: 1px;
    }
  }

  :deep(.el-menu) {
    border-right: none;
    background: transparent;

    .el-menu-item,
    .el-sub-menu__title {
      color: $sidebar-text;
      transition: $transition-base;

      &:hover {
        background-color: rgba(255, 255, 255, 0.08);
        color: $sidebar-active-text;
      }

      .el-icon {
        color: inherit;
      }
    }

    .el-menu-item.is-active {
      background: linear-gradient(90deg, rgba($primary-color, 0.4) 0%, rgba($primary-color, 0.1) 100%);
      color: $sidebar-active-text;
      border-right: 3px solid $primary-light;
    }

    .el-sub-menu.is-active > .el-sub-menu__title {
      color: $sidebar-active-text;
    }
  }
}

.main-container {
  background-color: $bg-page;
}

.header {
  height: $header-height;
  background-color: $bg-white;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 $spacing-lg;
  position: relative;
  z-index: 10;

  .header-left {
    display: flex;
    align-items: center;

    .collapse-btn {
      font-size: 20px;
      cursor: pointer;
      margin-right: 15px;
      color: $text-secondary;
      transition: $transition-fast;
      padding: 8px;
      border-radius: $border-radius-base;

      &:hover {
        background-color: $bg-base;
        color: $primary-color;
      }
    }

    :deep(.el-breadcrumb) {
      font-size: $font-size-base;
    }
  }

  .header-right {
    display: flex;
    align-items: center;

    .message-badge {
      margin-right: 20px;
    }

    .header-icon {
      font-size: 20px;
      cursor: pointer;
      color: $text-secondary;
      transition: $transition-fast;
      padding: 8px;
      border-radius: $border-radius-base;

      &:hover {
        background-color: $bg-base;
        color: $primary-color;
      }
    }

    .user-info {
      display: flex;
      align-items: center;
      cursor: pointer;
      padding: 6px 12px;
      border-radius: $border-radius-round;
      transition: $transition-fast;

      &:hover {
        background-color: $bg-base;
      }

      :deep(.el-avatar) {
        border: 2px solid $primary-light;
      }

      .user-name {
        margin: 0 10px;
        color: $text-regular;
        font-weight: 500;
      }
    }
  }
}

.main {
  padding: $spacing-md;
  overflow-y: auto;
  min-height: calc(100vh - #{$header-height});
}

// 过渡动画
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease, transform 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}
</style>
