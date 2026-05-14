<template>
  <div class="h-full flex flex-col gap-6 p-6 overflow-hidden">
    <!-- Top Row: Hero + Stats -->
    <div class="flex flex-col md:flex-row gap-6 h-[40%] min-h-[300px] shrink-0">
      <!-- Hero Section (66%) -->
      <div class="flex-[2] relative rounded-3xl overflow-hidden bg-neutral-900 border border-white/[0.1] p-8 md:p-12 flex flex-col justify-center group">
        <!-- Animated Background -->
        <div class="absolute inset-0 bg-gradient-to-r from-indigo-500/20 via-purple-500/20 to-pink-500/20 animate-gradient-xy opacity-50 group-hover:opacity-80 transition-opacity duration-700"></div>
        <div class="absolute top-0 right-0 -mt-20 -mr-20 w-80 h-80 bg-blue-500/30 rounded-full blur-3xl animate-pulse"></div>
        <div class="absolute bottom-0 left-0 -mb-20 -ml-20 w-80 h-80 bg-purple-500/30 rounded-full blur-3xl animate-pulse" style="animation-delay: 1s;"></div>
        
        <div class="relative z-10 max-w-2xl">
            <div class="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-white/[0.1] border border-white/[0.1] text-xs font-medium text-neutral-400 mb-6 backdrop-blur-md">
              <span class="w-2 h-2 rounded-full bg-green-500 animate-pulse"></span>
              {{ currentDate }}
            </div>
            
            <h1 class="text-4xl md:text-6xl font-bold text-white mb-6 leading-tight tracking-tight">
              {{ greeting }}，<br />
              <span class="bg-clip-text text-transparent bg-gradient-to-r from-indigo-400 via-purple-400 to-pink-400">
                {{ userInfo.realName || userInfo.username }}
              </span>
            </h1>
            
            <div class="text-lg text-neutral-400 h-8 mb-8 flex items-center">
               <span class="w-1 h-6 bg-indigo-500 mr-3 rounded-full"></span>
               {{ welcomeMessage }}
            </div>

          <div class="flex gap-4 mt-auto">
            <button 
              @click="$router.push('/projects')"
              class="px-8 py-3 bg-white text-black font-bold rounded-xl hover:bg-neutral-200 hover:scale-105 active:scale-95 transition-all shadow-[0_0_20px_rgba(255,255,255,0.3)] flex items-center gap-2"
            >
              <el-icon><Folder /></el-icon>
              开始协作
            </button>
            <button 
              @click="$router.push('/notifications')"
              class="px-8 py-3 bg-white/[0.1] text-white font-medium rounded-xl hover:bg-white/[0.2] hover:scale-105 active:scale-95 transition-all backdrop-blur-md border border-white/[0.1] flex items-center gap-2 relative"
            >
              <el-icon><Bell /></el-icon>
              消息中心
              <span v-if="unreadCount > 0" class="absolute -top-1 -right-1 w-3 h-3 bg-red-500 rounded-full border border-black animate-pulse"></span>
            </button>
          </div>
        </div>
      </div>

      <!-- Stats Grid (33%) -->
      <div class="flex-1 grid grid-cols-2 gap-4 h-full">
        <div 
          v-for="(stat, index) in stats" 
          :key="index"
          class="relative rounded-2xl bg-neutral-900 border border-white/[0.1] p-5 flex flex-col justify-between group hover:border-white/[0.2] transition-colors overflow-hidden"
        >
          <div class="absolute inset-0 bg-gradient-to-br from-white/[0.03] to-transparent opacity-0 group-hover:opacity-100 transition-opacity"></div>
          
          <div class="flex justify-between items-start relative z-10">
            <div class="p-2.5 rounded-xl bg-neutral-800 text-white border border-white/[0.05] group-hover:scale-110 transition-transform">
              <el-icon :size="20"><component :is="stat.icon" /></el-icon>
            </div>
            <div class="text-[10px] font-bold text-neutral-400 uppercase tracking-wider bg-neutral-800 px-2 py-1 rounded-md">{{ stat.label }}</div>
          </div>
          
          <div class="relative z-10">
            <div class="text-3xl font-bold text-white mb-1 group-hover:text-indigo-400 transition-colors">
              <TypewriterEffect :text="String(stat.value)" />
            </div>
            <div class="text-xs text-neutral-400 font-medium">{{ stat.title }}</div>
          </div>
          
          <!-- Decorative Blur -->
          <div class="absolute -right-4 -bottom-4 w-20 h-20 rounded-full blur-2xl opacity-20 transition-opacity group-hover:opacity-40" :class="`bg-${stat.color}-500`"></div>
        </div>
      </div>
    </div>

    <!-- Bottom Row: Modules + Assignments -->
    <div class="flex flex-col md:flex-row gap-6 flex-1 min-h-0">
      <!-- Modules Grid (66%) -->
      <div class="flex-[2] flex flex-col bg-neutral-900/50 border border-white/[0.05] rounded-3xl p-6 backdrop-blur-sm">
        <div class="flex items-center gap-3 mb-4 shrink-0">
          <div class="p-1.5 bg-indigo-500/20 rounded-lg">
            <el-icon class="text-indigo-400" :size="24"><Menu /></el-icon>
          </div>
          <h3 class="text-xl font-bold text-white">快速导航</h3>
        </div>
        
        <div class="grid grid-cols-2 md:grid-cols-4 gap-4 flex-1 overflow-y-auto custom-scrollbar pr-2 pt-2">
          <div 
            v-for="module in modules" 
            :key="module.path"
            @click="$router.push(module.path)"
            class="group cursor-pointer relative rounded-xl bg-neutral-900 border border-white/[0.1] p-5 transition-all duration-300 hover:-translate-y-1 hover:shadow-lg hover:border-white/[0.2] flex flex-col active:scale-95"
          >
            <div class="absolute inset-0 bg-gradient-to-br opacity-0 group-hover:opacity-10 transition-opacity duration-500" :class="module.gradient"></div>
            
            <div class="mb-4 p-3 w-fit rounded-xl bg-neutral-800 text-neutral-300 group-hover:text-white group-hover:bg-neutral-700 transition-colors">
              <el-icon :size="28"><component :is="module.icon" /></el-icon>
            </div>
            
            <div class="mt-auto">
              <h4 class="text-lg font-bold text-white mb-2 group-hover:text-indigo-300 transition-colors">{{ module.title }}</h4>
              <p class="text-sm text-neutral-400 leading-relaxed line-clamp-2 group-hover:text-neutral-300">{{ module.desc }}</p>
            </div>
          </div>
        </div>
      </div>

      <!-- Upcoming Assignments (33%) -->
      <div class="flex-1 flex flex-col bg-neutral-900/50 border border-white/[0.05] rounded-3xl p-6 backdrop-blur-sm min-w-[300px]">
        <div class="flex items-center justify-between mb-4 shrink-0">
          <div class="flex items-center gap-3">
            <div class="p-1.5 bg-pink-500/20 rounded-lg">
              <el-icon class="text-pink-400" :size="24"><Calendar /></el-icon>
            </div>
            <h3 class="text-xl font-bold text-white">待办事项</h3>
          </div>
          <button @click="$router.push('/assignments')" class="text-sm text-neutral-400 hover:text-white transition-colors">全部 ></button>
        </div>

        <div class="flex-1 overflow-y-auto custom-scrollbar space-y-3 pr-2">
          <div v-if="loadingAssignments" class="space-y-3 pr-2">
            <div v-for="n in 3" :key="n" class="p-3 rounded-xl bg-neutral-900 border border-white/[0.1] flex gap-3 animate-pulse">
              <div class="w-12 h-12 rounded-lg bg-neutral-800 shrink-0"></div>
              <div class="flex-1 min-w-0 flex flex-col justify-center gap-2">
                <div class="h-4 w-3/4 bg-neutral-800 rounded"></div>
                <div class="h-3 w-1/2 bg-neutral-800 rounded"></div>
              </div>
            </div>
          </div>
          <div v-else-if="errorAssignments" class="h-full flex flex-col items-center justify-center text-neutral-500 text-sm opacity-80 gap-2">
             <el-icon :size="32" class="text-red-400 opacity-80"><Warning /></el-icon>
             <p>数据加载失败</p>
             <button @click="fetchAssignments" class="px-3 py-1 bg-neutral-800 hover:bg-neutral-700 text-neutral-300 rounded-md text-xs transition-colors border border-white/[0.1]">
               点击重试
             </button>
          </div>
          <div v-else-if="upcomingAssignments.length === 0" class="h-full flex flex-col items-center justify-center text-neutral-500 text-sm opacity-60">
             <el-icon :size="40" class="mb-2"><Checked /></el-icon>
             <p>暂无待办作业</p>
          </div>
          
          <div v-else
            v-for="task in upcomingAssignments" 
            :key="task.id"
            @click="task.type === 'audit' ? $router.push('/audit') : $router.push(`/assignments`)"
            class="group p-3 rounded-xl bg-neutral-900 border border-white/[0.1] hover:bg-neutral-800 transition-colors cursor-pointer flex gap-3 active:scale-95"
          >
            <div class="flex flex-col items-center justify-center w-12 h-12 rounded-lg bg-neutral-800 border border-white/[0.05] shrink-0 group-hover:border-indigo-500/50 transition-colors">
               <span class="text-xs text-neutral-400">{{ formatMonth(task.deadline || task.createTime) }}</span>
               <span class="text-lg font-bold text-white">{{ formatDay(task.deadline || task.createTime) }}</span>
            </div>
            
            <div class="flex-1 min-w-0">
              <h4 class="text-sm font-bold text-white truncate group-hover:text-indigo-400 transition-colors">{{ task.title }}</h4>
              <div class="flex items-center gap-2 mt-1">
                 <el-tag size="small" effect="dark" class="scale-90 origin-left border-none bg-white/[0.1]">{{ task.source }}</el-tag>
                 <span v-if="task.type === 'audit'" class="text-[10px] text-yellow-400 flex items-center gap-0.5">
                   <el-icon><Stamp /></el-icon> 待审核
                 </span>
                 <span v-else-if="isUrgent(task.deadline)" class="text-[10px] text-red-400 flex items-center gap-0.5">
                   <el-icon><Warning /></el-icon> 即将截止
                 </span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, ref, onMounted } from 'vue'
