<template>
  <div class="calendar-view">
    <el-page-header @back="goBack" content="日历视图" />
    
    <el-card class="calendar-card">
      <template #header>
        <div class="card-header">
          <h2>信息日历</h2>
          <div class="actions">
            <el-button type="primary" icon="Refresh" @click="refreshCalendar">
              刷新
            </el-button>
            <el-button type="success" icon="Plus" @click="addEvent">
              添加事件
            </el-button>
          </div>
        </div>
      </template>

      <div class="calendar-container">
        <el-calendar v-model="currentDate">
          <template #date-cell="{ data }">
            <div class="calendar-date">
              <div class="date-number">{{ data.day.split('-').slice(2).join('-') }}</div>
              <div class="date-events">
                <div
                  v-for="event in getEventsForDate(data.day)"
                  :key="event.id"
                  class="event-item"
                  :class="`event-${event.type}`"
                  @click="showEventDetail(event)"
                >
                  <span class="event-title">{{ event.title }}</span>
                  <span class="event-time">{{ event.time }}</span>
                </div>
              </div>
            </div>
          </template>
        </el-calendar>
      </div>

      <div class="event-list">
        <h3>近期事件</h3>
        <el-timeline>
          <el-timeline-item
            v-for="event in upcomingEvents"
            :key="event.id"
            :timestamp="formatEventTime(event)"
            placement="top"
          >
            <el-card>
              <h4>{{ event.title }}</h4>
              <p>{{ event.description }}</p>
              <div class="event-tags">
                <el-tag
                  v-for="tag in event.tags"
                  :key="tag"
                  size="small"
                  :type="getTagType(tag)"
                >
                  {{ tag }}
                </el-tag>
              </div>
              <div class="event-actions">
                <el-button size="small" @click="showEventDetail(event)">
                  查看详情
                </el-button>
                <el-button
                  v-if="event.hasReminder"
                  size="small"
                  type="warning"
                  icon="Edit"
                  @click="editReminder(event)"
                >
                  修改提醒
                </el-button>
                <el-button
                  v-if="event.hasReminder"
                  size="small"
                  type="danger"
                  icon="Delete"
                  @click="deleteReminder(event)"
                >
                  删除提醒
                </el-button>
              </div>
            </el-card>
          </el-timeline-item>
        </el-timeline>
      </div>
    </el-card>

    <!-- 事件详情对话框 -->
    <el-dialog
      v-model="eventDialogVisible"
      :title="selectedEvent?.title"
      width="600px"
    >
      <div v-if="selectedEvent" class="event-detail">
        <div class="event-info">
          <div class="info-item">
            <span class="label">时间：</span>
            <span class="value">{{ formatEventTime(selectedEvent) }}</span>
          </div>
          <div class="info-item">
            <span class="label">类型：</span>
            <el-tag :type="getEventTypeTag(selectedEvent.type)">
              {{ getEventTypeText(selectedEvent.type) }}
            </el-tag>
          </div>
          <div class="info-item">
            <span class="label">描述：</span>
            <span class="value">{{ selectedEvent.description }}</span>
          </div>
          <div class="info-item">
            <span class="label">来源：</span>
            <span class="value">{{ selectedEvent.source }}</span>
          </div>
          <div class="info-item">
            <span class="label">标签：</span>
            <div class="tags">
              <el-tag
                v-for="tag in selectedEvent.tags"
                :key="tag"
                size="small"
                class="tag-item"
              >
                {{ tag }}
              </el-tag>
            </div>
          </div>
        </div>
        
        <div v-if="selectedEvent.content" class="event-content">
          <h4>内容详情</h4>
          <div class="content" v-html="selectedEvent.content"></div>
        </div>
      </div>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="eventDialogVisible = false">关闭</el-button>
          <el-button type="primary" @click="goToInfoDetail">
            查看完整信息
          </el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 添加事件对话框 -->
    <el-dialog
      v-model="addDialogVisible"
      title="添加事件"
      width="500px"
    >
      <el-form :model="newEvent" label-width="80px">
        <el-form-item label="标题" required>
          <el-input v-model="newEvent.title" placeholder="请输入事件标题" />
        </el-form-item>
        <el-form-item label="时间" required>
          <el-date-picker
            v-model="newEvent.date"
            type="datetime"
            placeholder="选择事件时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="newEvent.type" placeholder="选择事件类型">
            <el-option label="信息发布" value="info" />
            <el-option label="提醒事项" value="reminder" />
            <el-option label="会议" value="meeting" />
            <el-option label="任务" value="task" />
          </el-select>
        </el-form-item>
        <el-form-item label="描述">
          <el-input
            v-model="newEvent.description"
            type="textarea"
            :rows="3"
            placeholder="请输入事件描述"
          />
        </el-form-item>
        <el-form-item label="标签">
          <el-select
            v-model="newEvent.tags"
            multiple
            filterable
            allow-create
            default-first-option
            placeholder="选择或输入标签"
            style="width: 100%"
          >
            <el-option
              v-for="tag in availableTags"
              :key="tag"
              :label="tag"
              :value="tag"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="设置提醒">
          <el-switch v-model="newEvent.hasReminder" />
          <div v-if="newEvent.hasReminder" class="reminder-settings">
            <el-date-picker
              v-model="newEvent.reminderTime"
              type="datetime"
              placeholder="选择提醒时间"
              style="width: 100%; margin-top: 10px"
            />
          </div>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="addDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveEvent">保存</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 修改提醒对话框 -->
    <el-dialog
      v-model="editReminderDialogVisible"
      title="修改提醒"
      width="500px"
    >
      <el-form :model="editReminderForm" label-width="100px">
        <el-form-item label="提醒标题">
          <el-input v-model="editReminderForm.title" disabled />
        </el-form-item>
        <el-form-item label="提醒时间" required>
          <el-date-picker
            v-model="editReminderForm.remindTime"
            type="datetime"
            placeholder="选择提醒时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="提前天数">
          <el-input-number
            v-model="editReminderForm.advanceDays"
            :min="0"
            :max="30"
            controls-position="right"
          />
          <span style="margin-left: 10px; color: #909399">天</span>
        </el-form-item>
        <el-form-item label="提醒方式">
          <el-select v-model="editReminderForm.remindType" placeholder="选择提醒方式">
            <el-option label="站内提醒" value="site" />
            <el-option label="邮件提醒" value="email" />
            <el-option label="短信提醒" value="sms" />
          </el-select>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="editReminderDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveReminderEdit">
            保存修改
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { getReminderList, cancelReminder, setReminder } from '@/api/info'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const authStore = useAuthStore()

