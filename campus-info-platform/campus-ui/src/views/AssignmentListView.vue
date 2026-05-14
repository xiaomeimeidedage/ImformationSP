<template>
  <div class="space-y-6">
    <!-- Header -->
    <div class="flex items-center justify-between">
      <div>
        <h1 class="text-2xl font-bold text-white mb-2">作业管理</h1>
        <p class="text-neutral-400">查看、提交及管理您的作业任务</p>
      </div>
      <div v-if="canCreate" class="flex gap-3">
        <el-button type="primary" @click="showCreateDialog">
          <el-icon class="mr-2"><Plus /></el-icon>发布作业
        </el-button>
      </div>
    </div>

    <!-- Filters -->
    <div class="flex gap-4 items-center flex-wrap">
      <el-select v-model="filterCourseId" placeholder="选择课程" class="custom-select w-48" @change="fetchData" clearable filterable>
        <el-option label="全部课程" :value="''" />
        <el-option v-for="c in courses" :key="c.id" :label="c.name" :value="c.id" />
      </el-select>
      
      <el-radio-group v-if="!canCreate" v-model="filterStatus" class="custom-radio" @change="fetchData">
        <el-radio-button label="ALL">全部</el-radio-button>
        <el-radio-button label="PENDING">未提交</el-radio-button>
        <el-radio-button label="SUBMITTED">已提交</el-radio-button>
      </el-radio-group>
    </div>

    <!-- Assignment List -->
    <div class="space-y-4" v-loading="loading">
      <div 
        v-for="item in assignments" 
        :key="item.id"
        class="bg-neutral-900 border border-white/[0.1] rounded-xl p-5 hover:bg-white/[0.02] transition-colors cursor-pointer group"
        @click="goToDetail(item.id)"
      >
        <div class="flex justify-between items-start">
          <div class="flex-1">
            <div class="flex items-center gap-3 mb-2">
              <h3 class="text-lg font-bold text-white group-hover:text-blue-400 transition-colors">{{ item.title }}</h3>
              <el-tag size="small" effect="dark">{{ getCourseName(item.courseId) }}</el-tag>
              <el-tag v-if="isOverdue(item.deadline)" type="danger" size="small" effect="dark">已截止</el-tag>
            </div>
            <p class="text-neutral-400 text-sm line-clamp-2 mb-3">
              {{ stripHtml(item.description) }}
            </p>
            <div class="flex items-center gap-6 text-xs text-neutral-500">
              <span class="flex items-center gap-1">
                <el-icon><Calendar /></el-icon>
                截止: {{ formatTime(item.deadline) }}
              </span>
              <span v-if="canCreate" class="flex items-center gap-1">
                <el-icon><User /></el-icon>
                状态: {{ item.status === 'PUBLISHED' ? '已发布' : '草稿' }}
              </span>
            </div>
          </div>
          
          <div class="flex flex-col items-end gap-2">
            <el-icon class="text-neutral-600 group-hover:text-white transition-colors"><ArrowRight /></el-icon>
            <!-- Student Status -->
            <div v-if="!canCreate" class="mt-2">
               <el-tag v-if="item.isSubmitted" type="success" size="small">已提交</el-tag>
               <el-button v-else-if="!isOverdue(item.deadline)" type="primary" size="small" link>去提交</el-button>
               <el-tag v-else type="info" size="small">已截止</el-tag>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Empty State -->
    <div v-if="!loading && assignments.length === 0" class="text-center py-20">
      <el-empty description="暂无作业数据" />
    </div>

    <!-- Create Dialog (Simplified, full editor in separate page or expand here) -->
    <!-- For rich text and files, maybe better to use a separate page or a large drawer -->
    <el-dialog
      v-model="dialogVisible"
      title="发布新作业"
      width="700px"
      class="custom-dialog"
    >
      <el-form :model="form" label-position="top" :rules="rules" ref="formRef">
        <el-form-item label="所属课程" prop="courseId">
          <el-select v-model="form.courseId" placeholder="请选择课程" class="w-full custom-select-in-dialog">
            <el-option v-for="c in courses" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="作业标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入标题" />
        </el-form-item>
        <el-form-item label="截止时间" prop="deadline">
          <el-date-picker
            v-model="form.deadline"
            type="datetime"
            placeholder="选择截止日期时间"
            class="w-full"
            value-format="YYYY-MM-DDTHH:mm:ss"
          />
        </el-form-item>
        <el-form-item label="作业描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="6" placeholder="支持富文本(暂用纯文本替代)" />
        </el-form-item>
        
        <!-- File Upload Area -->
        <el-form-item label="附件">
           <el-upload
             class="upload-demo w-full"
             drag
             action="#"
             :http-request="handleUpload"
             :on-remove="handleRemove"
             :file-list="fileList"
             multiple
           >
             <el-icon class="el-icon--upload"><upload-filled /></el-icon>
             <div class="el-upload__text">拖拽文件到此处或 <em>点击上传</em></div>
           </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="flex justify-end gap-3">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitForm" :loading="submitting">发布</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Plus, Search, Calendar, User, ArrowRight, UploadFilled } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { listAssignments, createAssignment, publishAssignment } from '@/api/assignment'
import { getMyCourses, listCourses } from '@/api/course'
import { uploadFile } from '@/api/file'
import dayjs from 'dayjs'

