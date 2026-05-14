<template>
  <div class="space-y-6">
    <div class="flex items-center justify-between">
      <h2 class="text-2xl font-bold text-white flex items-center gap-2">
        <el-icon class="text-emerald-500"><Stamp /></el-icon>
        内容审核中心
      </h2>
    </div>

    <!-- Tabs -->
    <div class="flex gap-6 border-b border-white/[0.1] mb-6">
      <button 
        @click="activeTab = 'project'; handleTabClick()"
        class="pb-3 px-2 text-sm font-medium transition-colors relative"
        :class="activeTab === 'project' ? 'text-white' : 'text-neutral-400 hover:text-white'"
      >
        项目审核
        <div v-if="activeTab === 'project'" class="absolute bottom-0 left-0 w-full h-0.5 bg-emerald-500 rounded-full"></div>
      </button>
      <button 
        @click="activeTab = 'work'; handleTabClick()"
        class="pb-3 px-2 text-sm font-medium transition-colors relative"
        :class="activeTab === 'work' ? 'text-white' : 'text-neutral-400 hover:text-white'"
      >
        优秀作品审核
        <div v-if="activeTab === 'work'" class="absolute bottom-0 left-0 w-full h-0.5 bg-emerald-500 rounded-full"></div>
      </button>
    </div>

    <!-- Project Audit List -->
    <div v-if="activeTab === 'project'" v-loading="loading" element-loading-background="rgba(0, 0, 0, 0.8)" class="min-h-[300px]">
      
      <!-- Filters -->
      <div class="flex gap-4 mb-4" v-if="userRole !== 'STUDENT'">
        <el-select v-model="projectFilter.status" placeholder="状态" class="w-32" clearable @change="fetchData">
          <el-option label="待审核" :value="0" />
          <el-option label="已通过" :value="1" />
          <el-option label="已驳回" :value="2" />
        </el-select>
        <!-- Add more filters if needed -->
      </div>

      <div v-if="projectList.length > 0" class="space-y-4">
        <div v-for="item in projectList" :key="item.id" class="bg-neutral-900 border border-white/[0.1] rounded-xl p-5 flex flex-col md:flex-row justify-between gap-4 group hover:border-emerald-500/[0.3] transition-colors">
          <div class="flex-1">
            <div class="flex items-center gap-3 mb-2">
              <span class="bg-white/[0.05] px-2 py-0.5 rounded text-xs text-neutral-400">{{ item.courseName || '自主项目' }}</span>
              <h3 class="text-lg font-bold text-white">{{ item.name }}</h3>
              <span :class="getStatusClass(item.status)" class="text-xs px-2 py-0.5 rounded border">{{ getStatusText(item.status) }}</span>
            </div>
            <p class="text-neutral-400 text-sm mb-2 line-clamp-2">{{ item.description }}</p>
            <div class="flex gap-4 text-xs text-neutral-500">
               <span>提交时间: {{ formatDate(item.createTime) }}</span>
               <span>截止日期: {{ item.endDate || '无' }}</span>
            </div>
            <div v-if="item.auditComment" class="mt-2 text-xs text-red-400 bg-red-900/10 p-2 rounded border border-red-900/20">
              审核意见: {{ item.auditComment }}
            </div>
          </div>
          
          <div class="flex items-center gap-3" v-if="userRole !== 'STUDENT' && item.status === 'PENDING'">
            <button @click="openAuditDialog(item, 'APPROVED')" class="px-4 py-2 bg-emerald-600 hover:bg-emerald-500 text-white rounded-lg text-sm transition-colors shadow-[0_0_10px_rgba(16,185,129,0.2)]">
              通过
            </button>
            <button @click="openAuditDialog(item, 'REJECTED')" class="px-4 py-2 bg-neutral-800 hover:bg-red-900/50 text-neutral-300 hover:text-red-400 rounded-lg text-sm transition-colors border border-white/[0.1]">
              驳回
            </button>
          </div>
        </div>
      </div>
      <div v-else class="flex flex-col items-center justify-center py-20 text-neutral-500">
        <el-icon :size="60" class="mb-4 opacity-50"><FolderChecked /></el-icon>
        <p>暂无相关项目</p>
      </div>
    </div>

    <!-- Work Audit List -->
    <div v-if="activeTab === 'work'" v-loading="loading" element-loading-background="rgba(0, 0, 0, 0.8)" class="min-h-[300px]">
      <div v-if="workList.length > 0" class="grid grid-cols-1 md:grid-cols-2 gap-6">
        <div v-for="item in workList" :key="item.id" class="bg-neutral-900 border border-white/[0.1] rounded-xl overflow-hidden group hover:border-emerald-500/[0.3] transition-all">
          <div class="relative h-48 bg-neutral-800 flex items-center justify-center overflow-hidden">
            <img v-if="item.demoUrl" :src="getImageUrl(item.demoUrl)" class="w-full h-full object-cover" />
            <el-icon v-else :size="40" class="text-neutral-600"><Picture /></el-icon>
            <div class="absolute inset-0 bg-black/60 opacity-0 group-hover:opacity-100 transition-opacity flex items-center justify-center">
              <button @click="viewWork(item)" class="px-4 py-2 bg-white/10 hover:bg-white/20 text-white rounded-lg backdrop-blur-sm transition-colors border border-white/20">
                查看详情
              </button>
            </div>
          </div>
          <div class="p-4">
            <div class="flex justify-between items-start mb-2">
              <h3 class="text-lg font-bold text-white truncate flex-1">{{ item.title }}</h3>
              <span class="text-xs bg-emerald-500/10 text-emerald-400 px-2 py-0.5 rounded ml-2">{{ item.authorName }}</span>
            </div>
            <p class="text-sm text-neutral-400 mb-4 line-clamp-2 h-10">{{ item.description }}</p>
            <div class="flex items-center gap-3 mt-4 pt-4 border-t border-white/[0.1]">
              <button @click="handleWorkAudit(item, 1)" class="flex-1 py-2 bg-emerald-600 hover:bg-emerald-500 text-white rounded-lg text-sm transition-colors font-medium">
                通过
              </button>
              <button @click="handleWorkAudit(item, 2)" class="flex-1 py-2 bg-neutral-800 hover:bg-red-900/50 text-neutral-300 hover:text-red-400 rounded-lg text-sm transition-colors border border-white/[0.1]">
                拒绝
              </button>
            </div>
          </div>
        </div>
      </div>
      <div v-else class="flex flex-col items-center justify-center py-20 text-neutral-500">
        <el-icon :size="60" class="mb-4 opacity-50"><FolderChecked /></el-icon>
        <p>暂无待审核作品</p>
      </div>
    </div>

    <!-- Project Audit Dialog -->
    <el-dialog v-model="auditDialogVisible" title="项目审核" width="500px" class="custom-dark-dialog">
      <div class="space-y-4">
        <p class="text-white">您正在{{ auditAction === 'APPROVED' ? '通过' : '驳回' }}项目：<span class="font-bold">{{ currentProject?.name }}</span></p>
        <el-input
          v-model="auditComment"
          type="textarea"
          rows="3"
          :placeholder="auditAction === 'APPROVED' ? '请输入审核意见（可选）' : '请输入驳回原因（必填）'"
          class="custom-dark-input"
        />
      </div>
      <template #footer>
        <div class="flex justify-end gap-2">
          <button @click="auditDialogVisible = false" class="px-4 py-2 text-neutral-400 hover:text-white transition-colors">取消</button>
          <button @click="submitAudit" class="px-4 py-2 bg-emerald-600 hover:bg-emerald-500 text-white rounded-lg transition-colors">确认</button>
        </div>
      </template>
    </el-dialog>

    <!-- Work Detail Dialog -->
    <el-dialog v-model="workDetailVisible" :title="currentWork.title" width="600px" class="custom-dark-dialog">
      <!-- ... (Same as before) ... -->
       <div class="space-y-4 text-neutral-300">
        <div class="relative rounded-lg overflow-hidden border border-white/[0.1] bg-black">
          <img v-if="currentWork.demoUrl" :src="getImageUrl(currentWork.demoUrl)" class="w-full max-h-[300px] object-contain" />
        </div>
        
        <div class="space-y-2">
          <h4 class="font-bold text-white">作品简介</h4>
          <p class="leading-relaxed text-sm text-neutral-400">{{ currentWork.description }}</p>
        </div>

        <div class="flex flex-wrap gap-4 pt-2 border-t border-white/[0.1]">
          <div class="flex flex-col gap-1">
            <span class="text-xs text-neutral-500">作者</span>
            <span class="text-white">{{ currentWork.authorName }}</span>
          </div>
          <div class="flex flex-col gap-1">
            <span class="text-xs text-neutral-500">技术栈</span>
            <span class="text-white">{{ currentWork.techStack || '未填写' }}</span>
          </div>
          <div class="flex flex-col gap-1 flex-1">
            <span class="text-xs text-neutral-500">仓库链接</span>
            <a v-if="currentWork.repoUrl" :href="currentWork.repoUrl" target="_blank" class="text-blue-400 hover:text-blue-300 truncate block max-w-[200px]">
              {{ currentWork.repoUrl }}
            </a>
            <span v-else class="text-white">无</span>
          </div>
          <div class="flex flex-col gap-1 flex-1">
            <span class="text-xs text-neutral-500">演示链接</span>
            <a v-if="currentWork.demoUrl && currentWork.demoUrl.startsWith('http')" :href="currentWork.demoUrl" target="_blank" class="text-blue-400 hover:text-blue-300 truncate block max-w-[200px]">
              {{ currentWork.demoUrl }}
            </a>
            <span v-else class="text-white">无</span>
          </div>
        </div>
      </div>
      <template #footer>
        <div class="flex justify-end gap-3 pt-4 border-t border-white/[0.1]">
          <button @click="handleWorkAudit(currentWork, 2); workDetailVisible = false" class="px-4 py-2 text-red-400 hover:bg-red-500/10 rounded transition-colors">
            拒绝
          </button>
          <button @click="handleWorkAudit(currentWork, 1); workDetailVisible = false" class="px-4 py-2 bg-emerald-600 hover:bg-emerald-500 text-white rounded-lg transition-colors">
            通过并发布
          </button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue'
