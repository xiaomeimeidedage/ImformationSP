<template>
  <div class="h-screen w-full rounded-md flex md:items-center md:justify-center bg-black/[0.96] antialiased bg-grid-white/[0.02] relative overflow-hidden">
    <!-- Particles Background -->
    <ParticlesBackground />
    
    <!-- Spotlight Effect -->
    <div class="absolute top-0 left-0 md:left-60 md:-top-20 animate-spotlight pointer-events-none opacity-0 z-10">
       <div class="h-[100vh] w-[100vw] md:h-[150vh] md:w-[50vw] bg-gradient-to-b from-neutral-500/10 to-transparent blur-3xl transform -translate-x-1/2 -translate-y-1/2"></div>
    </div>

    <div class="p-4 max-w-7xl mx-auto relative z-10 w-full pt-20 md:pt-0 flex flex-col md:flex-row items-center justify-between gap-10">
      
      <!-- Left Content -->
      <div class="flex-1 text-center md:text-left">
        <h1 class="text-4xl md:text-7xl font-bold bg-clip-text text-transparent bg-gradient-to-b from-neutral-50 to-neutral-400 bg-opacity-50 pb-4 leading-tight">
          信管专业<br />
          <TypewriterEffect text="一体化服务平台" :speed="150" />
        </h1>
        <p class="mt-4 font-normal text-base text-neutral-300 max-w-lg mx-auto md:mx-0">
          连接课程、学术与实践，打造全方位学习生态。在这里，你可以获取最新的课程资料，展示优秀作品，寻找项目伙伴。
        </p>
      </div>

      <!-- Right Form -->
      <div class="flex-1 w-full max-w-md bg-white/[0.03] backdrop-blur-xl border border-white/[0.1] rounded-2xl p-8 shadow-2xl relative group overflow-hidden">
        <div class="absolute inset-0 bg-gradient-to-br from-white/5 via-transparent to-transparent opacity-0 group-hover:opacity-100 transition-opacity duration-500"></div>
        
        <h2 class="font-bold text-xl text-white mb-2 relative z-10">
          {{ isLogin ? '欢迎回来' : '创建新账户' }}
        </h2>
        <p class="text-neutral-400 text-sm max-w-sm mt-2 mb-8 relative z-10">
          {{ isLogin ? '登录以访问您的个人中心' : '注册以开启您的学习之旅' }}
        </p>

        <el-form :model="form" :rules="rules" ref="formRef" class="space-y-4 relative z-10 custom-dark-form">
          <el-form-item prop="username">
            <div class="flex flex-col space-y-2 w-full">
              <label class="text-xs font-medium text-neutral-400 uppercase tracking-wider">账号</label>
              <el-input v-model="form.username" placeholder="请输入学号/工号" class="custom-input" />
            </div>
          </el-form-item>

          <el-form-item prop="password">
            <div class="flex flex-col space-y-2 w-full">
              <label class="text-xs font-medium text-neutral-400 uppercase tracking-wider">密码</label>
              <el-input v-model="form.password" type="password" placeholder="••••••••" show-password class="custom-input" />
            </div>
          </el-form-item>

          <transition name="el-fade-in-linear">
            <div v-if="!isLogin" class="space-y-4">
              <el-form-item prop="confirmPassword">
                <div class="flex flex-col space-y-2 w-full">
                  <label class="text-xs font-medium text-neutral-400 uppercase tracking-wider">确认密码</label>
                  <el-input v-model="form.confirmPassword" type="password" placeholder="••••••••" class="custom-input" />
                </div>
              </el-form-item>
              
              <div class="flex flex-row space-x-4">
                <el-form-item prop="realName" class="flex-1">
                   <div class="flex flex-col space-y-2 w-full">
                    <label class="text-xs font-medium text-neutral-400 uppercase tracking-wider">姓名</label>
                    <el-input v-model="form.realName" placeholder="真实姓名" class="custom-input" />
                  </div>
                </el-form-item>
                <el-form-item prop="role" class="flex-1">
                   <div class="flex flex-col space-y-2 w-full">
                    <label class="text-xs font-medium text-neutral-400 uppercase tracking-wider">角色</label>
                    <el-select v-model="form.role" placeholder="选择角色" class="w-full custom-dark-select">
                      <el-option label="学生" value="STUDENT" />
                      <el-option label="教师" value="TEACHER" />
                    </el-select>
                  </div>
                </el-form-item>
              </div>
              
              <el-form-item prop="email">
                 <div class="flex flex-col space-y-2 w-full">
                  <label class="text-xs font-medium text-neutral-400 uppercase tracking-wider">邮箱</label>
                  <el-input v-model="form.email" placeholder="example@campus.com" class="custom-input" />
                </div>
              </el-form-item>
            </div>
          </transition>

          <button 
            class="mt-4 bg-white hover:bg-neutral-200 block w-full text-black rounded-lg h-10 font-bold transition-all duration-300 shadow-[0_0_20px_rgba(255,255,255,0.2)] hover:shadow-[0_0_30px_rgba(255,255,255,0.4)]"
            type="button"
            @click="onSubmit"
          >
            {{ isLogin ? '登 录 &rarr;' : '注 册 &rarr;' }}
          </button>

          <div class="bg-gradient-to-r from-transparent via-neutral-700 to-transparent my-8 h-[1px] w-full" />

          <div class="text-center text-sm">
            <span class="text-neutral-500">
              {{ isLogin ? '还没有账号？' : '已有账号？' }}
            </span>
            <a @click="toggleMode" class="text-neutral-300 hover:text-white cursor-pointer ml-2 font-medium transition-colors">
              {{ isLogin ? '立即注册' : '立即登录' }}
            </a>
          </div>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { login, register } from '@/api/user'
