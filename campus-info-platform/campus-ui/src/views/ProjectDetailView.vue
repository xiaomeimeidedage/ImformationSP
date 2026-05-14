<template>
  <div class="project-detail-container">
    <el-page-header @back="goBack" :content="detail.name" class="page-header" />
    
    <div class="main-content">
      <!-- Left: Kanban Board -->
      <div class="kanban-board">
        <div class="kanban-column" v-for="status in statuses" :key="status.key">
          <div class="column-header" :class="status.key">
            {{ status.label }} ({{ getTasksByStatus(status.key).length }})
          </div>
          <draggable
            v-model="taskLists[status.key]"
            group="tasks"
            item-key="id"
            class="column-content"
            ghost-class="ghost"
            chosen-class="chosen"
            drag-class="drag"
            @end="onDragEnd($event, status.key)"
          >
            <template #item="{ element: task }">
              <el-card class="task-card" shadow="hover">
                <div class="task-title">{{ task.title }}</div>
                <div class="task-meta">
                  <span v-if="task.assigneeId" class="assignee">{{ getMemberName(task.assigneeId) }}</span>
                  <span v-if="task.dueDate" class="due-date">{{ task.dueDate }}</span>
                </div>
                <div class="task-actions">
                  <el-button v-if="status.key !== 'DONE'" type="primary" link size="small" @click="moveTask(task, getNextStatus(status.key))">Next</el-button>
                  <el-button type="danger" link size="small" @click="handleDeleteTask(task.id)">Del</el-button>
                </div>
              </el-card>
            </template>
          </draggable>
          <el-button v-if="status.key === 'TODO'" class="add-task-btn" plain @click="showCreateTask">
            <el-icon><Plus /></el-icon> 添加任务
          </el-button>
        </div>
      </div>

      <!-- Right: Project Info & Members -->
      <div class="sidebar">
        <el-card class="info-card">
          <template #header>
            <div class="card-header">
              <span>项目信息</span>
            </div>
          </template>
          <p><strong>邀请码：</strong><el-tag>{{ detail.inviteCode }}</el-tag></p>
          <p><strong>课程：</strong>{{ detail.courseName }}</p>
          <p><strong>截止：</strong>{{ detail.endDate }}</p>
          <p><strong>简介：</strong>{{ detail.description }}</p>
        </el-card>

        <el-card class="member-card">
          <template #header>
            <div class="card-header">
              <span>成员列表 ({{ detail.members ? detail.members.length : 0 }})</span>
            </div>
          </template>
          <div class="member-list">
            <div v-for="member in detail.members" :key="member.userId" class="member-item">
              <el-avatar :size="30" :src="member.avatar || 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'" />
              <span class="member-name">{{ member.realName || member.username }}</span>
              <el-tag size="small" v-if="member.role === 'LEADER'">组长</el-tag>
              <el-button v-if="canManage && member.role !== 'LEADER'" type="danger" link size="small" @click="handleRemoveMember(member.userId)">移除</el-button>
            </div>
          </div>
        </el-card>
      </div>
    </div>

    <!-- Create Task Dialog -->
    <el-dialog v-model="taskDialogVisible" title="创建任务" width="500px" class="custom-dark-dialog">
      <el-form :model="taskForm" label-width="80px" class="custom-dark-form">
        <el-form-item label="标题" required>
          <el-input v-model="taskForm.title" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="taskForm.description" type="textarea" />
        </el-form-item>
        <el-form-item label="负责人">
          <el-select v-model="taskForm.assigneeId" placeholder="选择负责人">
            <el-option v-for="m in detail.members" :key="m.userId" :label="m.realName || m.username" :value="m.userId" />
          </el-select>
        </el-form-item>
        <el-form-item label="截止日期">
          <el-date-picker v-model="taskForm.dueDate" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="taskDialogVisible = false" class="text-neutral-400 hover:text-white">取消</el-button>
          <el-button type="primary" @click="handleCreateTask" :loading="taskLoading">创建</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getProjectDetail, createTask, updateTaskStatus, deleteTask, removeMember } from '@/api/project'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import draggable from 'vuedraggable'

const route = useRoute()
const router = useRouter()
const projectId = route.params.id
const detail = ref({})
const taskDialogVisible = ref(false)
const taskLoading = ref(false)

const taskLists = reactive({
  TODO: [],
  DOING: [],
  TESTING: [],
  DONE: []
})

const taskForm = reactive({
  title: '',
  description: '',
  assigneeId: '',
  dueDate: ''
})

const statuses = [
  { key: 'TODO', label: '待办' },
  { key: 'DOING', label: '进行中' },
  { key: 'TESTING', label: '测试中' },
  { key: 'DONE', label: '已完成' }
]

const canManage = computed(() => detail.value.myRole === 'LEADER')

const initTaskLists = () => {
  if (!detail.value.tasks) return
  taskLists.TODO = detail.value.tasks.filter(t => t.status === 'TODO')
  taskLists.DOING = detail.value.tasks.filter(t => t.status === 'DOING')
  taskLists.TESTING = detail.value.tasks.filter(t => t.status === 'TESTING')
  taskLists.DONE = detail.value.tasks.filter(t => t.status === 'DONE')
}

onMounted(() => {
  fetchData()
})

const fetchData = async () => {
  try {
    const res = await getProjectDetail(projectId)
    if (res && res.code === 200) {
      detail.value = res.data
      initTaskLists()
    } else {
      detail.value = res || {}
    }
  } catch (error) {
    console.error(error)
    ElMessage.error('获取项目详情失败')
  }
}