import { 
  Reading, Compass, Trophy, Suitcase, Folder, Stamp, ArrowRight,
  Collection, Notebook, Menu, Bell, Calendar, Loading, Checked, Warning
} from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import 'dayjs/locale/zh-cn'
import { getDashboardStats } from '@/api/dashboard'
import { getUnreadCount } from '@/api/notification'
import { listAssignments } from '@/api/assignment'
import { getMyCourses, listCourses } from '@/api/course'
import { listProjectsForAudit } from '@/api/project'
import { listWorks } from '@/api/work'
import TypewriterEffect from '@/components/TypewriterEffect.vue'

const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}').userInfo || {}
const isLoggedIn = computed(() => !!localStorage.getItem('token'))
const currentDate = dayjs().format('YYYY年MM月DD日 dddd')
const unreadCount = ref(0)
const upcomingAssignments = ref([])
const loadingAssignments = ref(false)
const errorAssignments = ref(false)
const courses = ref([])
const pendingAudits = ref([])

const greeting = computed(() => {
  const hour = dayjs().hour()
  if (hour >= 5 && hour < 12) return '早安'
  if (hour >= 12 && hour < 14) return '中午好'
  if (hour >= 14 && hour < 18) return '下午好'
  if (hour >= 18 && hour < 22) return '晚上好'
  return '深夜好'
})

