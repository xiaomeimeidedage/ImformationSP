<template>
  <div class="space-y-6">
    <div class="flex items-center justify-between">
      <h2 class="text-2xl font-bold text-white flex items-center gap-2">
        <el-icon class="text-indigo-500"><Folder /></el-icon>
        项目协作空间
      </h2>
      <div class="flex gap-3">
        <button 
          @click="$router.push('/notifications')"
          class="px-4 py-2 bg-neutral-800 hover:bg-neutral-700 text-white rounded-lg transition-colors text-sm font-medium border border-white/[0.1]"
        >
          消息中心
        </button>
        <button 
          @click="showCreateDialog = true"
          class="px-4 py-2 bg-indigo-600 hover:bg-indigo-500 text-white rounded-lg transition-colors text-sm font-medium shadow-[0_0_15px_rgba(99,102,241,0.3)]"
        >
          发布项目
        </button>
      </div>
    </div>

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

    <!-- Project List -->
    <div v-loading="loading" element-loading-background="rgba(0, 0, 0, 0.8)" class="min-h-[200px] space-y-4">
      <div v-if="projects.length > 0" class="space-y-4">
        <div 
          v-for="project in projects" 
          :key="project.id"
          class="group bg-neutral-900 border border-white/[0.1] rounded-xl p-6 hover:border-indigo-500/[0.5] transition-all duration-300 relative overflow-hidden cursor-pointer"
          @click="handleCardClick(project)"
        >
          <div class="absolute left-0 top-0 bottom-0 w-1 bg-indigo-500 opacity-0 group-hover:opacity-100 transition-opacity"></div>
          
          <div class="flex flex-col md:flex-row justify-between gap-4">
            <div class="flex-1">
              <div class="flex items-center gap-3 mb-2">
                <h3 class="text-lg font-bold text-white group-hover:text-indigo-400 transition-colors">{{ project.name }}</h3>
                <span 
                  class="text-xs px-2 py-0.5 rounded border"
                  :class="getStatusClass('进行中')"
                >
                  进行中
                </span>
              </div>
              <p class="text-neutral-400 text-sm mb-4 line-clamp-2">{{ project.description }}</p>
              
              <div class="flex flex-wrap gap-2 mb-4" v-if="project.courseName">
                <span 
                  class="text-xs text-neutral-500 bg-neutral-800 px-2 py-1 rounded"
                >
                  {{ project.courseName }}
                </span>
              </div>
            </div>

            <div class="flex flex-col items-end justify-between min-w-[150px]">
              <div class="flex items-center gap-2">
                 <!-- Delete button only for creator in My Projects -->
                 <button 
                  v-if="activeTab === 'my' && project.myRole === 'LEADER'"
                  @click.stop="handleDelete(project)"
                  class="text-neutral-500 hover:text-red-500 transition-colors p-1"
                  title="删除项目"
                >
                  <el-icon><Delete /></el-icon>
                </button>
                
                <!-- Apply button for Project Square -->
                <button 
                  v-if="activeTab === 'all' && !project.myRole"
                  @click.stop="openApplyDialog(project)"
                  class="px-3 py-1 bg-indigo-600 hover:bg-indigo-500 text-white rounded text-xs transition-colors"
                >
                  申请加入
                </button>
                <span 
                  v-if="activeTab === 'all' && project.myRole"
                  class="text-xs text-neutral-500 border border-neutral-700 px-2 py-1 rounded"
                >
                  已加入
                </span>

                <div class="flex -space-x-2" v-if="activeTab === 'my'">
                  <!-- Avatars placeholder -->
                  <div class="w-7 h-7 rounded-full bg-indigo-500 flex items-center justify-center text-xs text-white font-bold border-2 border-neutral-900">
                     {{ (project.myRole || 'L').charAt(0) }}
                  </div>
                </div>
              </div>
              <div class="text-xs text-neutral-500 mt-4 md:mt-0">
                截止日期：{{ formatDate(project.endDate) }}
              </div>
            </div>
          </div>
        </div>
      </div>
      <div v-else class="flex flex-col items-center justify-center py-20 text-neutral-500">
        <el-icon :size="60" class="mb-4 opacity-50"><Folder /></el-icon>
        <p>{{ activeTab === 'my' ? '暂无参与的项目，快去发布或加入一个吧！' : '暂无其他项目' }}</p>
      </div>
    </div>

    <!-- Create Project Dialog -->
    <el-dialog
      v-model="showCreateDialog"
      title="发布新项目"
      width="500px"
      class="custom-dark-dialog"
    >
      <el-form :model="createForm" label-position="top" class="custom-dark-form">
        <el-form-item label="项目名称">
          <el-input v-model="createForm.name" placeholder="请输入项目名称" />
        </el-form-item>
        <el-form-item label="关联课程（可选）">
          <el-input v-model="createForm.courseName" placeholder="例如：软件工程导论" />
        </el-form-item>
        <el-form-item label="截止日期">
          <el-date-picker
            v-model="createForm.endDate"
            type="date"
            placeholder="选择日期"
            class="w-full"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item label="项目描述">
          <el-input v-model="createForm.description" type="textarea" rows="4" placeholder="简要描述项目目标和需求..." />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <button @click="showCreateDialog = false" class="px-4 py-2 text-neutral-400 hover:text-white transition-colors mr-2">取消</button>
          <button @click="handleCreate" class="px-4 py-2 bg-indigo-600 hover:bg-indigo-500 text-white rounded-lg transition-colors">确认发布</button>
        </span>
      </template>
    </el-dialog>

    <!-- Apply Dialog -->
    <el-dialog
      v-model="showApplyDialog"
      title="申请加入项目"
      width="500px"
      class="custom-dark-dialog"
    >
      <div class="mb-4 text-neutral-300">
        正在申请加入项目：<span class="font-bold text-white">{{ currentProject?.name }}</span>
      </div>
      <el-form label-position="top" class="custom-dark-form">
        <el-form-item label="申请留言">
          <el-input v-model="applyMessage" type="textarea" rows="4" placeholder="请简要介绍自己及加入理由..." />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <button @click="showApplyDialog = false" class="px-4 py-2 text-neutral-400 hover:text-white transition-colors mr-2">取消</button>
          <button @click="handleApply" class="px-4 py-2 bg-indigo-600 hover:bg-indigo-500 text-white rounded-lg transition-colors">确认申请</button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { Folder, Delete } from '@element-plus/icons-vue'
