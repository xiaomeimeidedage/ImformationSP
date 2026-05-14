<template>
  <div class="space-y-6">
    <div class="flex items-center justify-between">
      <h2 class="text-2xl font-bold text-white flex items-center gap-2">
        <el-icon class="text-rose-500"><Suitcase /></el-icon>
        竞赛与实习
      </h2>
      <button 
        v-if="canManage"
        @click="openPublishDialog()"
        class="px-4 py-2 bg-rose-600 hover:bg-rose-500 text-white rounded-lg transition-colors text-sm font-medium shadow-[0_0_15px_rgba(225,29,72,0.3)]"
      >
        发布信息
      </button>
    </div>

    <!-- Timeline/List -->
    <div v-loading="loading" element-loading-background="rgba(0, 0, 0, 0.8)" class="relative pl-8 border-l border-white/[0.1] space-y-10 min-h-[300px]">
      <div v-if="opportunities.length > 0">
        <div 
          v-for="item in opportunities" 
          :key="item.id"
          class="relative group mb-10"
        >
          <!-- Timeline Dot -->
          <div 
            class="absolute -left-[37px] top-2 w-4 h-4 rounded-full border-2 border-neutral-900 transition-colors duration-300"
            :class="item.type === 'contest' ? 'bg-rose-500 group-hover:bg-rose-400' : 'bg-orange-500 group-hover:bg-orange-400'"
          ></div>

          <!-- Card -->
          <div class="bg-neutral-900 border border-white/[0.1] rounded-xl p-6 hover:border-white/[0.2] transition-all duration-300 hover:-translate-x-1">
            <div class="flex flex-col md:flex-row justify-between md:items-center gap-4 mb-4">
              <div>
                <div class="flex items-center gap-3 mb-1">
                  <span 
                    class="text-xs px-2 py-0.5 rounded font-medium"
                    :class="item.type === 'contest' ? 'bg-rose-500/[0.1] text-rose-400' : 'bg-orange-500/[0.1] text-orange-400'"
                  >
                    {{ item.type === 'contest' ? '学科竞赛' : '实习招聘' }}
                  </span>
                  <span class="text-sm text-neutral-500">{{ item.date }} 截止</span>
                </div>
                <h3 class="text-lg font-bold text-white">{{ item.title }}</h3>
              </div>
              <div class="flex items-center gap-2">
                <button 
                  @click="openDetail(item)"
                  class="px-4 py-2 bg-white/[0.05] hover:bg-white/[0.1] text-white rounded-lg text-sm transition-colors border border-white/[0.1]"
                >
                  查看详情
                </button>
                <button 
                  v-if="canManage"
                  @click="openEditDialog(item)"
                  class="p-2 text-neutral-500 hover:text-blue-500 transition-colors"
                  title="编辑"
                >
                  <el-icon><Edit /></el-icon>
                </button>
                <button 
                  v-if="canManage"
                  @click="handleDelete(item)"
                  class="p-2 text-neutral-500 hover:text-red-500 transition-colors"
                  title="删除"
                >
                  <el-icon><Delete /></el-icon>
                </button>
              </div>
            </div>
            
            <p class="text-sm text-neutral-400 mb-4 line-clamp-2">{{ item.desc }}</p>
            
            <div class="flex items-center gap-4 text-xs text-neutral-500">
              <span class="flex items-center gap-1">
                <el-icon><OfficeBuilding /></el-icon> {{ item.organizer }}
              </span>
              <span class="flex items-center gap-1">
                <el-icon><Location /></el-icon> {{ item.location }}
              </span>
            </div>
          </div>
        </div>
      </div>
      <div v-else class="flex flex-col items-center justify-center py-20 text-neutral-500">
        <el-icon :size="60" class="mb-4 opacity-50"><Suitcase /></el-icon>
        <p>暂无相关信息</p>
      </div>
    </div>

    <!-- Detail Dialog -->
    <el-dialog
      v-model="showDetail"
      :title="currentItem?.title"
      width="600px"
      class="custom-dark-dialog"
    >
      <div v-if="currentItem" class="space-y-4 text-neutral-300">
        <div class="flex flex-wrap gap-4 text-sm text-neutral-400 border-b border-white/[0.1] pb-3">
          <span class="flex items-center gap-1"><el-icon><Calendar /></el-icon> 截止日期：{{ currentItem.date }}</span>
          <span class="flex items-center gap-1"><el-icon><OfficeBuilding /></el-icon> 主办方：{{ currentItem.organizer }}</span>
          <span class="flex items-center gap-1"><el-icon><Location /></el-icon> 地点：{{ currentItem.location }}</span>
        </div>
        
        <div class="space-y-2">
          <h4 class="font-bold text-white">详情描述</h4>
          <p class="leading-relaxed whitespace-pre-wrap">{{ currentItem.description || currentItem.desc }}</p>
        </div>

        <div class="space-y-2" v-if="currentItem.requirements">
          <h4 class="font-bold text-white">要求</h4>
          <p class="leading-relaxed whitespace-pre-wrap">{{ currentItem.requirements }}</p>
        </div>

        <div class="pt-4" v-if="currentItem.link">
          <a :href="currentItem.link" target="_blank" class="text-blue-400 hover:text-blue-300 flex items-center gap-1">
            <el-icon><Link /></el-icon> 访问官方链接
          </a>
        </div>
      </div>
    </el-dialog>

    <!-- Publish/Edit Dialog -->
    <el-dialog
      v-model="showPublishDialog"
      :title="isEditMode ? '编辑信息' : '发布竞赛/实习信息'"
      width="600px"
      class="custom-dark-dialog"
    >
      <el-form :model="publishForm" label-position="top" class="custom-dark-form">
        <el-form-item label="标题">
          <el-input v-model="publishForm.title" placeholder="请输入标题" />
        </el-form-item>
        <el-form-item label="类型">
          <el-radio-group v-model="publishForm.type">
            <el-radio label="contest">学科竞赛</el-radio>
            <el-radio label="internship">实习招聘</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="主办方/公司">
          <el-input v-model="publishForm.organizer" />
        </el-form-item>
        <el-form-item label="截止日期">
          <el-date-picker v-model="publishForm.deadline" type="date" value-format="YYYY-MM-DD" class="w-full" />
        </el-form-item>
        <el-form-item label="地点">
          <el-input v-model="publishForm.location" />
        </el-form-item>
        <el-form-item label="官方链接">
          <el-input v-model="publishForm.link" placeholder="https://..." />
        </el-form-item>
        <el-form-item label="详情描述">
          <el-input v-model="publishForm.description" type="textarea" rows="4" />
        </el-form-item>
        <el-form-item label="具体要求">
          <el-input v-model="publishForm.requirements" type="textarea" rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <button @click="showPublishDialog = false" class="px-4 py-2 text-neutral-400 hover:text-white transition-colors mr-2">取消</button>
          <button @click="handlePublish" class="px-4 py-2 bg-rose-600 hover:bg-rose-500 text-white rounded-lg transition-colors">
            {{ isEditMode ? '确认修改' : '确认发布' }}
          </button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { Suitcase, OfficeBuilding, Location, Calendar, Link, Delete, Edit } from '@element-plus/icons-vue'