const goBack = () => {
  router.push('/projects')
}

const getTasksByStatus = (status) => {
  return taskLists[status] || []
}

const getMemberName = (userId) => {
  if (!detail.value.members) return 'Unknown'
  const member = detail.value.members.find(m => m.userId === userId)
  return member ? (member.realName || member.username) : 'Unknown'
}

const getNextStatus = (currentStatus) => {
  const idx = statuses.findIndex(s => s.key === currentStatus)
  if (idx < statuses.length - 1) return statuses[idx + 1].key
  return currentStatus
}

const moveTask = async (task, nextStatus) => {
  try {
    await updateTaskStatus(task.id, nextStatus)
    task.status = nextStatus
    initTaskLists()
  } catch (error) {
    console.error(error)
  }
}

const onDragEnd = async (evt, newStatus) => {
  const { moved } = evt
  if (!moved) return

  const taskId = moved.element.id
  const oldStatus = moved.from.getAttribute('data-status') || moved.oldIndex
  
  try {
    await updateTaskStatus(taskId, newStatus)
    ElMessage.success('任务状态已更新')
  } catch (error) {
    console.error(error)
    ElMessage.error('更新失败')
    await fetchData()
  }
}

const handleDeleteTask = (id) => {
  ElMessageBox.confirm('确认删除该任务吗?', '提示', { type: 'warning', customClass: 'custom-dark-dialog' })
    .then(async () => {
      await deleteTask(id)
      fetchData()
    })
}

const showCreateTask = () => {
  taskDialogVisible.value = true
}

const handleCreateTask = async () => {
  if (!taskForm.title) {
    ElMessage.warning('请输入标题')
    return
  }
  taskLoading.value = true
  try {
    await createTask({ ...taskForm, projectId })
    ElMessage.success('创建成功')
    taskDialogVisible.value = false
    taskForm.title = ''
    taskForm.description = ''
    taskForm.assigneeId = ''
    taskForm.dueDate = ''
    fetchData()
  } catch (error) {
    console.error(error)
  } finally {
    taskLoading.value = false
  }
}

const handleRemoveMember = (userId) => {
  ElMessageBox.confirm('确认移除该成员吗?', '提示', { type: 'warning', customClass: 'custom-dark-dialog' })
    .then(async () => {
      await removeMember(projectId, userId)
      ElMessage.success('移除成功')
      fetchData()
    })
}
</script>

<style scoped>
.project-detail-container {
  padding: 0;
}
.page-header {
  margin-bottom: 20px;
  color: white;
}
.page-header :deep(.el-page-header__title),
.page-header :deep(.el-page-header__content) {
  color: white;
}
.main-content {
  display: flex;
  gap: 20px;
}
.kanban-board {
  flex: 1;
  display: flex;
  gap: 15px;
  overflow-x: auto;
  padding-bottom: 10px;
}
.kanban-column {
  flex: 1;
  min-width: 200px;
  background-color: #27272a;
  border-radius: 8px;
  padding: 12px;
  display: flex;
  flex-direction: column;
  border: 1px solid rgba(255, 255, 255, 0.1);
}
.column-header {
  font-weight: bold;
  margin-bottom: 12px;
  padding: 8px;
  border-radius: 6px;
  text-align: center;
  color: white;
}
.column-header.TODO { background-color: #71717a; }
.column-header.DOING { background-color: #6366f1; }
.column-header.TESTING { background-color: #f59e0b; }
.column-header.DONE { background-color: #22c55e; }

.column-content {
  flex: 1;
  overflow-y: auto;
  min-height: 100px;
}
.task-card {
  margin-bottom: 10px;
  cursor: grab;
  background-color: #1a1a1a !important;
  border: 1px solid rgba(255, 255, 255, 0.1) !important;
}
.task-card :deep(.el-card__body) {
  padding: 12px;
}
.task-title {
  font-weight: bold;
  margin-bottom: 5px;
  color: white;
}
.task-meta {
  font-size: 12px;
  color: #a1a1aa;
  margin-bottom: 8px;
  display: flex;
  justify-content: space-between;
}
.task-actions {
  text-align: right;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
  padding-top: 8px;
}
.add-task-btn {
  width: 100%;
  border-style: dashed;
  border-color: rgba(255, 255, 255, 0.2);
  color: #a1a1aa;
  margin-top: 8px;
}
.add-task-btn:hover {
  border-color: #6366f1;
  color: #6366f1;
}

.sidebar {
  width: 300px;
}
.info-card, .member-card {
  margin-bottom: 20px;
  background-color: #1a1a1a !important;
  border: 1px solid rgba(255, 255, 255, 0.1) !important;
}
.info-card :deep(.el-card__header),
.member-card :deep(.el-card__header) {
  background-color: transparent;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}
.info-card :deep(.el-card__header .card-header span),
.member-card :deep(.el-card__header .card-header span) {
  color: white;
}
.info-card p,
.member-card p {
  color: #a1a1aa;
}
.member-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}
.member-item {
  display: flex;
  align-items: center;
  gap: 10px;
}
.member-name {
  flex: 1;
  color: #a1a1aa;
}

.ghost {
  opacity: 0.5;
  background: #6366f1 !important;
}
.chosen {
  box-shadow: 0 8px 24px rgba(99, 102, 241, 0.4) !important;
  transform: rotate(2deg);
}
.drag {
  opacity: 0.8;
}

:deep(.custom-dark-dialog) {
  background-color: #1a1a1a;
  border: 1px solid rgba(255, 255, 255, 0.1);
}
:deep(.custom-dark-dialog .el-dialog__title) {
  color: white;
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
