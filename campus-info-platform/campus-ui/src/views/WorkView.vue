<template>
  <div class="space-y-6">
    <div class="flex items-center justify-between">
      <h2 class="text-2xl font-bold text-white flex items-center gap-2">
        <el-icon class="text-amber-500"><Trophy /></el-icon>
        优秀作品展区
      </h2>
      <div class="flex gap-3">
        <button 
          v-if="true" 
          @click="showSubmitDialog = true"
          class="px-3 py-1.5 rounded-lg text-sm transition-colors bg-green-600 hover:bg-green-500 text-white"
        >
          提交作品
        </button>
        <button 
          v-for="type in types" 
          :key="type.value"
          @click="activeType = type.value"
          class="px-3 py-1.5 rounded-lg text-sm transition-colors"
          :class="activeType === type.value ? 'bg-amber-600 text-white' : 'text-neutral-400 hover:text-white hover:bg-white/[0.1]'"
        >
          {{ type.label }}
        </button>
      </div>
    </div>

    <!-- Works Grid -->
    <div v-loading="loading" element-loading-background="rgba(0, 0, 0, 0.8)" class="min-h-[300px]">
      <div v-if="works.length > 0" class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
        <div 
          v-for="work in works" 
          :key="work.id"
          class="group bg-neutral-900 border border-white/[0.1] rounded-xl overflow-hidden hover:border-amber-500/[0.5] transition-all duration-300 hover:-translate-y-1 hover:shadow-lg hover:shadow-amber-500/10 cursor-pointer flex flex-col h-full"
          @click="openDetail(work)"
        >
          <!-- Image Container -->
          <div class="relative h-48 overflow-hidden bg-neutral-800 flex items-center justify-center shrink-0">
            <!-- 只有当 cover 确实存在时才显示图片 -->
            <img v-if="work.cover" :src="work.cover" :alt="work.title" class="w-full h-full object-cover transition-transform duration-500 group-hover:scale-110" />
            
            <!-- 否则显示占位图标 -->
            <div v-else class="w-full h-full flex flex-col items-center justify-center text-neutral-600 group-hover:text-amber-500/50 transition-colors duration-300">
              <el-icon :size="48"><Trophy /></el-icon>
            </div>

            <div class="absolute inset-0 bg-gradient-to-t from-black/80 via-black/20 to-transparent opacity-60 group-hover:opacity-40 transition-opacity"></div>
            
            <!-- Title & Author Overlay -->
            <div class="absolute bottom-0 left-0 right-0 p-4 bg-gradient-to-t from-black/90 to-transparent">
              <h3 class="text-lg font-bold text-white truncate mb-1">{{ work.title }}</h3>
              <p class="text-xs text-neutral-300 flex items-center gap-1">
                <el-icon><User /></el-icon> {{ work.author }}
              </p>
            </div>
          </div>
          
          <!-- Content -->
          <div class="p-4 flex flex-col flex-1">
            <p class="text-sm text-neutral-400 line-clamp-2 mb-4 h-10 flex-1">{{ work.desc }}</p>
            
            <div class="flex items-center justify-between text-xs text-neutral-500 pt-3 border-t border-white/[0.1]">
              <div class="flex gap-2">
                <span class="bg-amber-500/10 text-amber-500 border border-amber-500/20 px-2 py-0.5 rounded text-xs font-medium">{{ work.categoryLabel }}</span>
              </div>
              <div class="flex items-center gap-2">
                <button 
                  @click.stop="handleLike(work)"
                  class="flex items-center gap-1 hover:scale-110 transition-all p-1 rounded-full hover:bg-white/5"
                  :class="work.isLiked ? 'text-amber-500 cursor-default' : 'text-neutral-500 hover:text-amber-500'"
                  :title="work.isLiked ? '已点赞' : '点赞'"
                >
                  <el-icon :size="16">
                    <StarFilled v-if="work.isLiked" />
                    <Star v-else />
                  </el-icon> 
                  <span class="text-sm font-medium">{{ work.likes }}</span>
                </button>
                <div v-if="canManage || work.authorId === userId" class="flex items-center gap-1 ml-1 pl-2 border-l border-white/[0.1]">
                  <button 
                    @click.stop="openEditDialog(work)"
                    class="p-1.5 text-neutral-500 hover:text-blue-400 hover:bg-blue-400/10 rounded-full transition-colors"
                    title="编辑"
                  >
                    <el-icon :size="14"><Edit /></el-icon>
                  </button>
                  <button 
                    @click.stop="handleDelete(work)"
                    class="p-1.5 text-neutral-500 hover:text-red-400 hover:bg-red-400/10 rounded-full transition-colors"
                    title="删除"
                  >
                    <el-icon :size="14"><Delete /></el-icon>
                  </button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
      <div v-else class="flex flex-col items-center justify-center py-20 text-neutral-500">
        <el-icon :size="60" class="mb-4 opacity-50"><Trophy /></el-icon>
        <p>暂无此类作品</p>
      </div>
    </div>

    <!-- Detail Dialog -->
    <el-dialog
      v-model="showDetail"
      :title="currentWork?.title"
      width="60%"
      class="custom-dark-dialog"
    >
      <div v-if="currentWork" class="space-y-4">
        <div class="relative h-64 bg-neutral-800 rounded-lg overflow-hidden flex items-center justify-center">
          <img v-if="currentWork.cover" :src="currentWork.cover" class="w-full h-full object-contain" />
          <el-icon v-else :size="64" class="text-neutral-600"><Trophy /></el-icon>
        </div>
        
        <div class="flex items-center justify-between text-sm text-neutral-400 border-b border-white/[0.1] pb-2">
          <span>作者：{{ currentWork.author }}</span>
          <span>发布时间：{{ currentWork.date }}</span>
        </div>
        
        <!-- 技术栈标签 -->
        <div v-if="currentWork.techStack" class="flex flex-wrap gap-2">
          <span 
            v-for="tech in currentWork.techStack.split(/[,，]/)" 
            :key="tech"
            class="px-2 py-1 text-xs rounded-full bg-blue-500/10 text-blue-400 border border-blue-500/20"
          >
            {{ tech.trim() }}
          </span>
        </div>

        <div class="text-neutral-300 leading-relaxed whitespace-pre-wrap">
          {{ currentWork.content }}
        </div>

        <!-- 链接区域 -->
        <div class="flex gap-4 pt-4 border-t border-white/[0.1] mt-4">
          <a 
            v-if="currentWork.demoUrl" 
            :href="currentWork.demoUrl" 
            target="_blank"
            class="flex items-center gap-2 text-blue-400 hover:text-blue-300 transition-colors"
          >
            <el-icon><Monitor /></el-icon> 在线演示
          </a>
          <a 
            v-if="currentWork.repoUrl" 
            :href="currentWork.repoUrl" 
            target="_blank"
            class="flex items-center gap-2 text-neutral-400 hover:text-white transition-colors"
          >
            <el-icon><Link /></el-icon> 源码仓库
          </a>
        </div>
      </div>
    </el-dialog>
    <!-- Submit/Edit Dialog -->
    <el-dialog
      v-model="showSubmitDialog"
      :title="isEditMode ? '编辑优秀作品' : '提交优秀作品'"
      width="600px"
      class="custom-dark-dialog"
    >
      <el-form :model="submitForm" label-position="top" class="custom-dark-form">
        <el-form-item label="作品标题">
          <el-input v-model="submitForm.title" placeholder="请输入作品标题" />
        </el-form-item>
        <el-form-item label="作品分类">
          <el-select v-model="submitForm.category" placeholder="请选择分类" class="w-full">
            <el-option label="毕业设计" value="thesis" />
            <el-option label="课程作业" value="homework" />
            <el-option label="竞赛作品" value="contest" />
          </el-select>
        </el-form-item>
        <el-form-item label="技术栈">
          <el-input v-model="submitForm.techStack" placeholder="例如：Vue3, Spring Boot, MySQL" />
        </el-form-item>
        <el-form-item label="作品描述">
          <el-input v-model="submitForm.description" type="textarea" rows="4" placeholder="请简要介绍作品功能和亮点" />
        </el-form-item>
        <el-form-item label="演示链接 (可选)">
          <el-input v-model="submitForm.demoUrl" placeholder="在线演示地址" />
        </el-form-item>
        <el-form-item label="仓库链接 (可选)">
          <el-input v-model="submitForm.repoUrl" placeholder="GitHub/Gitee 仓库地址" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <button @click="showSubmitDialog = false" class="px-4 py-2 text-neutral-400 hover:text-white transition-colors mr-2">取消</button>
          <button @click="handleSubmit" class="px-4 py-2 bg-green-600 hover:bg-green-500 text-white rounded-lg transition-colors">
            {{ isEditMode ? '确认修改' : '确认提交' }}
          </button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch, computed } from 'vue'
