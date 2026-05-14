<template>
  <div class="space-y-6">
    <!-- Header -->
    <div class="flex items-center justify-between">
      <div>
        <h1 class="text-2xl font-bold text-white mb-2">课程管理</h1>
        <p class="text-neutral-400">管理您的课程及学生名单</p>
      </div>
      <div v-if="canCreateCourse" class="flex gap-3">
        <el-button type="primary" @click="showCreateDialog">
          <el-icon class="mr-2"><Plus /></el-icon>创建课程
        </el-button>
      </div>
    </div>

    <!-- Search -->
    <div class="flex gap-4">
      <div class="relative flex-1 max-w-md">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索课程名称或代码..."
          class="custom-input"
          :prefix-icon="Search"
          clearable
          @input="handleSearch"
        />
      </div>
    </div>

    <!-- Course List -->
    <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6" v-loading="loading">
      <div 
        v-for="course in courses" 
        :key="course.id"
        class="bg-neutral-900 border border-white/[0.1] rounded-xl p-5 hover:border-blue-500/50 transition-all duration-300 group relative overflow-hidden"
      >
        <div class="absolute inset-0 bg-gradient-to-br from-blue-500/5 to-purple-500/5 opacity-0 group-hover:opacity-100 transition-opacity"></div>
        
        <div class="relative z-10">
          <div class="flex justify-between items-start mb-4">
            <div>
              <h3 class="text-lg font-bold text-white mb-1">{{ course.name }}</h3>
              <p class="text-sm text-blue-400 font-mono">{{ course.code }}</p>
            </div>
            <el-tag v-if="isMyCourse(course)" type="success" size="small" effect="dark">已加入</el-tag>
          </div>
          
          <p class="text-neutral-400 text-sm mb-4 line-clamp-2 h-10">
            {{ course.description || '暂无描述' }}
          </p>
          
          <div class="flex items-center justify-between pt-4 border-t border-white/[0.05]">
            <div class="text-xs text-neutral-500">
              教师ID: {{ course.teacherId }}
            </div>
            <div class="flex gap-2">
              <template v-if="canCreateCourse && course.teacherId === userInfo.id">
                <el-button type="primary" link @click="editCourse(course)">编辑</el-button>
                <el-button type="primary" link @click="viewStudents(course)">学生名单</el-button>
                <el-button type="primary" link @click="goToAssignments(course)">作业管理</el-button>
              </template>
              <template v-else-if="!isMyCourse(course) && userInfo.role === 'STUDENT'">
                <el-button type="primary" size="small" @click="handleEnroll(course)">加入课程</el-button>
              </template>
              <template v-else-if="isMyCourse(course) && userInfo.role === 'STUDENT'">
                <el-button type="danger" link size="small" @click="handleUnenroll(course)">退出</el-button>
              </template>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Empty State -->
    <div v-if="!loading && courses.length === 0" class="text-center py-20">
      <el-empty description="暂无课程数据" :image-size="200" />
    </div>

    <!-- Create/Edit Dialog -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑课程' : '创建课程'"
      width="500px"
      class="custom-dialog"
    >
      <el-form :model="form" label-position="top" :rules="rules" ref="formRef">
        <el-form-item label="课程名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入课程名称" />
        </el-form-item>
        <el-form-item label="课程代码" prop="code">
          <el-input v-model="form.code" placeholder="请输入唯一课程代码" :disabled="isEdit" />
        </el-form-item>
        <el-form-item label="课程描述" prop="description">
          <el-input v-model="form.description" type="textarea" rows="4" placeholder="请输入课程描述" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="flex justify-end gap-3">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitForm" :loading="submitting">确定</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- Students List Dialog -->
    <el-dialog
      v-model="studentsDialogVisible"
      title="选课学生名单"
      width="600px"
      class="custom-dialog"
    >
      <el-table :data="enrolledStudents" style="width: 100%" max-height="400">
        <el-table-column prop="username" label="学号" width="150" />
        <el-table-column prop="realName" label="姓名" width="150" />
        <el-table-column label="操作" width="120">
          <template #default="scope">
             <el-button type="danger" link size="small" @click="removeStudent(scope.row)">移除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { Search, Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listCourses, createCourse, updateCourse, enrollStudent, unenrollStudent, getCourseStudents, getMyCourses } from '@/api/course'

