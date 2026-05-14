<template>
  <div class="space-y-6">
    <!-- Header & Search -->
    <div class="flex flex-col md:flex-row justify-between items-start md:items-center gap-4 bg-neutral-900/50 p-4 rounded-2xl border border-white/[0.1] backdrop-blur-sm">
      <h2 class="text-2xl font-bold text-white flex items-center gap-2">
        <el-icon class="text-blue-500"><Reading /></el-icon>
        课程资料库
      </h2>
      <div class="flex flex-wrap items-center gap-3 w-full md:w-auto">
        <el-input
          v-model="searchQuery.keyword"
          placeholder="搜索资料名称..."
          prefix-icon="Search"
          class="custom-dark-input w-48"
          clearable
          @keyup.enter="handleSearch"
        />
        <el-input
          v-model="searchQuery.courseName"
          placeholder="课程名称"
          class="custom-dark-input w-32"
          clearable
          @keyup.enter="handleSearch"
        />
        <el-select 
            v-model="searchQuery.semester" 
            placeholder="选择学期" 
            class="custom-dark-select w-36"
            clearable
            @change="handleSearch"
          >
            <el-option 
              v-for="item in semesterOptions" 
              :key="item.value" 
              :label="item.label" 
              :value="item.value" 
            />
          </el-select>
        <button 
          @click="handleSearch"
          class="px-4 py-2 bg-blue-600 hover:bg-blue-500 text-white rounded-lg transition-colors text-sm font-medium"
        >
          搜索
        </button>
        <button 
          v-if="canUpload"
          @click="openUploadDialog"
          class="px-4 py-2 bg-gradient-to-r from-emerald-500 to-teal-500 hover:from-emerald-400 hover:to-teal-400 text-white rounded-lg transition-all shadow-[0_0_15px_rgba(16,185,129,0.3)] text-sm font-medium flex items-center gap-1"
        >
          <el-icon><Upload /></el-icon> 上传资料
        </button>
      </div>
    </div>

    <!-- Material List -->
    <div v-loading="loading" element-loading-background="rgba(0, 0, 0, 0.8)" class="min-h-[300px]">
      <div v-if="materials.length > 0" class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
        <div 
          v-for="item in materials" 
          :key="item.id"
          class="group bg-neutral-900 border border-white/[0.1] rounded-xl p-5 hover:border-blue-500/[0.3] transition-all duration-300 hover:-translate-y-1 relative overflow-hidden"
        >
          <!-- Hover Gradient -->
          <div class="absolute inset-0 bg-gradient-to-br from-blue-500/[0.05] to-transparent opacity-0 group-hover:opacity-100 transition-opacity pointer-events-none"></div>

          <div class="relative z-10">
            <div class="flex justify-between items-start mb-3">
              <div class="p-2 bg-blue-500/[0.1] rounded-lg text-blue-400">
                <el-icon :size="24"><Document /></el-icon>
              </div>
              <span class="text-xs text-neutral-500 bg-neutral-800 px-2 py-1 rounded border border-white/[0.05]">
                {{ item.semester }}
              </span>
            </div>
            
            <h3 class="text-lg font-bold text-white mb-1 truncate" :title="item.title">{{ item.title }}</h3>
            <p class="text-sm text-blue-400 mb-3">{{ item.courseName }}</p>
            
            <p class="text-sm text-neutral-400 line-clamp-2 mb-4 h-10">
              {{ item.description || '暂无描述' }}
            </p>
            
            <div class="flex items-center justify-between text-xs text-neutral-500 border-t border-white/[0.1] pt-3">
              <div class="flex items-center gap-3">
                <span class="flex items-center gap-1">
                  <el-icon><User /></el-icon> {{ item.teacherName || '未知' }}
                </span>
                <span class="flex items-center gap-1">
                  <el-icon><Download /></el-icon> {{ item.downloadCount || 0 }}
                </span>
              </div>
              <div class="flex items-center gap-2">
                <span>{{ formatDate(item.createTime) }}</span>
                <button 
                  v-if="canUpload || item.teacherId === userInfo.id"
                  @click.stop="openEditDialog(item)"
                  class="p-1 text-neutral-500 hover:text-blue-500 transition-colors"
                  title="编辑"
                >
                  <el-icon><Edit /></el-icon>
                </button>
                <button 
                  v-if="canUpload || item.teacherId === userInfo.id"
                  @click.stop="handleDelete(item)"
                  class="p-1 text-neutral-500 hover:text-red-500 transition-colors"
                  title="删除"
                >
                  <el-icon><Delete /></el-icon>
                </button>
              </div>
            </div>

            <button 
              @click="handleDownload(item)"
              class="w-full mt-4 py-2 bg-neutral-800 hover:bg-blue-600 text-neutral-300 hover:text-white rounded-lg transition-colors text-sm font-medium flex items-center justify-center gap-2 group-hover:bg-blue-600/20 group-hover:text-blue-400"
            >
              <el-icon><Download /></el-icon> 下载资料
            </button>
          </div>
        </div>
      </div>
      
      <!-- Empty State -->
      <div v-else class="flex flex-col items-center justify-center py-20 text-neutral-500">
        <el-icon :size="60" class="mb-4 opacity-50"><Box /></el-icon>
        <p>暂无资料，换个关键词试试？</p>
      </div>
    </div>

    <!-- Upload Dialog -->
    <el-dialog
      v-model="showUploadDialog"
      :title="isEditMode ? '编辑课程资料' : '上传课程资料'"
      width="500px"
      class="custom-dark-dialog"
      :close-on-click-modal="false"
    >
      <el-form :model="uploadForm" label-position="top" class="custom-dark-form">
        <el-form-item label="资料标题">
          <el-input v-model="uploadForm.title" placeholder="例如：数据库系统复习提纲" />
        </el-form-item>
        <el-form-item label="课程名称">
          <el-input v-model="uploadForm.courseName" placeholder="例如：数据库系统原理" />
        </el-form-item>
        <el-form-item label="所属学期">
          <el-select v-model="uploadForm.semester" placeholder="请选择" class="w-full">
            <el-option 
              v-for="item in semesterOptions" 
              :key="item.value" 
              :label="item.label" 
              :value="item.value" 
            />
          </el-select>
        </el-form-item>
        <el-form-item label="资料描述">
          <el-input v-model="uploadForm.description" type="textarea" rows="3" />
        </el-form-item>
        <el-form-item label="文件附件" v-if="!isEditMode">
          <el-upload
            class="w-full"
            drag
            action="#"
            :auto-upload="false"
            :on-change="handleFileChange"
            :limit="1"
          >
            <el-icon class="el-icon--upload"><upload-filled /></el-icon>
            <div class="el-upload__text">
              拖拽文件到此处或 <em>点击上传</em>
            </div>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <button @click="showUploadDialog = false" class="px-4 py-2 text-neutral-400 hover:text-white transition-colors mr-2">取消</button>
          <button @click="submitUpload" class="px-4 py-2 bg-blue-600 hover:bg-blue-500 text-white rounded-lg transition-colors">
            {{ isEditMode ? '确认修改' : '确认上传' }}
          </button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { listMaterials as getMaterials, uploadMaterial, deleteMaterial, updateMaterial, downloadMaterial } from '@/api/material'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import { 
  Search, Upload, Document, User, Download, Box, UploadFilled, Reading, Delete, Edit
} from '@element-plus/icons-vue'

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

