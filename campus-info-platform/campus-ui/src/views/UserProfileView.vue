<template>
  <div class="max-w-4xl mx-auto space-y-8">
    <div class="flex items-center justify-between">
      <h2 class="text-2xl font-bold text-white flex items-center gap-2">
        <el-icon class="text-purple-500"><User /></el-icon>
        个人中心
      </h2>
    </div>

    <!-- Profile Card -->
    <div class="bg-neutral-900 border border-white/[0.1] rounded-2xl p-8 relative overflow-hidden" v-if="userInfo.username || userInfo.id">
      <div class="absolute top-0 left-0 w-full h-32 bg-gradient-to-r from-purple-600 to-blue-600 opacity-20"></div>
      
      <div class="relative z-10 flex flex-col md:flex-row items-center md:items-end gap-6 pt-10">
        <div class="relative group">
          <el-upload
            class="avatar-uploader"
            :show-file-list="false"
            :http-request="handleAvatarUpload"
            accept="image/*"
          >
            <el-avatar :size="100" :src="userAvatar" class="border-4 border-neutral-900 bg-neutral-800 text-3xl cursor-pointer hover:opacity-80 transition-opacity">
              {{ userInfo.username?.charAt(0).toUpperCase() }}
            </el-avatar>
            <div class="absolute bottom-0 right-0 p-2 bg-blue-600 rounded-full cursor-pointer hover:bg-blue-500 transition-colors border-2 border-neutral-900 z-10">
              <el-icon class="text-white"><Camera /></el-icon>
            </div>
          </el-upload>
        </div>
        
        <div class="flex-1 text-center md:text-left mb-2">
          <div class="flex flex-col md:flex-row items-center gap-3 mb-1">
            <h3 class="text-2xl font-bold text-white">{{ userInfo.realName || userInfo.username }}</h3>
            <el-tag size="default" effect="dark" 
                    :type="userInfo.role === 'ADMIN' ? 'danger' : (userInfo.role === 'TEACHER' ? 'primary' : 'success')"
                    class="rounded-full px-3">
              {{ roleName }}
            </el-tag>
          </div>
          <p class="text-neutral-400 text-sm mb-4 flex items-center justify-center md:justify-start gap-2">
            <span>信管专业</span>
            <span class="w-1 h-1 rounded-full bg-neutral-600"></span>
            <span>ID: {{ userInfo.username }}</span>
          </p>
          <div class="flex flex-wrap justify-center md:justify-start gap-3">
            <span class="px-3 py-1 bg-white/[0.05] rounded-full text-xs text-neutral-300 border border-white/[0.1]">
              📧 {{ userInfo.email || '未绑定邮箱' }}
            </span>
            <span class="px-3 py-1 bg-white/[0.05] rounded-full text-xs text-neutral-300 border border-white/[0.1]">
              📅 注册于 {{ formatDate(userInfo.createTime) }}
            </span>
          </div>
        </div>

        <button 
          @click="isEditing = !isEditing"
          class="px-4 py-2 bg-white/[0.1] hover:bg-white/[0.2] text-white rounded-lg transition-colors text-sm font-medium border border-white/[0.1]"
        >
          {{ isEditing ? '取消编辑' : '编辑资料' }}
        </button>
      </div>
    </div>

    <!-- Edit Form -->
    <transition name="el-fade-in-linear">
      <div v-if="isEditing" class="bg-neutral-900 border border-white/[0.1] rounded-2xl p-8">
        <h4 class="text-lg font-bold text-white mb-6 border-b border-white/[0.1] pb-4">基本资料</h4>
        <el-form :model="form" label-position="top" class="custom-dark-form">
          <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
            <el-form-item label="用户名">
              <el-input v-model="form.username" disabled class="custom-dark-input" />
            </el-form-item>
            <el-form-item label="真实姓名">
              <el-input v-model="form.realName" class="custom-dark-input" />
            </el-form-item>
            <el-form-item label="邮箱地址">
              <el-input v-model="form.email" class="custom-dark-input" />
            </el-form-item>
            <el-form-item label="密码">
              <el-input v-model="form.password" type="password" placeholder="不修改请留空" show-password class="custom-dark-input" />
            </el-form-item>
          </div>
          <div class="mt-6 flex justify-end">
            <button 
              @click="saveProfile"
              class="px-6 py-2 bg-purple-600 hover:bg-purple-500 text-white rounded-lg transition-colors font-medium shadow-[0_0_15px_rgba(147,51,234,0.3)]"
            >
              保存修改
            </button>
          </div>
        </el-form>
      </div>
    </transition>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { User, Camera } from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import { ElMessage } from 'element-plus'