const router = useRouter()

const loading = ref(false)
const submitting = ref(false)
const courses = ref([])
const myCourseIds = ref(new Set())
const searchKeyword = ref('')
const dialogVisible = ref(false)
const studentsDialogVisible = ref(false)
const enrolledStudents = ref([])
const currentCourseId = ref(null)
const isEdit = ref(false)
const formRef = ref(null)

const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}').userInfo || {}
const canCreateCourse = computed(() => userInfo.role === 'TEACHER' || userInfo.role === 'ADMIN')

const form = ref({
  id: null,
  name: '',
  code: '',
  description: ''
})

const rules = {
  name: [{ required: true, message: '请输入课程名称', trigger: 'blur' }],
  code: [{ required: true, message: '请输入课程代码', trigger: 'blur' }]
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await listCourses({ keyword: searchKeyword.value })
    if (res.code === 200) {
      courses.value = res.data
    }
    
    // Fetch my enrollments if student
    if (userInfo.role === 'STUDENT') {
      const myRes = await getMyCourses()
      if (myRes.code === 200) {
        myCourseIds.value = new Set(myRes.data.map(c => c.id))
      }
    }
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  fetchData()
}

const isMyCourse = (course) => {
  return myCourseIds.value.has(course.id)
}

const showCreateDialog = () => {
  isEdit.value = false
  form.value = { name: '', code: '', description: '' }
  dialogVisible.value = true
}

const editCourse = (course) => {
  isEdit.value = true
  form.value = { ...course }
  dialogVisible.value = true
}

const submitForm = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    
    // Validation passed
    if (submitting.value) return
    submitting.value = true
    
    try {
      const api = isEdit.value ? updateCourse : createCourse
      const res = await api(form.value)
      if (res.code === 200) {
        ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
        dialogVisible.value = false
        fetchData()
      } else {
        ElMessage.error(res.msg || '操作失败')
      }
    } catch (error) {
      console.error(error)
      ElMessage.error('网络请求失败')
    } finally {
      submitting.value = false
    }
  } catch (e) {
    // Validation failed
    console.warn('Validation failed')
  }
}

const handleEnroll = async (course) => {
  try {
    const res = await enrollStudent(course.id)
    if (res.code === 200) {
      ElMessage.success('加入课程成功')
      myCourseIds.value.add(course.id)
    } else {
      ElMessage.error(res.msg)
    }
  } catch (error) {
    console.error(error)
  }
}

const handleUnenroll = async (course) => {
  try {
    await ElMessageBox.confirm('确定要退出该课程吗？', '提示', { type: 'warning' })
    const res = await unenrollStudent(course.id)
    if (res.code === 200) {
      ElMessage.success('已退出课程')
      myCourseIds.value.delete(course.id)
    }
  } catch (e) {
    // cancelled
  }
}

const viewStudents = async (course) => {
  currentCourseId.value = course.id
  studentsDialogVisible.value = true
  try {
    const res = await getCourseStudents(course.id)
    if (res.code === 200) {
      enrolledStudents.value = res.data
    }
  } catch (error) {
    console.error(error)
  }
}

const removeStudent = async (student) => {
  // reusing unenroll api but passing studentId? 
  // Wait, backend API /unenroll takes current user from token. 
  // Need Admin/Teacher specific unenroll endpoint or modify backend to accept studentId for teachers.
  // Current backend CourseController.unenroll uses `getUserFromRequest(request)` which is the caller.
  // So a teacher cannot unenroll a student with that API.
  // TODO: Update backend to support teacher removing student.
  // For now, show message.
  ElMessage.warning('暂未实现教师移除学生功能')
}

const goToAssignments = (course) => {
  router.push({
    name: 'assignments',
    query: { courseId: course.id }
  })
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.custom-input :deep(.el-input__wrapper) {
  background-color: rgba(255, 255, 255, 0.05);
  box-shadow: none !important;
  border: 1px solid rgba(255, 255, 255, 0.1);
  color: white;
}
.custom-input :deep(.el-input__inner) {
  color: white;
}
</style>