const welcomeMessage = computed(() => {
  const name = userInfo.realName || userInfo.username || ''
  let title = '同学'
  if (userInfo.role === 'TEACHER') title = '老师'
  else if (userInfo.role === 'ADMIN') title = '管理员'
  
  return `欢迎回到信息管理与信息系统一体化服务平台。`
})

const canManage = computed(() => userInfo.role === 'TEACHER' || userInfo.role === 'ADMIN')

const stats = ref([
  { title: '课程资料', value: '0', icon: Reading, label: 'Materials', color: 'blue' },
  { title: '优秀作品', value: '0', icon: Trophy, label: 'Works', color: 'yellow' },
  { title: '活跃项目', value: '0', icon: Folder, label: 'Projects', color: 'green' },
  { title: '实习机会', value: '0', icon: Suitcase, label: 'Jobs', color: 'red' },
])

const formatMonth = (date) => dayjs(date).format('MM月')
const formatDay = (date) => dayjs(date).format('DD')
const isUrgent = (date) => dayjs(date).diff(dayjs(), 'day') <= 3 && dayjs(date).isAfter(dayjs())

const getCourseName = (id) => {
    const c = courses.value.find(x => x.id === id)
    return c ? c.name : '未知课程'
}

onMounted(async () => {
  if (isLoggedIn.value) {
    // 1. Dashboard Stats
    try {
      const res = await getDashboardStats()
      if (res && res.code === 200) {
        const data = res.data || {}
        stats.value[0].value = data.materialCount || 0
        stats.value[1].value = data.workCount || 0
        stats.value[2].value = data.projectCount || 0
        stats.value[3].value = data.opportunityCount || 0
      } else if (res && res.data) { // fallback
         const data = res.data
         stats.value[0].value = data.materialCount || 0
         stats.value[1].value = data.workCount || 0
         stats.value[2].value = data.projectCount || 0
         stats.value[3].value = data.opportunityCount || 0
      }
    } catch (error) {
      console.error('Failed to fetch stats:', error)
    }

    // 2. Unread Count
    try {
        const res = await getUnreadCount()
        if (res && typeof res.data === 'number') {
          unreadCount.value = res.data
        } else if (typeof res === 'number') {
          unreadCount.value = res
        }
    } catch (e) { console.error(e) }

    // 3. Upcoming Assignments & Pending Audits
    fetchAssignments()
  }
})

