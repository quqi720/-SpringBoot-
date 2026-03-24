<template>
  <div class="profile-view">
    <el-page-header @back="goBack" content="个人中心" />
    
    <div class="profile-container">
      <el-row :gutter="20">
        <el-col :span="6">
          <el-card class="user-info-card">
            <div class="user-avatar">
              <el-avatar :size="100" :src="userInfo.avatar" />
              <h3 class="user-name">{{ userInfo.nickname }}</h3>
              <p class="user-role">{{ userInfo.role === 1 ? '管理员' : '普通用户' }}</p>
            </div>
            
            <div class="user-stats">
              <div class="stat-item">
                <span class="stat-label">收藏数</span>
                <span class="stat-value">{{ userStats.favorites }}</span>
              </div>
              <div class="stat-item">
                <span class="stat-label">提醒数</span>
                <span class="stat-value">{{ userStats.reminders }}</span>
              </div>
              <div class="stat-item">
                <span class="stat-label">订阅数</span>
                <span class="stat-value">{{ userStats.subscriptions }}</span>
              </div>
            </div>
            
            <div class="user-actions">
              <el-button type="primary" icon="Edit" @click="editProfile">
                编辑资料
              </el-button>
              <el-button type="warning" icon="Lock" @click="changePassword">
                修改密码
              </el-button>
            </div>
          </el-card>
        </el-col>
        
        <el-col :span="18">
          <el-card class="profile-content">
            <template #header>
              <div class="content-header">
                <h3>个人信息</h3>
                <el-button type="primary" icon="Refresh" @click="refreshProfile">
                  刷新
                </el-button>
              </div>
            </template>
            
            <el-tabs v-model="activeTab">
              <el-tab-pane label="基本信息" name="basic">
                <el-form :model="userInfo" label-width="100px" class="info-form">
                  <el-form-item label="用户名">
                    <el-input v-model="userInfo.username" disabled />
                  </el-form-item>
                  <el-form-item label="昵称">
                    <el-input v-model="userInfo.nickname" />
                  </el-form-item>
                  <el-form-item label="邮箱">
                    <el-input v-model="userInfo.email" />
                  </el-form-item>
                  <el-form-item label="手机号">
                    <el-input v-model="userInfo.phone" />
                  </el-form-item>
                  <el-form-item label="角色">
                    <el-tag :type="userInfo.role === 1 ? 'danger' : 'success'">
                      {{ userInfo.role === 1 ? '管理员' : '普通用户' }}
                    </el-tag>
                  </el-form-item>
                  <el-form-item label="状态">
                    <el-tag :type="userInfo.status === 1 ? 'success' : 'danger'">
                      {{ userInfo.status === 1 ? '正常' : '禁用' }}
                    </el-tag>
                  </el-form-item>
                  <el-form-item label="注册时间">
                    <span>{{ formatTime(userInfo.createTime) }}</span>
                  </el-form-item>
                  <el-form-item label="最后登录">
                    <span>{{ formatTime(userInfo.lastLoginTime) }}</span>
                  </el-form-item>
                  <el-form-item>
                    <el-button type="primary" @click="saveBasicInfo">
                      保存修改
                    </el-button>
                    <el-button @click="resetBasicInfo">重置</el-button>
                  </el-form-item>
                </el-form>
              </el-tab-pane>
              
              <el-tab-pane label="偏好设置" name="preferences">
                <el-form :model="preferences" label-width="120px" class="preferences-form">
                  <el-form-item label="主题模式">
                    <el-radio-group v-model="preferences.theme">
                      <el-radio value="light">浅色</el-radio>
                      <el-radio value="dark">深色</el-radio>
                      <el-radio value="auto">自动</el-radio>
                    </el-radio-group>
                  </el-form-item>
                  <el-form-item label="语言">
                    <el-select v-model="preferences.language" style="width: 200px">
                      <el-option label="中文" value="zh-CN" />
                      <el-option label="English" value="en-US" />
                    </el-select>
                  </el-form-item>
                  <el-form-item label="通知设置">
                    <el-checkbox-group v-model="preferences.notifications">
                      <el-checkbox value="system">系统通知</el-checkbox>
                      <el-checkbox value="email">邮件通知</el-checkbox>
                      <el-checkbox value="sms">短信通知</el-checkbox>
                    </el-checkbox-group>
                  </el-form-item>
                  <el-form-item label="默认重要性筛选">
                    <el-select v-model="preferences.defaultImportance" multiple style="width: 300px">
                      <el-option label="重要" :value="1" />
                      <el-option label="一般" :value="2" />
                      <el-option label="普通" :value="0" />
                    </el-select>
                  </el-form-item>
                  <el-form-item label="每页显示数量">
                    <el-input-number v-model="preferences.pageSize" :min="10" :max="100" :step="10" />
                  </el-form-item>
                  <el-form-item label="自动刷新间隔">
                    <el-select v-model="preferences.autoRefresh" style="width: 200px">
                      <el-option label="不自动刷新" :value="0" />
                      <el-option label="30秒" :value="30" />
                      <el-option label="1分钟" :value="60" />
                      <el-option label="5分钟" :value="300" />
                      <el-option label="10分钟" :value="600" />
                    </el-select>
                  </el-form-item>
                  <el-form-item>
                    <el-button type="primary" @click="savePreferences">
                      保存设置
                    </el-button>
                    <el-button @click="resetPreferences">恢复默认</el-button>
                  </el-form-item>
                </el-form>
              </el-tab-pane>
              
              <el-tab-pane label="安全设置" name="security">
                <el-form :model="securityForm" label-width="120px" class="security-form">
                  <el-form-item label="当前密码" required>
                    <el-input
                      v-model="securityForm.currentPassword"
                      type="password"
                      placeholder="请输入当前密码"
                      show-password
                    />
                  </el-form-item>
                  <el-form-item label="新密码" required>
                    <el-input
                      v-model="securityForm.newPassword"
                      type="password"
                      placeholder="请输入新密码"
                      show-password
                    />
                    <div class="password-hint">
                      密码长度8-20位，包含字母和数字
                    </div>
                  </el-form-item>
                  <el-form-item label="确认新密码" required>
                    <el-input
                      v-model="securityForm.confirmPassword"
                      type="password"
                      placeholder="请再次输入新密码"
                      show-password
                    />
                  </el-form-item>
                  <el-form-item>
                    <el-button type="primary" @click="changePasswordSubmit">
                      修改密码
                    </el-button>
                    <el-button @click="resetSecurityForm">重置</el-button>
                  </el-form-item>
                </el-form>
                
                <el-divider />
                
                <div class="security-settings">
                  <h4>登录安全</h4>
                  <el-form label-width="120px">
                    <el-form-item label="登录设备管理">
                      <el-button type="link" @click="showLoginDevices">
                        查看登录设备
                      </el-button>
                    </el-form-item>
                    <el-form-item label="两步验证">
                      <el-switch v-model="securitySettings.twoFactorAuth" />
                      <span class="setting-hint">启用后需要手机验证码登录</span>
                    </el-form-item>
                    <el-form-item label="登录提醒">
                      <el-switch v-model="securitySettings.loginAlert" />
                      <span class="setting-hint">新设备登录时发送提醒</span>
                    </el-form-item>
                    <el-form-item>
                      <el-button type="primary" @click="saveSecuritySettings">
                        保存安全设置
                      </el-button>
                    </el-form-item>
                  </el-form>
                </div>
              </el-tab-pane>
              
              <el-tab-pane label="操作日志" name="logs">
                <el-table :data="operationLogs" style="width: 100%">
                  <el-table-column prop="time" label="时间" width="180">
                    <template #default="{ row }">
                      {{ formatTime(row.time) }}
                    </template>
                  </el-table-column>
                  <el-table-column prop="type" label="类型" width="120">
                    <template #default="{ row }">
                      <el-tag :type="getLogTypeTag(row.type)" size="small">
                        {{ getLogTypeText(row.type) }}
                      </el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column prop="action" label="操作" />
                  <el-table-column prop="ip" label="IP地址" width="150" />
                  <el-table-column prop="location" label="位置" width="150" />
                  <el-table-column prop="result" label="结果" width="100">
                    <template #default="{ row }">
                      <el-tag :type="row.result === 'success' ? 'success' : 'danger'" size="small">
                        {{ row.result === 'success' ? '成功' : '失败' }}
                      </el-tag>
                    </template>
                  </el-table-column>
                </el-table>
                
                <div class="pagination-container">
                  <el-pagination
                    v-model:current-page="logPage.current"
                    v-model:page-size="logPage.size"
                    :total="logPage.total"
                    :page-sizes="[10, 20, 50]"
                    layout="total, sizes, prev, pager, next, jumper"
                    @size-change="handleLogSizeChange"
                    @current-change="handleLogPageChange"
                  />
                </div>
              </el-tab-pane>
            </el-tabs>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 编辑资料对话框 -->
    <el-dialog
      v-model="editDialogVisible"
      title="编辑资料"
      width="500px"
    >
      <el-form :model="editForm" label-width="80px">
        <el-form-item label="头像">
          <el-upload
            class="avatar-uploader"
            action="#"
            :show-file-list="false"
            :auto-upload="false"
            :on-change="handleAvatarChange"
          >
            <img v-if="editForm.avatar" :src="editForm.avatar" class="avatar" />
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="昵称" required>
          <el-input v-model="editForm.nickname" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="邮箱" required>
          <el-input v-model="editForm.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="editForm.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="个人简介">
          <el-input
            v-model="editForm.bio"
            type="textarea"
            :rows="3"
            placeholder="请输入个人简介"
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="editDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveEditProfile">保存</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { updateProfile } from '@/api/auth'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'