const currentDate = ref(new Date())
const eventDialogVisible = ref(false)
const addDialogVisible = ref(false)
const selectedEvent = ref<any>(null)
const loading = ref(false)

const userEvents = ref<any[]>([])

// 默认事件（当API不可用时使用）
const defaultEvents = [
  {
    id: 1,
    title: '学术会议通知',
    date: '2026-03-16 14:00:00',
    type: 'meeting',
    description: '计算机科学系学术研讨会',
    source: '学校通知',
    tags: ['学术', '会议', '计算机'],
    content: '本次研讨会将讨论人工智能最新进展...',
    hasReminder: true,
    reminderTime: '2026-03-16 13:30:00'
  },
  {
    id: 2,
    title: '作业提交提醒',
    date: '2026-03-18 23:59:00',
    type: 'reminder',
    description: '数据结构作业截止',
    source: '课程系统',
    tags: ['作业', '截止', '数据结构'],
    content: '请按时提交第三章作业...',
    hasReminder: true,
    reminderTime: '2026-03-18 18:00:00'
  },
  {
    id: 3,
    title: '校园招聘信息',
    date: '2026-03-20 09:00:00',
    type: 'info',
    description: '腾讯校园招聘宣讲会',
    source: '就业指导中心',
    tags: ['招聘', '腾讯', '就业'],
    content: '腾讯公司将在学校举办招聘宣讲会...',
    hasReminder: false
  },
  {
    id: 4,
    title: '图书馆维护通知',
    date: '2026-03-22 08:00:00',
    type: 'info',
    description: '图书馆系统升级维护',
    source: '图书馆',
    tags: ['通知', '维护', '图书馆'],
    content: '图书馆系统将于3月22日进行升级维护...',
    hasReminder: false
  },
  {
    id: 5,
    title: '项目组会议',
    date: '2026-03-24 15:00:00',
    type: 'meeting',
    description: '毕业设计项目进度汇报',
    source: '项目组',
    tags: ['项目', '会议', '毕业设计'],
    content: '各小组汇报项目进展情况...',
    hasReminder: true,
    reminderTime: '2026-03-24 14:30:00'
  }
]

