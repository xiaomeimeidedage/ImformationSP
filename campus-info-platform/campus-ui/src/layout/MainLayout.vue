<template>
  <div class="common-layout h-screen w-full bg-black/[0.96] text-white flex overflow-hidden">
    <!-- Sidebar -->
    <aside 
      class="h-full bg-black border-r border-white/[0.1] transition-all duration-300 flex flex-col relative z-50"
      :class="isCollapsed ? 'w-[64px]' : 'w-[240px]'"
    >
      <!-- Logo Area -->
      <div class="h-16 flex items-center justify-center border-b border-white/[0.1]">
        <div v-if="!isCollapsed" class="flex items-center gap-2">
          <!-- 替换为代表信息管理的数据连接/网络图标 -->
          <el-icon class="text-blue-500" :size="24"><DataAnalysis /></el-icon>
          <span class="font-bold text-lg tracking-wider bg-clip-text text-transparent bg-gradient-to-r from-neutral-100 to-neutral-400">
            CAMPUS
          </span>
        </div>
        <div v-else class="flex justify-center">
             <el-icon class="text-blue-500" :size="24"><DataAnalysis /></el-icon>
        </div>
      </div>

      <!-- Menu -->
      <nav class="flex-1 py-4 px-2 space-y-1 overflow-y-auto custom-scrollbar">
        <template v-for="item in menuItems" :key="item.path">
          <div 
            v-if="!item.hidden"
            @click="navigateTo(item.path)"
            class="group flex items-center px-3 py-3 rounded-lg text-sm font-medium transition-all duration-200 cursor-pointer select-none relative z-10"
            :class="[
              route.path === item.path 
                ? 'bg-white/[0.1] text-white shadow-[0_0_15px_rgba(255,255,255,0.1)]' 
                : 'text-neutral-400 hover:text-white hover:bg-white/[0.05]'
            ]"
          >
            <el-icon :size="20" class="transition-transform group-hover:scale-110">
              <component :is="item.icon" />
            </el-icon>
            <span v-if="!isCollapsed" class="ml-3 truncate">{{ item.title }}</span>
            
            <!-- Tooltip for collapsed mode -->
            <div v-if="isCollapsed" class="absolute left-14 bg-neutral-800 text-white text-xs px-2 py-1 rounded opacity-0 group-hover:opacity-100 transition-opacity pointer-events-none whitespace-nowrap z-50">
              {{ item.title }}
            </div>
          </div>
        </template>
      </nav>

      <!-- User Profile (Bottom) -->
      <div class="p-4 border-t border-white/[0.1]">
        <el-dropdown trigger="click" @command="handleCommand" class="w-full">
          <div class="flex items-center gap-3 cursor-pointer w-full">
            <div class="relative">
               <el-avatar :size="36" :src="userAvatar" class="bg-gradient-to-br from-indigo-500 to-purple-500 border border-white/[0.2]">
                  {{ (userInfo.realName || userInfo.username)?.charAt(0).toUpperCase() }}
               </el-avatar>
               <div class="absolute bottom-0 right-0 h-2.5 w-2.5 rounded-full border-2 border-black" 
                    :class="userInfo.role === 'ADMIN' ? 'bg-red-500' : (userInfo.role === 'TEACHER' ? 'bg-blue-500' : 'bg-green-500')">
               </div>
            </div>
            <div v-if="!isCollapsed" class="flex-1 min-w-0">
              <div class="flex items-center gap-2">
                <p class="text-sm font-medium text-white truncate">{{ userInfo.realName || userInfo.username }}</p>
                <el-tag size="small" effect="dark" 
                        :type="userInfo.role === 'ADMIN' ? 'danger' : (userInfo.role === 'TEACHER' ? 'primary' : 'success')"
                        class="scale-75 origin-left">
                  {{ roleName }}
                </el-tag>
              </div>
              <p class="text-xs text-neutral-500 truncate">ID: {{ userInfo.username }}</p>
            </div>
            <el-icon v-if="!isCollapsed" class="text-neutral-400"><CaretTop /></el-icon>
          </div>
          <template #dropdown>
            <el-dropdown-menu class="custom-dropdown">
              <el-dropdown-item command="profile">
                <div class="flex flex-col">
                  <span>个人中心</span>
                  <span class="text-xs text-neutral-500">当前身份: {{ roleName }}</span>
                </div>
              </el-dropdown-item>
              <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </aside>

    <!-- Main Content -->
    <main class="flex-1 flex flex-col min-w-0 bg-black/[0.96]">
      <!-- Header -->
      <header class="h-16 border-b border-white/[0.1] flex items-center justify-between px-6 bg-black/[0.5] backdrop-blur-sm sticky top-0 z-20">
        <div class="flex items-center gap-4">
          <button @click="toggleSidebar" class="text-neutral-400 hover:text-white transition-colors">
            <el-icon :size="20"><component :is="isCollapsed ? 'Expand' : 'Fold'" /></el-icon>
          </button>
          <el-breadcrumb separator="/" class="hidden md:block">
            <el-breadcrumb-item :to="{ path: '/' }"><span class="text-neutral-400 hover:text-white">首页</span></el-breadcrumb-item>
            <el-breadcrumb-item><span class="text-neutral-200">{{ currentRouteName }}</span></el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        
        <div class="flex items-center gap-4">
          <el-button 
            circle 
            class="bg-transparent border-white/[0.2] text-neutral-400 hover:text-white hover:bg-white/[0.1] relative"
            @click="router.push('/notifications')"
          >
            <el-icon><Bell /></el-icon>
            <div v-if="unreadCount > 0" class="absolute -top-1 -right-1 w-2.5 h-2.5 bg-red-500 rounded-full border border-black"></div>
          </el-button>
        </div>
      </header>

      <!-- Page Content -->
      <div class="flex-1 overflow-y-auto p-6 custom-scrollbar relative">
         <!-- Background Grid -->
         <div class="absolute inset-0 bg-grid-white/[0.02] pointer-events-none"></div>
         
         <div class="relative z-10 max-w-7xl mx-auto">
            <router-view v-slot="{ Component }">
              <transition name="fade-scale" mode="out-in">
                <component :is="Component" />
              </transition>
            </router-view>
         </div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { computed, ref, onMounted, onUnmounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { 
  HomeFilled, Reading, Compass, Trophy, Suitcase, Folder, Stamp, 
  Fold, Expand, Setting, Search, Bell, DataAnalysis, CaretTop,
  Notebook, Collection
} from '@element-plus/icons-vue'
import { getUnreadCount } from '@/api/notification'

const route = useRoute()
const router = useRouter()
const userInfo = ref({})
const isCollapsed = ref(false)
const unreadCount = ref(0)
let pollTimer = null

try {
  const storedInfo = localStorage.getItem('userInfo')
  if (storedInfo) {
    const parsed = JSON.parse(storedInfo)
    userInfo.value = parsed.userInfo || parsed
  }
} catch (e) {
  console.error('Error parsing userInfo:', e)
  userInfo.value = {}
}

const updateUnreadCount = async () => {
  try {
    const res = await getUnreadCount()
    // Check if res is the direct value (if interceptor returns res.data) or object
    // Based on request.js, it returns res (which is response.data).
    // So if response is { code: 200, data: 5 }, res is that object.
    if (res && typeof res.data === 'number') {
      unreadCount.value = res.data
    } else if (typeof res === 'number') {
      unreadCount.value = res
    } else {
      unreadCount.value = 0
    }
  } catch (e) {
    console.error('Failed to fetch unread count', e)
  }
}

watch(() => route.path, (newPath) => {
  if (newPath === '/notifications') {
    unreadCount.value = 0
  } else {
    // Optionally update count when navigating to other pages
    updateUnreadCount()
  }
})

onMounted(() => {
  updateUnreadCount()
  // Poll every 30 seconds
  pollTimer = setInterval(updateUnreadCount, 30000)
})

onUnmounted(() => {
  if (pollTimer) clearInterval(pollTimer)
})

const canManage = computed(() => userInfo.value.role === 'TEACHER' || userInfo.value.role === 'ADMIN')
const roleName = computed(() => {
  const map = { 'STUDENT': '学生', 'TEACHER': '教师', 'ADMIN': '管理员' }
  return map[userInfo.value.role] || '用户'
})

const currentRouteName = computed(() => route.meta.title || route.name)

const userAvatar = computed(() => {
  if (userInfo.value.avatar && typeof userInfo.value.avatar === 'string') {
      if (userInfo.value.avatar.startsWith('http')) return userInfo.value.avatar
      return `http://localhost:8081/uploads/${userInfo.value.avatar}`
  }
  return ''
})

const menuItems = computed(() => [
  { path: '/', title: '首页概览', icon: 'HomeFilled' },
  { path: '/courses', title: '课程管理', icon: 'Collection' },
  { path: '/assignments', title: '作业管理', icon: 'Notebook' },
  { path: '/materials', title: '课程资料', icon: 'Reading' },
  { path: '/resources', title: '学术导航', icon: 'Compass' },
  { path: '/works', title: '优秀作品', icon: 'Trophy' },
  { path: '/opportunities', title: '竞赛实习', icon: 'Suitcase' },
  { path: '/projects', title: '项目协作', icon: 'Folder' },
  { path: '/audit', title: '审核中心', icon: 'Stamp', hidden: !canManage.value },
])

const toggleSidebar = () => {
  isCollapsed.value = !isCollapsed.value
}

const navigateTo = (path) => {
  console.log('Navigating to:', path)
  router.push(path).catch(err => {
    console.error('Navigation error:', err)
  })
}

const handleCommand = async (command) => {
  if (command === 'logout') {
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
    await router.push('/login')
    // Force reload to clear state completely
    window.location.reload()
  } else if (command === 'profile') {
    router.push('/profile').catch(err => {
      // Ignore NavigationDuplicated error
      if (err.name !== 'NavigationDuplicated') {
        console.error(err)
      }
    })
  }
}
</script>

<style scoped>
/* Custom Scrollbar */
.custom-scrollbar::-webkit-scrollbar {
  width: 6px;
  height: 6px;
}
.custom-scrollbar::-webkit-scrollbar-track {
  background: transparent;
}
.custom-scrollbar::-webkit-scrollbar-thumb {
  background: rgba(255, 255, 255, 0.1);
  border-radius: 3px;
}
.custom-scrollbar::-webkit-scrollbar-thumb:hover {
  background: rgba(255, 255, 255, 0.2);
}

/* Transitions */
.fade-scale-enter-active,
.fade-scale-leave-active {
  transition: all 0.3s ease;
}
.fade-scale-enter-from {
  opacity: 0;
  transform: scale(0.98) translateY(10px);
}
.fade-scale-leave-to {
  opacity: 0;
  transform: scale(0.98) translateY(-10px);
}

/* Element Plus Overrides for Dark Mode */
:deep(.el-breadcrumb__inner) {
  color: inherit !important;
}
</style>