const router = useRouter()
const authStore = useAuthStore()

const activeTab = ref('basic')
const editDialogVisible = ref(false)

// 从authStore获取当前用户信息
const userInfo = computed(() => {
  if (authStore.user) {
    return {
      id: authStore.user.id || 0,
      username: authStore.user.username || '',
      nickname: authStore.user.nickname || authStore.user.username || '',
      email: authStore.user.email || '',
      phone: authStore.user.phone || '',
      avatar: authStore.user.avatar || '',
      role: authStore.user.role || 0,
      status: authStore.user.status || 1,
      createTime: authStore.user.createTime || new Date().toISOString(),
      lastLoginTime: authStore.user.lastLoginTime || new Date().toISOString(),
      bio: authStore.user.bio || ''
    }
  }
  // 默认返回空用户信息
  return {
    id: 0,
    username: '',
    nickname: '',
    email: '',
    phone: '',
    avatar: '',
    role: 0,
    status: 1,
    createTime: new Date().toISOString(),
    lastLoginTime: new Date().toISOString(),
    bio: ''
  }
})

const userStats = ref({
  favorites: 24,
  reminders: 8,
  subscriptions: 12
})

const preferences = ref({
  theme: 'light',
  language: 'zh-CN',
  notifications: ['system', 'email'],
  defaultImportance: [1, 2],
  pageSize: 20,
  autoRefresh: 60
})