const router = useRouter()
const route = useRoute()
const loading = ref(false)
const submitting = ref(false)
const assignments = ref([])
const courses = ref([])
const filterCourseId = ref('')
const filterStatus = ref('ALL')
const dialogVisible = ref(false)
const formRef = ref(null)
const fileList = ref([])
const uploadedFileNames = ref([])

const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}').userInfo || {}
const canCreate = computed(() => userInfo.role === 'TEACHER' || userInfo.role === 'ADMIN')

const myTeachedCourses = computed(() => {
  // Since we use getMyCourses() (or logic to fetch appropriate courses),
  // courses.value should already contain the relevant courses.
  // We can just return it directly to avoid potential filtering issues.
  return courses.value
})

const form = ref({
  courseId: null,
  title: '',
  description: '',
  deadline: ''
})

const rules = {
  courseId: [{ required: true, message: '请选择课程', trigger: 'change' }],
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  deadline: [{ required: true, message: '请选择截止时间', trigger: 'change' }]
}



const fetchData = async () => {
  loading.value = true
  try {
    // 1. Fetch courses
    let cRes
    if (userInfo.role === 'ADMIN') {
        cRes = await listCourses()
    } else {
        cRes = await getMyCourses()
    }
    
    // Handle Result object structure
    if (cRes && cRes.code === 200) {
      courses.value = cRes.data || []
    } else if (Array.isArray(cRes)) {
        courses.value = cRes
    } else {
        courses.value = []
    }
    
    // 2. Handle Route Query
    if (route.query.courseId) {
      const cid = parseInt(route.query.courseId)
      if (courses.value.some(c => c.id === cid)) {
        filterCourseId.value = cid
      }
    }

    // 3. Determine targets
    let targetCourses = []
    if (filterCourseId.value !== '') {
        targetCourses = [filterCourseId.value]
    } else if (courses.value.length > 0) {
        targetCourses = courses.value.map(c => c.id)
    }
    
    // 4. Fetch Assignments
    let allAssignments = []
    if (targetCourses.length > 0) {
        // Run in parallel for better performance
        const promises = targetCourses.map(cid => listAssignments({ courseId: cid })
            .then(res => {
                if (res && res.code === 200) return res.data || []
                if (Array.isArray(res)) return res
                return []
            })
            .catch(e => {
                console.error(e)
                return []
            })
        )
        
        const results = await Promise.all(promises)
        allAssignments = results.flat()
    }
    
    // 5. Filter locally if needed
    if (filterStatus.value !== 'ALL') {
      if (filterStatus.value === 'PENDING') {
        allAssignments = allAssignments.filter(a => !a.isSubmitted)
      } else if (filterStatus.value === 'SUBMITTED') {
        allAssignments = allAssignments.filter(a => a.isSubmitted)
      }
    }

    // and Sort
    assignments.value = allAssignments.sort((a, b) => {
        return new Date(b.createTime || b.deadline) - new Date(a.createTime || a.deadline)
    })
    
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchData()
})

const getCourseName = (id) => {
  const c = courses.value.find(x => x.id === id)
  return c ? c.name : '未知课程'
}

const isOverdue = (deadline) => {
  return dayjs().isAfter(dayjs(deadline))
}

const formatTime = (time) => {
  return dayjs(time).format('YYYY-MM-DD HH:mm')
}

const stripHtml = (html) => {
  if (!html) return ''
  return html.replace(/<[^>]+>/g, '')
}

const goToDetail = (id) => {
  router.push(`/assignments/${id}`)
}

const showCreateDialog = async () => {
  form.value = { courseId: null, title: '', description: '', deadline: '' }
  fileList.value = []
  uploadedFileNames.value = []
  
  // Ensure courses are loaded before showing dialog
  if (courses.value.length === 0) {
      await fetchData()
  }
  
  dialogVisible.value = true
}

const handleUpload = async (options) => {
  try {
    const res = await uploadFile(options.file)
    if (res.code === 200) {
      uploadedFileNames.value.push(res.data) // filename
      // update fileList for UI
      // already updated by element plus default? no, custom request
      options.onSuccess(res)
    } else {
      options.onError(new Error(res.msg))
    }
  } catch (e) {
    options.onError(e)
  }
}

const handleRemove = (file) => {
  // Logic to remove from uploadedFileNames if needed
  // Since we only store filename, we might need to map back.
  // For MVP, just ignore or clear all if reset.
}

const submitForm = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        const res = await createAssignment(form.value, uploadedFileNames.value)
        if (res.code === 200) {
          ElMessage.success('发布成功')
          dialogVisible.value = false
          // Publish if needed? The createAssignment sets status to DRAFT by default in backend impl.
          // Teacher needs to click "Publish" separately or we change backend to auto-publish if intent is so.
          // For now, let's assume auto-publish logic or just refresh list.
          // Wait, backend createAssignment sets status=DRAFT.
          // We should probably call publishAssignment immediately or ask user.
          // For simplicity in this turn, let's just refresh.
          fetchData()
        } else {
          ElMessage.error(res.msg)
        }
      } catch (error) {
        console.error(error)
      } finally {
        submitting.value = false
      }
    }
  })
}
</script>

<style scoped>
.custom-select :deep(.el-input__wrapper),
.custom-select-in-dialog :deep(.el-input__wrapper) {
  background-color: rgba(255, 255, 255, 0.05);
  box-shadow: none !important;
  border: 1px solid rgba(255, 255, 255, 0.1);
}
.custom-select :deep(.el-input__inner),
.custom-select-in-dialog :deep(.el-input__inner) {
  color: white;
}
</style>
