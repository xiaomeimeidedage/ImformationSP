<template>
  <div class="space-y-6" v-loading="loading">
    <!-- Back Button -->
    <div class="flex items-center gap-2 text-neutral-400 hover:text-white cursor-pointer transition-colors w-fit" @click="$router.back()">
      <el-icon><ArrowLeft /></el-icon>
      <span>返回列表</span>
    </div>

    <!-- Assignment Info -->
    <div v-if="assignment" class="bg-neutral-900 border border-white/[0.1] rounded-xl p-8">
      <div class="flex justify-between items-start mb-6">
        <div>
          <h1 class="text-3xl font-bold text-white mb-2">{{ assignment.title }}</h1>
          <div class="flex items-center gap-4 text-neutral-400">
            <span class="flex items-center gap-1">
              <el-icon><Calendar /></el-icon>
              截止时间: {{ formatTime(assignment.deadline) }}
            </span>
            <el-tag :type="isOverdue ? 'danger' : 'primary'" effect="dark">
              {{ isOverdue ? '已截止' : '进行中' }}
            </el-tag>
          </div>
        </div>
        <div v-if="canManage" class="flex gap-2">
           <!-- Teacher Actions -->
           <el-button type="primary" link @click="editAssignment">编辑</el-button>
           <el-button type="danger" link @click="handleDelete">删除</el-button>
        </div>
      </div>

      <div class="prose prose-invert max-w-none mb-8">
        <div class="whitespace-pre-wrap text-neutral-300">{{ assignment.description }}</div>
      </div>

      <!-- Attachments (Teacher's) -->
      <!-- TODO: Fetch and display teacher's attachments -->
    </div>

    <!-- Student Submission Section -->
    <div v-if="isStudent" class="bg-neutral-900 border border-white/[0.1] rounded-xl p-8">
      <h2 class="text-xl font-bold text-white mb-6 flex items-center gap-2">
        <el-icon><EditPen /></el-icon>
        我的提交
      </h2>

      <div v-if="submission" class="mb-6 p-4 bg-white/[0.05] rounded-lg">
        <div class="flex justify-between items-center mb-4">
          <div class="flex items-center gap-2">
            <span class="text-neutral-400">提交状态:</span>
            <el-tag type="success" effect="dark">已提交 (v{{ submission.version }})</el-tag>
            <span class="text-xs text-neutral-500 ml-2">提交时间: {{ formatTime(submission.submittedAt) }}</span>
          </div>
          <div v-if="submission.status === 'GRADED'">
             <el-tag type="warning">已评分</el-tag>
          </div>
        </div>
        <div class="text-white mb-4 whitespace-pre-wrap">{{ submission.content }}</div>
        <!-- Student Files -->
        <!-- TODO: Display submitted files -->
      </div>

      <div v-if="!isOverdue">
        <el-form :model="submitForm" label-position="top">
          <el-form-item label="提交内容">
            <el-input 
              v-model="submitForm.content" 
              type="textarea" 
              rows="6" 
              placeholder="请输入您的作业内容..."
            />
          </el-form-item>
          <el-form-item label="附件上传">
             <el-upload
               class="upload-demo w-full"
               drag
               action="#"
               :http-request="handleUpload"
               :file-list="fileList"
               multiple
             >
               <el-icon class="el-icon--upload"><upload-filled /></el-icon>
               <div class="el-upload__text">拖拽文件到此处或 <em>点击上传</em></div>
             </el-upload>
          </el-form-item>
          <el-button type="primary" size="large" @click="handleSubmit" :loading="submitting">
            {{ submission ? '更新提交' : '提交作业' }}
          </el-button>
        </el-form>
      </div>
      <div v-else class="text-center py-4 text-neutral-500">
        作业已截止，无法提交
      </div>
    </div>

    <!-- Teacher Grading Section -->
    <div v-if="canManage" class="bg-neutral-900 border border-white/[0.1] rounded-xl p-8">
      <h2 class="text-xl font-bold text-white mb-6 flex items-center gap-2">
        <el-icon><DataAnalysis /></el-icon>
        提交情况
      </h2>
      
      <el-table :data="allSubmissions" style="width: 100%" class="custom-table">
        <el-table-column prop="studentId" label="学生ID" width="120" />
        <el-table-column label="提交时间" width="180">
          <template #default="scope">
            {{ formatTime(scope.row.submittedAt) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="120">
          <template #default="scope">
             <el-tag :type="scope.row.status === 'GRADED' ? 'success' : 'primary'">{{ scope.row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="内容预览" show-overflow-tooltip>
          <template #default="scope">
            {{ scope.row.content }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button size="small" @click="viewSubmission(scope.row)">查看详情</el-button>
            <el-button 
              v-if="scope.row.status !== 'GRADED'"
              type="primary" 
              size="small" 
              @click="markGraded(scope.row)"
            >
              标记已阅
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- Submission Detail Dialog (Teacher View) -->
    <el-dialog v-model="detailDialogVisible" title="提交详情" width="600px" class="custom-dialog">
       <div v-if="currentSubmission">
         <p class="text-neutral-400 mb-2">学生ID: {{ currentSubmission.studentId }}</p>
         <p class="text-neutral-400 mb-4">提交时间: {{ formatTime(currentSubmission.submittedAt) }}</p>
         <div class="bg-white/[0.05] p-4 rounded mb-4 text-white whitespace-pre-wrap">
           {{ currentSubmission.content }}
         </div>
         <!-- Files -->
       </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowLeft, Calendar, EditPen, UploadFilled, DataAnalysis } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAssignment, deleteAssignment } from '@/api/assignment'
import { getMySubmission, submitAssignment, listSubmissions, gradeSubmission } from '@/api/submission'
import { uploadFile } from '@/api/file'
import dayjs from 'dayjs'

const route = useRoute()
const router = useRouter()
const assignmentId = route.params.id
const loading = ref(false)
const submitting = ref(false)
const assignment = ref(null)
const submission = ref(null)
const allSubmissions = ref([])
const fileList = ref([])
const uploadedFileNames = ref([])

const detailDialogVisible = ref(false)
const currentSubmission = ref(null)

const submitForm = ref({
  content: ''
})

const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}').userInfo || {}
const canManage = computed(() => userInfo.role === 'TEACHER' || userInfo.role === 'ADMIN')
const isStudent = computed(() => userInfo.role === 'STUDENT')
const isOverdue = computed(() => assignment.value && dayjs().isAfter(dayjs(assignment.value.deadline)))

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getAssignment(assignmentId)
    if (res.code === 200) {
      assignment.value = res.data
    } else {
      ElMessage.error(res.msg)
      router.back()
      return
    }

    if (isStudent.value) {
      const subRes = await getMySubmission(assignmentId)
      if (subRes.code === 200 && subRes.data) {
        submission.value = subRes.data
        submitForm.value.content = subRes.data.content
        // Files need to be loaded separately if we implement fetching files API
      }
    }

    if (canManage.value) {
      const listRes = await listSubmissions(assignmentId)
      if (listRes.code === 200) {
        allSubmissions.value = listRes.data
      }
    }
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const formatTime = (time) => dayjs(time).format('YYYY-MM-DD HH:mm')

const handleUpload = async (options) => {
  try {
    const res = await uploadFile(options.file)
    if (res.code === 200) {
      uploadedFileNames.value.push(res.data)
      options.onSuccess(res)
    } else {
      options.onError(new Error(res.msg))
    }
  } catch (e) {
    options.onError(e)
  }
}

const handleSubmit = async () => {
  if (!submitForm.value.content && uploadedFileNames.value.length === 0) {
    ElMessage.warning('请输入内容或上传文件')
    return
  }
  
  submitting.value = true
  try {
    const payload = {
      content: submitForm.value.content,
      files: uploadedFileNames.value
    }
    const res = await submitAssignment(assignmentId, payload)
    if (res.code === 200) {
      ElMessage.success('提交成功')
      fetchData()
    } else {
      ElMessage.error(res.msg)
    }
  } catch (e) {
    console.error(e)
  } finally {
    submitting.value = false
  }
}

const handleDelete = async () => {
  try {
    await ElMessageBox.confirm('确定要删除该作业吗？', '提示', { type: 'warning' })
    const res = await deleteAssignment(assignmentId)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      router.back()
    }
  } catch (e) {}
}

const editAssignment = () => {
  // Reuse create dialog or create edit page
  ElMessage.info('编辑功能待完善')
}

const viewSubmission = (sub) => {
  currentSubmission.value = sub
  detailDialogVisible.value = true
}

const markGraded = async (sub) => {
  try {
    const res = await gradeSubmission(sub.id, 'GRADED')
    if (res.code === 200) {
      ElMessage.success('已标记')
      sub.status = 'GRADED'
    }
  } catch (e) {}
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.custom-table {
  --el-table-bg-color: transparent;
  --el-table-tr-bg-color: transparent;
  --el-table-header-bg-color: rgba(255, 255, 255, 0.05);
  --el-table-row-hover-bg-color: rgba(255, 255, 255, 0.05);
  --el-table-border-color: rgba(255, 255, 255, 0.1);
  --el-text-color-regular: #e5e5e5;
  color: white;
}
</style>