import { listMyProjects, listAllProjects, createProject, deleteProject } from '@/api/project'
import { applyProject } from '@/api/project-application'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import { useRouter } from 'vue-router'

const router = useRouter()
const loading = ref(false)
const projects = ref([])
const showCreateDialog = ref(false)
const showApplyDialog = ref(false)
const currentProject = ref(null)
const applyMessage = ref('')
const activeTab = ref('my')

const tabs = [
  { label: '我的项目', value: 'my' },
  { label: '项目广场', value: 'all' }
]

const createForm = reactive({
  name: '',
  courseName: '',
  endDate: '',
  description: ''
})

const fetchData = async () => {
  loading.value = true
  try {
    const api = activeTab.value === 'my' ? listMyProjects : listAllProjects
    const res = await api()
    if (res && res.code === 200) {
      projects.value = res.data || []
    } else {
      projects.value = []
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

const handleCardClick = (project) => {
  if (activeTab.value === 'my') {
    router.push(`/projects/${project.id}`)
  } else {
    // In 'all' tab, maybe show preview or just do nothing unless apply clicked
    // Or allow viewing detail but read-only? 
    // For now, let's just do nothing or maybe open apply dialog
  }
}

const openApplyDialog = (project) => {
  currentProject.value = project
  applyMessage.value = ''
  showApplyDialog.value = true
}

const handleApply = async () => {
  if (!applyMessage.value) {
    ElMessage.warning('请输入申请留言')
    return
  }
  
  try {
    await applyProject({
      projectId: currentProject.value.id,
      message: applyMessage.value
    })
    ElMessage.success('申请已提交')
    showApplyDialog.value = false
  } catch (error) {
    console.error(error)
  }
}

const handleCreate = async () => {
  if (!createForm.name) {
    ElMessage.warning('请输入项目名称')
    return
  }
  
  try {
    const res = await createProject(createForm)
    if (res.code === 200) {
      ElMessage.success('发布成功')
      showCreateDialog.value = false
      // Reset form
      createForm.name = ''
      createForm.courseName = ''
      createForm.endDate = ''
      createForm.description = ''
      // Switch to 'my' tab to see the new project
      if (activeTab.value !== 'my') {
        activeTab.value = 'my'
      } else {
        fetchData()
      }
    } else {
      ElMessage.error(res.msg || '发布失败')
    }
  } catch (error) {
    console.error(error)
  }
}

const handleDelete = (project) => {
  ElMessageBox.confirm(
    `确定要删除项目 "${project.name}" 吗？此操作将删除所有任务和成员，且不可恢复。`,
    '删除确认',
    {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning',
      customClass: 'custom-dark-dialog'
    }
  ).then(async () => {
    try {
      await deleteProject(project.id)
      ElMessage.success('删除成功')
      fetchData()
    } catch (error) {
      console.error(error)
    }
  }).catch(() => {})
}

const formatDate = (date) => {
  return date ? dayjs(date).format('YYYY-MM-DD') : '长期'
}

const getStatusClass = (status) => {
  const map = {
    '招募中': 'bg-green-500/[0.1] text-green-400 border-green-500/[0.2]',
    '进行中': 'bg-blue-500/[0.1] text-blue-400 border-blue-500/[0.2]',
    '已完成': 'bg-neutral-500/[0.1] text-neutral-400 border-neutral-500/[0.2]'
  }
  return map[status] || ''
}

onMounted(() => {
  fetchData()
})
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
:deep(.custom-dark-form .el-form-item__label) {
  color: #a1a1aa;
}
:deep(.custom-dark-form .el-input__wrapper),
:deep(.custom-dark-form .el-textarea__inner) {
  background-color: #27272a !important;
  box-shadow: none !important;
  border: 1px solid rgba(255, 255, 255, 0.1);
  color: white;
}
</style>