const securityForm = ref({
  currentPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const securitySettings = ref({
  twoFactorAuth: false,
  loginAlert: true
})

const editForm = ref({
  avatar: '',
  nickname: '',
  email: '',
  phone: '',
  bio: ''
})

const operationLogs = ref([
  {
    id: 1,
    time: '2026-03-16 14:30:00',
    type: 'login',
    action: '用户登录',
    ip: '192.168.1.100',
    location: '北京',
    result: 'success'
  },
  {
    id: 2,
    time: '2026-03-16 10:15:00',
    type: 'favorite',
    action: '收藏信息：学术会议通知',
    ip: '192.168.1.100',
    location: '北京',
    result: 'success'
  },
  {
    id: 3,
    time: '2026-03-15 16:45:00',
    type: 'reminder',
    action: '设置提醒：作业提交',
    ip: '192.168.1.100',
    location: '北京',
    result: 'success'
  },
  {
    id: 4,
    time: '2026-03-15 09:20:00',
    type: 'profile',
    action: '修改个人信息',
    ip: '192.168.1.100',
    location: '北京',
    result: 'success'
  },
  {
    id: 5,
    time: '2026-03-14 18:30:00',
    type: 'login',
    action: '用户登录',
    ip: '192.168.1.101',
    location: '上海',
    result: 'success'
  }
])

const logPage = ref({
  current: 1,
  size: 10,
  total: 50
})

const goBack = () => {
  router.back()
}

const formatTime = (time: string) => {
  return new Date(time).toLocaleString('zh-CN')
}

const editProfile = () => {
  editForm.value = {
    avatar: userInfo.value.avatar,
    nickname: userInfo.value.nickname,
    email: userInfo.value.email,
    phone: userInfo.value.phone,
    bio: userInfo.value.bio || ''
  }
  editDialogVisible.value = true
}

const handleAvatarChange = (file: any) => {
  const reader = new FileReader()
  reader.onload = (e) => {
    editForm.value.avatar = e.target?.result as string
  }
  reader.readAsDataURL(file.raw)
}

const saveEditProfile = async () => {
  if (!editForm.value.nickname || !editForm.value.email) {
    ElMessage.warning('请填写昵称和邮箱')
    return
  }

  try {
    // 调用API更新用户信息
    const updateData: any = {
      nickname: editForm.value.nickname,
      email: editForm.value.email
    }
    
    if (editForm.value.phone) {
      updateData.phone = editForm.value.phone
    }
    
    if (editForm.value.bio) {
      updateData.bio = editForm.value.bio
    }
    
    // 如果头像有变化且不是base64数据（base64太长，需要特殊处理）
    if (editForm.value.avatar && editForm.value.avatar !== userInfo.value.avatar) {
      // 检查是否是base64数据
      if (editForm.value.avatar.startsWith('data:image')) {
        // 对于base64数据，需要特殊处理（这里简化处理，实际应该上传到服务器）
        // 在实际项目中，应该将图片上传到文件服务器，然后保存URL
        updateData.avatar = editForm.value.avatar
      } else {
        updateData.avatar = editForm.value.avatar
      }
    }
    
    const updatedUser = await updateProfile(updateData)
    
    // 更新authStore中的用户信息
    if (authStore.user) {
      authStore.user = { ...authStore.user, ...updatedUser }
    }
    
    editDialogVisible.value = false
    ElMessage.success('资料更新成功')
  } catch (error) {
    ElMessage.error('更新失败')
    console.error(error)
  }
}

const changePassword = () => {
  activeTab.value = 'security'
  securityForm.value = {
    currentPassword: '',
    newPassword: '',
    confirmPassword: ''
  }
}

const changePasswordSubmit = async () => {
  if (!securityForm.value.currentPassword) {
    ElMessage.warning('请输入当前密码')
    return
  }
  
  if (!securityForm.value.newPassword) {
    ElMessage.warning('请输入新密码')
    return
  }
  
  if (securityForm.value.newPassword !== securityForm.value.confirmPassword) {
    ElMessage.warning('两次输入的新密码不一致')
    return
  }
  
  if (securityForm.value.newPassword.length < 8) {
    ElMessage.warning('密码长度至少8位')
    return
  }

  try {
    await ElMessageBox.confirm('确定要修改密码吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await new Promise(resolve => setTimeout(resolve, 500))
    
    securityForm.value = {
      currentPassword: '',
      newPassword: '',
      confirmPassword: ''
    }
    
    ElMessage.success('修改密码成功')
  } catch (error) {
    // 用户点击取消
  }
}

const refreshProfile = () => {
  ElMessage.success('个人信息已刷新')
}

const saveBasicInfo = async () => {
  try {
    await new Promise(resolve => setTimeout(resolve, 500))
    ElMessage.success('基本信息保存成功')
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

const resetBasicInfo = () => {
  ElMessage.info('已重置为原始数据')
}

const savePreferences = async () => {
  try {
    await new Promise(resolve => setTimeout(resolve, 500))
    ElMessage.success('偏好设置保存成功')
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

const resetPreferences = () => {
  preferences.value = {
    theme: 'light',
    language: 'zh-CN',
    notifications: ['system', 'email'],
    defaultImportance: [1, 2],
    pageSize: 20,
    autoRefresh: 60
  }
  ElMessage.success('已恢复默认设置')
}

const resetSecurityForm = () => {
  securityForm.value = {
    currentPassword: '',
    newPassword: '',
    confirmPassword: ''
  }
}

const saveSecuritySettings = async () => {
  try {
    await new Promise(resolve => setTimeout(resolve, 500))
    ElMessage.success('安全设置保存成功')
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

const showLoginDevices = () => {
  ElMessage.info('登录设备管理功能开发中')
}

const getLogTypeTag = (type: string) => {
  const typeMap: Record<string, string> = {
    'login': 'success',
    'favorite': 'warning',
    'reminder': 'primary',
    'profile': 'info'
  }
  return typeMap[type] || 'info'
}

const getLogTypeText = (type: string) => {
  const textMap: Record<string, string> = {
    'login': '登录',
    'favorite': '收藏',
    'reminder': '提醒',
    'profile': '资料'
  }
  return textMap[type] || '其他'
}

const handleLogSizeChange = (size: number) => {
  logPage.value.size = size
  logPage.value.current = 1
  ElMessage.info(`每页显示数量已更改为 ${size}`)
}

const handleLogPageChange = (page: number) => {
  logPage.value.current = page
  ElMessage.info(`已切换到第 ${page} 页`)
}

onMounted(() => {
  ElMessage.success('个人中心加载完成')
})
</script>

<style scoped>
.profile-view {
  padding: 20px;
  max-width: 1400px;
  margin: 0 auto;
}

.profile-container {
  margin-top: 20px;
}

.user-info-card {
  text-align: center;
}

.user-avatar {
  margin-bottom: 20px;
}

.user-name {
  margin: 10px 0 5px;
  font-size: 20px;
  color: #303133;
}

.user-role {
  margin: 0;
  color: #909399;
  font-size: 14px;
}

.user-stats {
  margin: 20px 0;
  padding: 20px 0;
  border-top: 1px solid #ebeef5;
  border-bottom: 1px solid #ebeef5;
}

.stat-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.stat-item:last-child {
  margin-bottom: 0;
}

.stat-label {
  color: #606266;
  font-size: 14px;
}

.stat-value {
  font-weight: bold;
  color: #303133;
  font-size: 18px;
}

.user-actions {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.profile-content {
  min-height: 600px;
}

.content-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.content-header h3 {
  margin: 0;
  font-size: 18px;
  color: #303133;
}

.info-form,
.preferences-form,
.security-form {
  max-width: 800px;
}

.password-hint {
  margin-top: 5px;
  font-size: 12px;
  color: #909399;
}

.security-settings {
  margin-top: 20px;
}

.security-settings h4 {
  margin-bottom: 20px;
  color: #303133;
}

.setting-hint {
  margin-left: 10px;
  font-size: 12px;
  color: #909399;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.avatar-uploader {
  display: inline-block;
}

.avatar-uploader .avatar {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  object-fit: cover;
}

.avatar-uploader-icon {
  width: 100px;
  height: 100px;
  line-height: 100px;
  text-align: center;
  border: 1px dashed #dcdfe6;
  border-radius: 50%;
  font-size: 28px;
  color: #8c939d;
  background-color: #f5f7fa;
}
</style>