import { listProjectsForAudit, auditProject } from '@/api/project'
import { listWorks, auditWork } from '@/api/work'
import { ElMessage } from 'element-plus'
import { Stamp, Link, FolderChecked, Picture } from '@element-plus/icons-vue'
import dayjs from 'dayjs'

const activeTab = ref('project')
const loading = ref(false)
const projectList = ref([])
const workList = ref([])
const userRole = ref('')

const workDetailVisible = ref(false)
const currentWork = ref({})

const auditDialogVisible = ref(false)
const currentProject = ref(null)
const auditAction = ref('')
const auditComment = ref('')

const projectFilter = reactive({
  status: 0 // Default PENDING
})

onMounted(() => {
  const userStr = localStorage.getItem('user')
  if (userStr) {
    const user = JSON.parse(userStr)
    userRole.value = user.role
  }
  fetchData()
})

const fetchData = async () => {
  loading.value = true
  try {
    if (activeTab.value === 'project') {
      const res = await listProjectsForAudit({ status: projectFilter.status })
      projectList.value = (res && res.data) ? res.data : []
    } else {
      const res = await listWorks({ status: 0 })
      workList.value = (res && res.data) ? res.data : []
    }
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const handleTabClick = () => {
  fetchData()
}

const openAuditDialog = (project, action) => {
  currentProject.value = project
  auditAction.value = action
  auditComment.value = ''
  auditDialogVisible.value = true
}

const submitAudit = async () => {
  if (auditAction.value === 'REJECTED' && !auditComment.value) {
    ElMessage.warning('请输入驳回原因')
    return
  }
  
  try {
    await auditProject(currentProject.value.id, auditAction.value, auditComment.value)
    ElMessage.success('操作成功')
    auditDialogVisible.value = false
    fetchData()
  } catch (error) {
    console.error(error)
  }
}

const handleWorkAudit = async (row, status) => {
  try {
    await auditWork(row.id, status)
    ElMessage.success('操作成功')
    fetchData()
  } catch (error) {
    console.error(error)
  }
}

const viewWork = (row) => {
  currentWork.value = row
  workDetailVisible.value = true
}

const getImageUrl = (url) => {
  if (!url) return ''
  if (url.startsWith('http')) return url
  return `http://localhost:8081/uploads/${url}`
}

const formatDate = (date) => {
  return date ? dayjs(date).format('YYYY-MM-DD HH:mm') : ''
}

const getStatusText = (status) => {
  const map = {
    'PENDING': '待审核',
    'APPROVED': '已通过',
    'REJECTED': '已驳回'
  }
  return map[status] || status
}

const getStatusClass = (status) => {
  const map = {
    'PENDING': 'text-yellow-400 border-yellow-400/30 bg-yellow-400/10',
    'APPROVED': 'text-green-400 border-green-400/30 bg-green-400/10',
    'REJECTED': 'text-red-400 border-red-400/30 bg-red-400/10'
  }
  return map[status] || ''
}
</script>

<style scoped>
:deep(.custom-dark-dialog) {
  background-color: #1a1a1a;
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: var(--border-radius-xl);
}
:deep(.custom-dark-dialog .el-dialog__title) {
  color: white;
}
:deep(.custom-dark-dialog .el-dialog__body) {
  padding-top: 10px;
}
</style>