import { listOpportunities, publishOpportunity, deleteOpportunity, updateOpportunity } from '@/api/opportunity'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'

const userInfo = ref({})
try {
  const storedInfo = localStorage.getItem('userInfo')
  if (storedInfo) {
    const parsed = JSON.parse(storedInfo)
    userInfo.value = parsed.userInfo || parsed
  }
} catch (e) {
  console.error('Error parsing userInfo:', e)
}

const canManage = computed(() => userInfo.value.role === 'TEACHER' || userInfo.value.role === 'ADMIN')

const loading = ref(false)
const opportunities = ref([])
const showDetail = ref(false)
const currentItem = ref(null)
const showPublishDialog = ref(false)
const isEditMode = ref(false)

const publishForm = reactive({
  id: null,
  title: '',
  type: 'contest',
  organizer: '',
  deadline: '',
  location: '',
  link: '',
  description: '',
  requirements: ''
})

const fetchData = async () => {
  loading.value = true
  try {
    const res = await listOpportunities()
    const dataList = (res && res.data) ? res.data : []
    opportunities.value = dataList.map(item => ({
      ...item,
      desc: item.description,
      date: item.deadline ? dayjs(item.deadline).format('YYYY-MM-DD') : '长期有效'
    }))
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const openDetail = (item) => {
  currentItem.value = item
  showDetail.value = true
}

const openPublishDialog = () => {
  isEditMode.value = false
  // Reset form
  Object.keys(publishForm).forEach(key => publishForm[key] = '')
  publishForm.type = 'contest' // Reset default
  showPublishDialog.value = true
}

const openEditDialog = (item) => {
  isEditMode.value = true
  publishForm.id = item.id
  publishForm.title = item.title
  publishForm.type = item.type
  publishForm.organizer = item.organizer
  publishForm.deadline = item.deadline ? dayjs(item.deadline).format('YYYY-MM-DD') : ''
  publishForm.location = item.location
  publishForm.link = item.link
  publishForm.description = item.description
  publishForm.requirements = item.requirements
  showPublishDialog.value = true
}

const handlePublish = async () => {
  if (!publishForm.title) {
    ElMessage.warning('请输入标题')
    return
  }
  
  try {
    if (isEditMode.value) {
      await updateOpportunity(publishForm)
      ElMessage.success('修改成功')
    } else {
      await publishOpportunity(publishForm)
      ElMessage.success('发布成功')
    }
    showPublishDialog.value = false
    fetchData()
  } catch (error) {
    console.error(error)
  }
}

const handleDelete = (item) => {
  ElMessageBox.confirm(
    '确定要删除这条信息吗？',
    '删除确认',
    {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning',
      customClass: 'custom-dark-dialog'
    }
  ).then(async () => {
    try {
      await deleteOpportunity(item.id)
      ElMessage.success('删除成功')
      fetchData()
    } catch (error) {
      console.error(error)
    }
  }).catch(() => {})
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
:deep(.custom-dark-dialog) {
  background-color: #1a1a1a;
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 1rem;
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