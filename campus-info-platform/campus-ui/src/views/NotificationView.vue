<template>
  <div class="space-y-6">
    <h2 class="text-2xl font-bold text-white flex items-center gap-2">
      <el-icon class="text-indigo-500"><Bell /></el-icon>
      消息中心
    </h2>

    <!-- Tabs -->
    <div class="flex gap-4 border-b border-white/[0.1]">
      <button 
        v-for="tab in tabs" 
        :key="tab.value"
        @click="activeTab = tab.value"
        class="px-4 py-2 text-sm font-medium transition-colors border-b-2"
        :class="activeTab === tab.value ? 'text-indigo-400 border-indigo-400' : 'text-neutral-400 border-transparent hover:text-white'"
      >
        {{ tab.label }}
      </button>
    </div>

    <!-- System Notifications -->
    <div v-if="activeTab === 'notifications'" v-loading="loading" class="min-h-[200px] space-y-4">
      <div v-if="notifications.length > 0" class="space-y-4">
        <div 
          v-for="item in notifications" 
          :key="item.id"
          class="bg-neutral-900 border border-white/[0.1] rounded-xl p-6"
          :class="{'opacity-60': item.isRead}"
        >
          <div class="flex justify-between items-start gap-4">
            <div>
              <div class="flex items-center gap-2 mb-2">
                <span class="font-bold text-white">{{ item.title }}</span>
                <span v-if="!item.isRead" class="w-2 h-2 bg-red-500 rounded-full"></span>
              </div>
              <p class="text-neutral-400 text-sm mb-2">{{ item.content }}</p>
              <div class="text-xs text-neutral-500">
                {{ formatDate(item.createTime) }}
              </div>
            </div>
            <div class="shrink-0">
               <el-tag size="small" :type="getNotificationType(item.type)">{{ item.type }}</el-tag>
            </div>
          </div>
        </div>
      </div>
      <div v-else class="flex flex-col items-center justify-center py-20 text-neutral-500">
        <el-icon :size="40" class="mb-4 opacity-50"><Bell /></el-icon>
        <p>暂无系统通知</p>
      </div>
    </div>

    <!-- Application List -->
    <div v-if="activeTab === 'applications'" v-loading="loading" class="min-h-[200px] space-y-4">
      <div v-if="applications.length > 0" class="space-y-4">
        <div 
          v-for="app in applications" 
          :key="app.id"
          class="bg-neutral-900 border border-white/[0.1] rounded-xl p-6"
        >
          <div class="flex flex-col md:flex-row justify-between gap-4">
            <div>
              <div class="flex items-center gap-2 mb-2">
                <span class="font-bold text-white">{{ app.realName || app.real_name || app.username }}</span>
                <span class="text-neutral-400">申请加入项目</span>
                <span class="font-bold text-indigo-400">《{{ app.projectName || app.project_name }}》</span>
              </div>
              <p class="text-neutral-400 text-sm bg-neutral-800 p-3 rounded-lg border border-white/[0.05]">
                {{ app.message || '（无留言）' }}
              </p>
              <div class="text-xs text-neutral-500 mt-2">
                申请时间：{{ formatDate(app.createTime || app.create_time) }}
              </div>
            </div>
            <div class="flex items-center gap-2">
              <button 
                @click="handleApprove(app, true)"
                class="px-4 py-2 bg-green-600 hover:bg-green-500 text-white rounded-lg transition-colors text-sm"
              >
                同意
              </button>
              <button 
                @click="handleApprove(app, false)"
                class="px-4 py-2 bg-red-600 hover:bg-red-500 text-white rounded-lg transition-colors text-sm"
              >
                拒绝
              </button>
            </div>
          </div>
        </div>
      </div>
      <div v-else class="flex flex-col items-center justify-center py-20 text-neutral-500">
        <el-icon :size="40" class="mb-4 opacity-50"><Folder /></el-icon>
        <p>暂无待处理申请</p>
      </div>
    </div>

    <!-- My Applications -->
    <div v-if="activeTab === 'my'" v-loading="loading" class="min-h-[200px] space-y-4">
      <div v-if="myApplications.length > 0" class="space-y-4">
        <div 
          v-for="app in myApplications" 
          :key="app.id"
          class="bg-neutral-900 border border-white/[0.1] rounded-xl p-6"
        >
          <div class="flex flex-col md:flex-row justify-between gap-4">
            <div>
              <div class="flex items-center gap-2 mb-2">
                <span class="text-neutral-400">申请加入项目</span>
                <span class="font-bold text-white">《{{ app.projectName || app.project_name }}》</span>
              </div>
              <div class="text-xs text-neutral-500 mt-2">
                申请时间：{{ formatDate(app.createTime || app.create_time) }}
              </div>
            </div>
            <div>
              <span 
                class="px-3 py-1 rounded text-xs font-medium border"
                :class="getStatusClass(app.status)"
              >
                {{ getStatusText(app.status) }}
              </span>
            </div>
          </div>
        </div>
      </div>
      <div v-else class="flex flex-col items-center justify-center py-20 text-neutral-500">
        <el-icon :size="40" class="mb-4 opacity-50"><Folder /></el-icon>
        <p>暂无申请记录</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { Bell, Folder } from '@element-plus/icons-vue'
import { getReceivedApplications, getMyApplications, approveApplication } from '@/api/project-application'
import { listMyNotifications, readAllNotifications } from '@/api/notification'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'

const activeTab = ref('notifications')
const loading = ref(false)
const applications = ref([])
const myApplications = ref([])
const notifications = ref([])

const tabs = [
  { label: '系统通知', value: 'notifications' },
  { label: '待处理申请', value: 'applications' },
  { label: '我的申请', value: 'my' }
]

const fetchData = async () => {
  loading.value = true
  try {
    if (activeTab.value === 'notifications') {
      const res = await listMyNotifications()
      notifications.value = (res && res.data) ? res.data : []
      // Mark as read after fetching
      if (notifications.value.length > 0) {
        readAllNotifications().catch(console.error)
      }
    } else if (activeTab.value === 'applications') {
      const res = await getReceivedApplications()
      applications.value = (res && res.data) ? res.data : []
    } else {
      const res = await getMyApplications()
      myApplications.value = (res && res.data) ? res.data : []
    }
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

watch(activeTab, () => {
  fetchData()
})

const handleApprove = async (app, approved) => {
  try {
    await approveApplication({
      applicationId: app.id,
      approved
    })
    ElMessage.success(approved ? '已通过申请' : '已拒绝申请')
    fetchData()
  } catch (error) {
    console.error(error)
  }
}

const formatDate = (date) => {
  return date ? dayjs(date).format('YYYY-MM-DD HH:mm') : ''
}

const getNotificationType = (type) => {
  const map = {
    'SYSTEM': 'info',
    'TASK': 'warning',
    'APPLICATION': 'success',
    'AUDIT': 'danger'
  }
  return map[type] || 'info'
}

const getStatusClass = (status) => {
  const map = {
    'PENDING': 'bg-yellow-500/10 text-yellow-500 border-yellow-500/20',
    'APPROVED': 'bg-green-500/10 text-green-500 border-green-500/20',
    'REJECTED': 'bg-red-500/10 text-red-500 border-red-500/20'
  }
  return map[status] || ''
}

const getStatusText = (status) => {
  const map = {
    'PENDING': '待审批',
    'APPROVED': '已通过',
    'REJECTED': '已拒绝'
  }
  return map[status] || status
}

onMounted(() => {
  fetchData()
})
</script>