const fetchAssignments = async () => {
    loadingAssignments.value = true
    errorAssignments.value = false
    try {
        // Fetch pending audits if teacher/admin
        if (canManage.value) {
            const [pRes, wRes] = await Promise.all([
                listProjectsForAudit({ status: 0 }).catch(() => ({ data: [] })),
                listWorks({ status: 0 }).catch(() => ({ data: [] }))
            ])
            
            const projects = (pRes && pRes.data) ? pRes.data.map(p => ({
                id: p.id,
                title: `项目审核: ${p.name}`,
                deadline: p.createTime, // Use createTime as 'deadline' for sorting
                type: 'audit',
                source: '项目协作'
            })) : []
            
            const works = (wRes && wRes.data) ? wRes.data.map(w => ({
                id: w.id,
                title: `作品审核: ${w.title}`,
                deadline: w.createTime,
                type: 'audit',
                source: '优秀作品'
            })) : []
            
            pendingAudits.value = [...projects, ...works]
        }

        // Fetch courses first
        let cRes
        if (userInfo.role === 'ADMIN') cRes = await listCourses()
        else cRes = await getMyCourses()
        
        if (cRes && cRes.code === 200) courses.value = cRes.data || []
        else if (Array.isArray(cRes)) courses.value = cRes
        
        // Fetch assignments for all courses
        let allAssignments = []
        if (courses.value.length > 0) {
            const promises = courses.value.map(c => listAssignments({ courseId: c.id })
                .then(res => (res && res.code === 200) ? res.data : (Array.isArray(res) ? res : []))
                .catch(() => [])
            )
            const results = await Promise.all(promises)
            allAssignments = results.flat().filter(a => a && !a.deleted && a.status === 'PUBLISHED')
                .filter(a => dayjs(a.deadline).isAfter(dayjs()))
                .filter(a => !a.isSubmitted)
                .map(a => ({
                    ...a,
                    type: 'assignment',
                    source: getCourseName(a.courseId)
                }))
        }
        
        // Combine and sort
        const combined = [...pendingAudits.value, ...allAssignments]
        upcomingAssignments.value = combined
            .sort((a, b) => {
                // For audits, older is more urgent (FIFO). For assignments, closer deadline is more urgent.
                // Let's just sort by date ascending (earliest date first)
                return new Date(a.deadline || a.createTime) - new Date(b.deadline || b.createTime)
            })
            .slice(0, 10)
            
    } catch (e) {
        console.error('Failed to fetch data:', e)
        errorAssignments.value = true
    } finally {
        loadingAssignments.value = false
    }
}

const modules = computed(() => {
  const list = [
    { 
      title: '课程管理', 
      desc: '管理课程与学生', 
      path: '/courses', 
      icon: Collection,
      gradient: 'from-blue-600 to-indigo-600' 
    },
    { 
      title: '作业管理', 
      desc: '发布与提交作业', 
      path: '/assignments', 
      icon: Notebook,
      gradient: 'from-violet-600 to-purple-600' 
    },
    { 
      title: '课程资料', 
      desc: '下载课件与资料', 
      path: '/materials', 
      icon: Reading,
      gradient: 'from-cyan-500 to-blue-500' 
    },
    { 
      title: '学术导航', 
      desc: '常用学术资源链接', 
      path: '/resources', 
      icon: Compass,
      gradient: 'from-emerald-500 to-teal-500' 
    },
    { 
      title: '优秀作品', 
      desc: '浏览优秀毕设', 
      path: '/works', 
      icon: Trophy,
      gradient: 'from-amber-500 to-orange-500' 
    },
    { 
      title: '竞赛实习', 
      desc: '竞赛与招聘信息', 
      path: '/opportunities', 
      icon: Suitcase,
      gradient: 'from-rose-500 to-pink-500' 
    },
    { 
      title: '项目协作', 
      desc: '组队与项目管理', 
      path: '/projects', 
      icon: Folder,
      gradient: 'from-indigo-500 to-violet-500' 
    }
  ]
  
  if (canManage.value) {
    list.push({ 
      title: '审核中心', 
      desc: '内容审核管理', 
      path: '/audit', 
      icon: Stamp,
      gradient: 'from-neutral-600 to-neutral-800' 
    })
  }
  
  return list
})
</script>

<style scoped>
/* Add specific styles if needed, but Tailwind covers most */
</style>