import { Trophy, Star, Delete, Edit, Monitor, Link, StarFilled, User } from '@element-plus/icons-vue'
import { listWorks, deleteWork, submitWork, updateWork, likeWork } from '@/api/work'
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
const userId = computed(() => userInfo.value.id)

const activeType = ref('all')
const showDetail = ref(false)
const showSubmitDialog = ref(false)
const isEditMode = ref(false)
const currentWork = ref(null)
const works = ref([])
const loading = ref(false)

const submitForm = reactive({
  id: null,
  title: '',
  category: '',
  techStack: '',
  description: '',
  demoUrl: '',
  repoUrl: ''
})

const openSubmitDialog = () => {
  isEditMode.value = false
  Object.keys(submitForm).forEach(key => submitForm[key] = '')
  showSubmitDialog.value = true
}

const openEditDialog = (work) => {
  isEditMode.value = true
  submitForm.id = work.id
  submitForm.title = work.title
  submitForm.category = work.category
  submitForm.techStack = work.techStack
  submitForm.description = work.description
  submitForm.demoUrl = work.demoUrl
  submitForm.repoUrl = work.repoUrl
  showSubmitDialog.value = true
}

const handleSubmit = async () => {
  if (!submitForm.title || !submitForm.category) {
    ElMessage.warning('请填写必填项')
    return
  }
  
  try {
    if (isEditMode.value) {
      await updateWork(submitForm)
      ElMessage.success('修改成功')
    } else {
      await submitWork(submitForm)
      ElMessage.success('提交成功，等待审核')
    }
    showSubmitDialog.value = false
    fetchData()
  } catch (error) {
    console.error(error)
  }
}