const canUpload = computed(() => userInfo.value.role === 'TEACHER' || userInfo.value.role === 'ADMIN')

const loading = ref(false)
const materials = ref([])
const showUploadDialog = ref(false)
const isEditMode = ref(false)
const uploadFile = ref(null)

const searchQuery = reactive({
  keyword: '',
  courseName: '',
  semester: ''
})

const uploadForm = reactive({
  id: null,
  title: '',
  courseName: '',
  semester: '',
  description: ''
})

const semesterOptions = computed(() => {
  const currentYear = new Date().getFullYear()
  const startYear = 2023
  const options = []
  // 生成从2023年到明年的学期选项
  for (let year = startYear; year <= currentYear + 1; year++) {
    options.push({ label: `${year}-${year + 1}-上学期`, value: `${year}-${year + 1}-上学期` })
    options.push({ label: `${year}-${year + 1}-下学期`, value: `${year}-${year + 1}-下学期` })
  }
  // 倒序排列，最新的学期在最前面
  return options.reverse()
})

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getMaterials(searchQuery)
    // Check if response is the standard Result object with code/data
    if (res && res.code === 200) {
        materials.value = res.data || []
    } else if (Array.isArray(res)) {
        // Fallback if interceptor returns data directly (legacy)
        materials.value = res
    } else {
        materials.value = []
    }
  } catch (error) {
    console.error(error)
    materials.value = []
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  fetchData()
}

const handleFileChange = (file) => {
  uploadFile.value = file.raw
}

const openEditDialog = (item) => {
  isEditMode.value = true
  uploadForm.id = item.id
  uploadForm.title = item.title
  uploadForm.courseName = item.courseName
  uploadForm.semester = item.semester
  uploadForm.description = item.description
  showUploadDialog.value = true
}

