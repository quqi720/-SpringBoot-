<template>
  <div class="info-detail">
    <el-page-header @back="goBack" content="信息详情" />
    
    <el-card v-if="loading" class="loading-card">
      <el-skeleton :rows="5" animated />
    </el-card>

    <el-card v-else-if="info" class="info-card">
      <template #header>
        <div class="card-header">
          <h2>{{ info.title }}</h2>
          <div class="actions">
            <el-button
              type="primary"
              :icon="isFavorite ? 'StarFilled' : 'Star'"
              @click="toggleFavorite"
            >
              {{ isFavorite ? '已收藏' : '收藏' }}
            </el-button>
            <el-button type="warning" icon="Bell" @click="setReminder">
              设置提醒
            </el-button>
          </div>
        </div>
      </template>

      <div class="info-meta">
        <el-tag type="info">{{ info.sourceName }}</el-tag>
        <span class="publish-time">{{ formatTime(info.publishTime) }}</span>
        <el-tag v-if="info.importance === 1" type="danger">重要</el-tag>
        <el-tag v-else-if="info.importance === 2" type="warning">一般</el-tag>
        <el-tag v-else type="success">普通</el-tag>
      </div>

      <div class="info-content" v-html="info.content"></div>

      <div class="info-tags">
        <el-tag
          v-for="tag in info.tags"
          :key="tag"
          type="info"
          size="small"
          class="tag-item"
        >
          {{ tag }}
        </el-tag>
      </div>

      <div class="info-footer">
        <div class="footer-left">
          <el-button type="link" icon="Share">分享</el-button>
          <el-button type="link" icon="Download">下载</el-button>
        </div>
        <div class="footer-right">
          <span class="view-count">浏览: {{ info.viewCount || 0 }}</span>
        </div>
      </div>
    </el-card>

    <el-card v-else class="empty-card">
      <el-empty description="信息不存在或已被删除" />
      <div class="empty-actions">
        <el-button type="primary" @click="goBack">返回列表</el-button>
      </div>
    </el-card>

    <!-- 提醒设置对话框 -->
    <el-dialog
      v-model="reminderDialogVisible"
      title="设置提醒"
      width="400px"
    >
      <el-form :model="reminderForm" label-width="80px">
        <el-form-item label="提醒时间">
          <el-date-picker
            v-model="reminderForm.remindTime"
            type="datetime"
            placeholder="选择提醒时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="提醒方式">
          <el-checkbox-group v-model="reminderForm.remindTypes">
            <el-checkbox value="notification">系统通知</el-checkbox>
            <el-checkbox value="email">邮件</el-checkbox>
            <el-checkbox value="sms">短信</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input
            v-model="reminderForm.remark"
            type="textarea"
            :rows="3"
            placeholder="请输入提醒备注"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="reminderDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveReminder">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getInfoDetail, toggleFavorite as apiToggleFavorite, setReminder as apiSetReminder } from '@/api/info'

const route = useRoute()
const router = useRouter()

const loading = ref(true)
const info = ref<any>(null)
const isFavorite = ref(false)
const reminderDialogVisible = ref(false)

const reminderForm = ref({
  remindTime: '',
  remindTypes: ['notification'],
  remark: ''
})

const infoId = computed(() => route.params.id)

const goBack = () => {
  router.back()
}

const formatTime = (time: string) => {
  return new Date(time).toLocaleString('zh-CN')
}

const loadInfoDetail = async () => {
  try {
    loading.value = true
    const data = await getInfoDetail(infoId.value as string)
    info.value = data
    isFavorite.value = data.isFavorite || false
  } catch (error) {
    ElMessage.error('获取信息详情失败')
    console.error(error)
  } finally {
    loading.value = false
  }
}

const toggleFavorite = async () => {
  try {
    await apiToggleFavorite(infoId.value as string)
    isFavorite.value = !isFavorite.value
    ElMessage.success(isFavorite.value ? '收藏成功' : '取消收藏成功')
  } catch (error) {
    ElMessage.error('操作失败')
    console.error(error)
  }
}

const setReminder = () => {
  reminderDialogVisible.value = true
}

const saveReminder = async () => {
  try {
    // 将提醒时间转换为提前天数
    const remindTime = new Date(reminderForm.value.remindTime)
    const now = new Date()
    const diffMs = remindTime.getTime() - now.getTime()
    const advanceDays = Math.ceil(diffMs / (1000 * 60 * 60 * 24))
    
    // 使用第一个提醒方式
    const remindType = reminderForm.value.remindTypes[0] || 'notification'
    
    await apiSetReminder(
      Number(infoId.value),
      advanceDays,
      remindType
    )
    ElMessage.success('提醒设置成功')
    reminderDialogVisible.value = false
  } catch (error) {
    ElMessage.error('设置提醒失败')
    console.error(error)
  }
}

onMounted(() => {
  loadInfoDetail()
})
</script>

<style scoped>
.info-detail {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.loading-card,
.info-card,
.empty-card {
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

.info-meta {
  margin-bottom: 20px;
  display: flex;
  align-items: center;
  gap: 10px;
}

.publish-time {
  color: #909399;
  font-size: 14px;
}

.info-content {
  line-height: 1.8;
  font-size: 16px;
  color: #606266;
  margin-bottom: 20px;
}

.info-content :deep(img) {
  max-width: 100%;
  height: auto;
  margin: 10px 0;
}

.info-content :deep(table) {
  width: 100%;
  border-collapse: collapse;
  margin: 10px 0;
}

.info-content :deep(th),
.info-content :deep(td) {
  border: 1px solid #dcdfe6;
  padding: 8px;
}

.info-tags {
  margin-bottom: 20px;
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.tag-item {
  margin-right: 5px;
}

.info-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}

.footer-left {
  display: flex;
  gap: 10px;
}

.view-count {
  color: #909399;
  font-size: 14px;
}

.empty-actions {
  margin-top: 20px;
  text-align: center;
}
</style>