const types = [
  { label: '全部', value: 'all' },
  { label: '毕业设计', value: 'thesis' },
  { label: '课程作业', value: 'homework' },
  { label: '竞赛作品', value: 'contest' },
]

const categoryMap = {
  'thesis': '毕业设计',
  'homework': '课程作业',
  'contest': '竞赛作品'
}

const defaultCovers = [
  'https://images.unsplash.com/photo-1517694712202-14dd9538aa97?w=800&auto=format&fit=crop&q=60',
  'https://images.unsplash.com/photo-1555066931-4365d14bab8c?w=800&auto=format&fit=crop&q=60',
  'https://images.unsplash.com/photo-1498050108023-c5249f4df085?w=800&auto=format&fit=crop&q=60',
  'https://images.unsplash.com/photo-1537432376769-00f5c2f4c8d2?w=800&auto=format&fit=crop&q=60'
]

const getLikedWorks = () => {
  try {
    const liked = localStorage.getItem(`liked_works_${userId.value}`)
    return liked ? JSON.parse(liked) : []
  } catch (e) {
    return []
  }
}

const saveLikedWork = (workId) => {
  const liked = getLikedWorks()
  if (!liked.includes(workId)) {
    liked.push(workId)
    localStorage.setItem(`liked_works_${userId.value}`, JSON.stringify(liked))
  }
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await listWorks({
      category: activeType.value === 'all' ? undefined : activeType.value
    })
    const likedWorks = getLikedWorks()
    
    const isImageUrl = (url) => {
      if (!url) return false
      if (url.includes('images.unsplash.com')) return true
      return /\.(jpeg|jpg|gif|png|webp|bmp)($|\?)/i.test(url)
    }

    const dataList = (res && res.data) ? res.data : []
    works.value = dataList.map(item => ({
      ...item,
      desc: item.description,
      author: item.authorName,
      // 只有当 demoUrl 是有效的图片链接时才作为封面
      // 检查是否包含图片扩展名，且不是普通网页链接
      cover: isImageUrl(item.demoUrl) ? item.demoUrl : null,
      likes: item.likeCount,
      isLiked: likedWorks.includes(item.id), // 根据本地存储判断点赞状态
      date: dayjs(item.createTime).format('YYYY-MM-DD'),
      content: item.description,
      categoryLabel: categoryMap[item.category] || item.category || '其他',
      // 确保保留原始字段
      demoUrl: item.demoUrl,
      repoUrl: item.repoUrl,
      techStack: item.techStack
    }))
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

watch(activeType, () => {
  fetchData()
})

const openDetail = (work) => {
  currentWork.value = work
  showDetail.value = true
}

const handleLike = async (work) => {
  if (work.isLiked) {
    ElMessage.warning('你已经点过赞了')
    return
  }
  try {
    await likeWork(work.id)
    work.likes++
    work.isLiked = true
    saveLikedWork(work.id) // 保存到本地存储
    ElMessage.success('点赞成功')
  } catch (error) {
    console.error(error)
  }
}

const handleDelete = (work) => {
  ElMessageBox.confirm(
    '确定要删除这个作品吗？',
    '删除确认',
    {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning',
      customClass: 'custom-dark-dialog'
    }
  ).then(async () => {
    try {
      await deleteWork(work.id)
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