const openUploadDialog = () => {
  isEditMode.value = false
  uploadForm.id = null
  uploadForm.title = ''
  uploadForm.courseName = ''
  uploadForm.semester = ''
  uploadForm.description = ''
  uploadFile.value = null
  showUploadDialog.value = true
}

    const submitUpload = async () => {
      // Check if it's upload mode
      if (!isEditMode.value) {
        if (!uploadFile.value) {
          ElMessage.warning('请选择文件')
          return
        }
        
        // Prepare FormData
        const formData = new FormData()
        // Note: Key must match backend @RequestParam("file")
        formData.append('file', uploadFile.value) 
        formData.append('title', uploadForm.title)
        formData.append('courseName', uploadForm.courseName)
        formData.append('semester', uploadForm.semester)
        formData.append('description', uploadForm.description)
        // Ensure teacherId is passed if backend requires it from param, though usually backend gets it from token
        // Based on previous code, let's include it to be safe if backend uses it
        if (userInfo.value && userInfo.value.id) {
            formData.append('teacherId', userInfo.value.id)
        }

        try {
          // Call API
          const res = await uploadMaterial(formData)
          // Check response code
          if (res && res.code === 200) {
              ElMessage.success('上传成功')
              showUploadDialog.value = false
              // Clear form
              uploadForm.title = ''
              uploadForm.courseName = ''
              uploadForm.semester = ''
              uploadForm.description = ''
              uploadFile.value = null
              // Refresh list
              fetchData()
          } else {
              ElMessage.error(res ? res.msg : '上传失败，无响应')
          }
        } catch (error) {
          console.error(error)
          ElMessage.error('上传失败: ' + (error.message || '未知错误'))
        }
      } else {
        // Edit Mode Logic (Keep existing or update similarly)
        try {
          await updateMaterial(uploadForm)
          ElMessage.success('修改成功')
          showUploadDialog.value = false
          fetchData()
        } catch (error) {
           console.error(error)
           ElMessage.error('修改失败')
        }
      }
    }

const handleDownload = async (item) => {
  if (item.id) {
    try {
      const res = await downloadMaterial(item.id)
      // Check if response is Result object
      let fileName = ''
      if (res && res.code === 200) {
          fileName = res.data
      } else if (typeof res === 'string') {
          // Fallback if interceptor returns data directly
          fileName = res
      }

      if (fileName) {
        // Construct download URL
        // Use environment variable or default to localhost:8081
        const baseUrl = import.meta.env.VITE_API_URL || 'http://localhost:8081'
        // Ensure no double slash if baseUrl ends with /
        const finalUrl = `${baseUrl.replace(/\/$/, '')}/uploads/${fileName}`
        window.open(finalUrl)
      } else {
          ElMessage.error(res ? res.msg : '获取下载链接失败')
      }
    } catch (error) {
      console.error(error)
      ElMessage.error('下载失败')
    }
  } else {
    ElMessage.warning('文件链接无效')
  }
}

const handleDelete = (item) => {
  ElMessageBox.confirm(
    '确定要删除这个资料吗？',
    '删除确认',
    {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning',
      customClass: 'custom-dark-dialog'
    }
  ).then(async () => {
    try {
      await deleteMaterial(item.id)
      ElMessage.success('删除成功')
      fetchData()
    } catch (error) {
      console.error(error)
    }
  }).catch(() => {})
}

const formatDate = (date) => {
  return dayjs(date).format('YYYY-MM-DD')
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
/* Dark Theme Overrides for Element Plus Components */
:deep(.custom-dark-input .el-input__wrapper),
:deep(.custom-dark-select .el-input__wrapper) {
  background-color: rgba(255, 255, 255, 0.05) !important;
  box-shadow: none !important;
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 0.5rem;
}
:deep(.custom-dark-input .el-input__inner) {
  color: white !important;
}
/* 覆盖 Element Select 的下拉菜单背景 */
:deep(.el-select-dropdown),
:deep(.el-popper.is-light) {
  background-color: #1a1a1a !important;
  border: 1px solid rgba(255, 255, 255, 0.1) !important;
}
:deep(.el-select-dropdown__item) {
  color: #a1a1aa;
}
:deep(.el-select-dropdown__item.hover), 
:deep(.el-select-dropdown__item:hover) {
  background-color: rgba(255, 255, 255, 0.1);
  color: white;
}
:deep(.el-select-dropdown__item.selected) {
  color: #3b82f6;
}

/* Dialog Styles */
:deep(.custom-dark-dialog) {
  background-color: #1a1a1a !important;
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
:deep(.el-upload-dragger) {
  background-color: #27272a;
  border-color: rgba(255, 255, 255, 0.1);
}
:deep(.el-upload-dragger:hover) {
  border-color: #3b82f6;
}
:deep(.el-upload__text) {
  color: #a1a1aa;
}
</style>