import { ElMessage } from 'element-plus'
import ParticlesBackground from '@/components/ParticlesBackground.vue'
import TypewriterEffect from '@/components/TypewriterEffect.vue'

const router = useRouter()
const isLogin = ref(true)
const loading = ref(false)
const formRef = ref(null)

const form = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  realName: '',
  email: '',
  role: 'STUDENT'
})

const validateRealName = (rule, value, callback) => {
  if (!value) {
    callback(new Error('请输入姓名'))
  } else if (!/^[\u4e00-\u9fa5]+$/.test(value)) {
    callback(new Error('姓名只能为中文汉字'))
  } else {
    callback()
  }
}

const validateUsername = (rule, value, callback) => {
  if (!value) {
    callback(new Error('请输入学号/工号'))
  } else if (!/^\d{12}$/.test(value)) {
    callback(new Error('学号必须为12位数字'))
  } else {
    callback()
  }
}

const validateEmail = (rule, value, callback) => {
  if (!value) {
    callback(new Error('请输入邮箱'))
  } else {
    const emailReg = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/
    if (!emailReg.test(value)) {
      callback(new Error('请输入有效的邮箱格式'))
    } else {
      callback()
    }
  }
}

const validateConfirmPassword = (rule, value, callback) => {
  if (!value) {
    callback(new Error('请再次输入密码'))
  } else if (value !== form.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  username: [
    { required: true, validator: validateUsername, trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度至少6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, validator: validateConfirmPassword, trigger: 'blur' }
  ],
  realName: [
    { required: true, validator: validateRealName, trigger: 'blur' }
  ],
  email: [
    { required: true, validator: validateEmail, trigger: 'blur' }
  ],
  role: [
    { required: true, message: '请选择角色', trigger: 'change' }
  ]
}

const toggleMode = () => {
  isLogin.value = !isLogin.value
  formRef.value.resetFields()
}

const onSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        if (isLogin.value) {
          const res = await login({
            username: form.username,
            password: form.password
          })
          
          // Handle response structure { code, msg, data: { token, userInfo } }
          if (res.code === 200) {
              const data = res.data || {}
              if (data.token) {
                  localStorage.setItem('token', data.token)
                  // Store the data object which usually contains userInfo and token, or just userInfo
                  // Based on backend: data = { token, userInfo }
                  localStorage.setItem('userInfo', JSON.stringify(data))
                  ElMessage.success('登录成功')
                  router.push('/')
              } else {
                  ElMessage.error('登录失败：未获取到令牌')
              }
          } else {
              ElMessage.error(res.msg || '登录失败')
          }
        } else {
          await register(form)
          ElMessage.success('注册成功，请登录')
          toggleMode()
        }
      } catch (error) {
        console.error(error)
      } finally {
        loading.value = false
      }
    }
  })
}
</script>

<style scoped>
/* Override Element Plus styles to match dark theme */
:deep(.el-input__wrapper) {
  background-color: #f4f4f5 !important;
  box-shadow: none !important;
  border-radius: var(--border-radius-base);
}
:deep(.el-input__inner) {
  color: #18181b !important;
}
:deep(.el-form-item) {
  margin-bottom: 0;
}
</style>