const newEvent = ref({
  title: '',
  date: '',
  type: 'info',
  description: '',
  tags: [] as string[],
  hasReminder: false,
  reminderTime: ''
})

// 修改提醒相关变量
const editReminderDialogVisible = ref(false)
const editReminderForm = ref({
  id: 0,
  title: '',
  remindTime: '',
  advanceDays: 1,
  remindType: 'site',
  infoId: 0
})

const availableTags = ref([
  '学术', '会议', '作业', '截止', '招聘',
  '就业', '通知', '维护', '项目', '毕业设计',
  '重要', '紧急', '普通'
])

const goBack = () => {
  router.back()
}

const getEventsForDate = (date: string) => {
  const events = userEvents.value.length > 0 ? userEvents.value : defaultEvents
  return events.filter(event => {
    const eventDate = new Date(event.date).toISOString().split('T')[0]
    return eventDate === date
  }).map(event => ({
    ...event,
    time: new Date(event.date).toLocaleTimeString('zh-CN', {
      hour: '2-digit',
      minute: '2-digit'
    })
  }))
}

const upcomingEvents = computed(() => {
  const now = new Date()
  const events = userEvents.value.length > 0 ? userEvents.value : defaultEvents
  return events
    .filter(event => new Date(event.date) >= now)
    .sort((a, b) => new Date(a.date).getTime() - new Date(b.date).getTime())
    .slice(0, 5)
})

const formatEventTime = (event: any) => {
  const date = new Date(event.date)
  return date.toLocaleString('zh-CN', {
    month: 'long',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
    weekday: 'long'
  })
}

const getTagType = (tag: string) => {
  const typeMap: Record<string, string> = {
    '重要': 'danger',
    '紧急': 'warning',
    '学术': 'success',
    '会议': 'info',
    '作业': 'primary'
  }
  return typeMap[tag] || 'info'
}

const getEventTypeTag = (type: string) => {
  const typeMap: Record<string, string> = {
    'info': 'success',
    'reminder': 'warning',
    'meeting': 'primary',
    'task': 'danger'
  }
  return typeMap[type] || 'info'
}

const getEventTypeText = (type: string) => {
  const textMap: Record<string, string> = {
    'info': '信息发布',
    'reminder': '提醒事项',
    'meeting': '会议',
    'task': '任务'
  }
  return textMap[type] || '其他'
}

const showEventDetail = (event: any) => {
  selectedEvent.value = event
  eventDialogVisible.value = true
}

const addEvent = () => {
  newEvent.value = {
    title: '',
    date: '',
    type: 'info',
    description: '',
    tags: [],
    hasReminder: false,
    reminderTime: ''
  }
  addDialogVisible.value = true
}

const saveEvent = () => {
  if (!newEvent.value.title || !newEvent.value.date) {
    ElMessage.warning('请填写标题和时间')
    return
  }

  const event = {
    id: userEvents.value.length + 1,
    ...newEvent.value,
    source: '用户添加',
    content: newEvent.value.description
  }

  userEvents.value.push(event)
  addDialogVisible.value = false
  ElMessage.success('事件添加成功')
}

const editReminder = (event: any) => {
  selectedEvent.value = event
  // 填充修改提醒表单
  editReminderForm.value = {
    id: event.id,
    title: event.title,
    remindTime: event.reminderTime || event.date,
    advanceDays: 1,
    remindType: 'site',
    infoId: event.infoId || 0
  }
  editReminderDialogVisible.value = true
}

// 保存提醒修改
const saveReminderEdit = async () => {
  if (!editReminderForm.value.remindTime) {
    ElMessage.warning('请选择提醒时间')
    return
  }

  try {
    // 调用设置提醒API（后端会自动更新已存在的提醒）
    await setReminder(
      editReminderForm.value.infoId,
      editReminderForm.value.advanceDays,
      editReminderForm.value.remindType
    )
    
    ElMessage.success('提醒修改成功')
    editReminderDialogVisible.value = false
    
    // 刷新日历数据
    await loadUserReminders()
  } catch (error) {
    console.error('修改提醒失败:', error)
    ElMessage.error('修改提醒失败')
  }
}