import { updateProfile, uploadAvatar } from '@/api/user'

const userInfo = reactive({})

try {
  const storedInfo = localStorage.getItem('userInfo')
  if (storedInfo) {
    const parsed = JSON.parse(storedInfo)
    Object.assign(userInfo, parsed.userInfo || parsed)
  }
} catch (e) {
  console.error('Error parsing userInfo:', e)
}
const isEditing = ref(false)

const form = reactive({
  username: '',
  realName: '',
  email: '',
  password: ''
})

// Initialize form when userInfo is available
if (userInfo.username) {
  form.username = userInfo.username || ''
  form.realName = userInfo.realName || ''
  form.email = userInfo.email || ''
}

const roleName = computed(() => {
  const map = { 'STUDENT': '学生', 'TEACHER': '教师', 'ADMIN': '管理员' }
  return map[userInfo.role] || '用户'
})

const userAvatar = computed(() => {
  // Check if avatar exists and is a string
  if (userInfo.avatar && typeof userInfo.avatar === 'string') {
      if (userInfo.avatar.startsWith('http')) return userInfo.avatar
      return `http://localhost:8081/uploads/${userInfo.avatar}`
  }
  // If avatar is object (which shouldn't happen but might from response data) or null
  // Just return empty string or default
  return ''
})

const formatDate = (date) => {
  return date ? dayjs(date).format('YYYY-MM-DD') : '未知时间'
}

const saveProfile = async () => {
  try {
    const updatedUser = {
      ...userInfo,
      realName: form.realName,
      email: form.email
    }
    
    await updateProfile(updatedUser)
    
    // Update reactive userInfo
    Object.assign(userInfo, updatedUser)
    
    // Update LocalStorage
    const storedInfo = localStorage.getItem('userInfo')
    if (storedInfo) {
      const parsed = JSON.parse(storedInfo)
      parsed.userInfo = userInfo
      localStorage.setItem('userInfo', JSON.stringify(parsed))
    }
    
    ElMessage.success('保存成功')
    isEditing.value = false
  } catch (error) {
    console.error(error)
    ElMessage.error('保存失败')
  }
}

const handleAvatarUpload = async (options) => {
  const formData = new FormData()
  formData.append('file', options.file)
  try {
    const res = await uploadAvatar(formData)
    // res structure handling:
    let fileName = ''
    if (res && res.code === 200) {
        fileName = res.data
    } else if (typeof res === 'string') {
        fileName = res
    }
    
    if (fileName) {
      // res is filename string from backend
      userInfo.avatar = fileName
      
      // Update profile immediately for avatar
      const updateRes = await updateProfile(userInfo)
      if (updateRes && updateRes.code !== 200) {
          ElMessage.warning('头像上传成功但保存失败')
      } else {
          // Update LocalStorage
          const storedInfo = localStorage.getItem('userInfo')
          if (storedInfo) {
            const parsed = JSON.parse(storedInfo)
            // Ensure parsed.userInfo exists or create it
            if (!parsed.userInfo) parsed.userInfo = {}
            Object.assign(parsed.userInfo, userInfo)
            localStorage.setItem('userInfo', JSON.stringify(parsed))
          }
          ElMessage.success('头像更新成功')
      }
    } else {
        ElMessage.error(res ? res.msg : '上传失败')
    }
  } catch (error) {
    console.error(error)
    ElMessage.error('头像上传失败')
  }
}
</script>

<style scoped>
:deep(.custom-dark-form .el-form-item__label) {
  color: #a1a1aa;
}
:deep(.custom-dark-input .el-input__wrapper) {
  background-color: #27272a !important;
  box-shadow: none !important;
  border: 1px solid rgba(255, 255, 255, 0.1);
  color: white;
  border-radius: 0.5rem;
}
:deep(.custom-dark-input .el-input__inner) {
  color: white !important;
}
</style>