// 删除提醒
const deleteReminder = async (event: any) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除"${event.title}"的提醒吗？`,
      '删除提醒',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    await cancelReminder(event.id)
    ElMessage.success('提醒已删除')
    
    // 从事件列表中移除该提醒
    const index = userEvents.value.findIndex(e => e.id === event.id)
    if (index !== -1) {
      userEvents.value.splice(index, 1)
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除提醒失败:', error)
      ElMessage.error('删除提醒失败')
    }
  }
}

const goToInfoDetail = () => {
  if (selectedEvent.value) {
    eventDialogVisible.value = false
    router.push(`/info/${selectedEvent.value.id}`)
  }
}

// 加载用户提醒数据
const loadUserReminders = async () => {
  if (!authStore.isAuthenticated) {
    ElMessage.warning('请先登录以查看个人提醒')
    return
  }

  loading.value = true
  try {
    const reminders = await getReminderList()
    
    // 过滤掉已取消的提醒（状态为2）
    const activeReminders = reminders.filter(reminder => reminder.status !== 2)
    
    // 将提醒数据转换为事件格式
    userEvents.value = activeReminders.map(reminder => ({
      id: reminder.id,
      title: reminder.infoTitle || '提醒事项',
      date: reminder.remindTime,
      type: 'reminder',
      description: `来自${reminder.infoSource}的提醒`,
      source: reminder.infoSource,
      tags: ['提醒', '重要'],
      content: `提醒时间：${new Date(reminder.remindTime).toLocaleString('zh-CN')}`,
      hasReminder: true,
      reminderTime: reminder.remindTime,
      infoId: reminder.infoId
    }))
    
    if (userEvents.value.length > 0) {
      ElMessage.success(`已加载${userEvents.value.length}个提醒`)
    }
  } catch (error) {
    console.error('加载提醒数据失败:', error)
    ElMessage.warning('使用默认事件数据')
  } finally {
    loading.value = false
  }
}

// 修改刷新函数
const refreshCalendar = async () => {
  await loadUserReminders()
  ElMessage.success('日历已刷新')
}

onMounted(() => {
  loadUserReminders()
})
</script>

<style scoped>
.calendar-view {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.calendar-card {
  margin-top: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header h2 {
  margin: 0;
  font-size: 24px;
  color: #303133;
}

.calendar-container {
  margin-bottom: 30px;
}

.calendar-date {
  height: 100%;
  padding: 5px;
}

.date-number {
  font-weight: bold;
  margin-bottom: 5px;
  text-align: right;
}

.date-events {
  max-height: 80px;
  overflow-y: auto;
}

.event-item {
  padding: 2px 5px;
  margin: 2px 0;
  border-radius: 3px;
  font-size: 12px;
  cursor: pointer;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.event-item:hover {
  opacity: 0.8;
}

.event-info {
  background-color: #e8f4ff;
  color: #409eff;
}

.event-reminder {
  background-color: #fdf6ec;
  color: #e6a23c;
}

.event-meeting {
  background-color: #f0f9eb;
  color: #67c23a;
}

.event-task {
  background-color: #fef0f0;
  color: #f56c6c;
}

.event-title {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  flex: 1;
}

.event-time {
  font-size: 10px;
  opacity: 0.8;
}

.event-list {
  margin-top: 30px;
}

.event-list h3 {
  margin-bottom: 20px;
  color: #303133;
}

.event-tags {
  margin: 10px 0;
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
}

.event-actions {
  margin-top: 10px;
  display: flex;
  gap: 10px;
}

.event-detail {
  max-height: 60vh;
  overflow-y: auto;
}

.event-info {
  margin-bottom: 20px;
}

.info-item {
  margin-bottom: 15px;
  display: flex;
  align-items: flex-start;
}

.info-item .label {
  font-weight: bold;
  color: #606266;
  min-width: 60px;
}

.info-item .value {
  flex: 1;
  color: #303133;
}

.tags {
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
}

.tag-item {
  margin-right: 5px;
}

.event-content {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}

.event-content h4 {
  margin-bottom: 10px;
  color: #303133;
}

.event-content .content {
  line-height: 1.6;
  color: #606266;
}

.reminder-settings {
  margin-top: 10px;
}
</style>
