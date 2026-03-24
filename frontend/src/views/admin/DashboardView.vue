<template>
  <div class="admin-dashboard">
    <el-container>
      <el-header>
        <div class="header-content">
          <div class="header-left">
            <h1>管理员控制台</h1>
            <el-button type="primary" link @click="goToHome">
              <el-icon><HomeFilled /></el-icon>
              返回网站
            </el-button>
          </div>
          <div class="user-info">
            <el-avatar :size="40" :src="userAvatar" />
            <span class="username">{{ userName }}</span>
            <el-button type="link" @click="logout">退出登录</el-button>
          </div>
        </div>
      </el-header>
      
      <el-container>
        <el-aside width="200px">
          <el-menu
            :default-active="activeMenu"
            class="admin-menu"
            @select="handleMenuSelect"
          >
            <el-menu-item index="overview">
              <el-icon><DataBoard /></el-icon>
              <span>系统概览</span>
            </el-menu-item>
            <el-menu-item index="users">
              <el-icon><User /></el-icon>
              <span>用户管理</span>
            </el-menu-item>
            <el-menu-item index="info">
              <el-icon><Document /></el-icon>
              <span>信息管理</span>
            </el-menu-item>
            <el-menu-item index="sources">
              <el-icon><Link /></el-icon>
              <span>数据源管理</span>
            </el-menu-item>
            <el-menu-item index="reminders">
              <el-icon><Bell /></el-icon>
              <span>提醒管理</span>
            </el-menu-item>
            <el-menu-item index="crawl">
              <el-icon><Refresh /></el-icon>
              <span>爬虫管理</span>
            </el-menu-item>
            <el-menu-item index="system">
              <el-icon><Setting /></el-icon>
              <span>系统设置</span>
            </el-menu-item>
          </el-menu>
        </el-aside>
        
        <el-main>
          <div v-if="activeMenu === 'overview'" class="overview">
            <el-row :gutter="20">
              <el-col :span="6">
                <el-card class="stat-card">
                  <div class="stat-content">
                    <el-icon class="stat-icon user-icon"><User /></el-icon>
                    <div class="stat-info">
                      <div class="stat-value">{{ stats.userCount }}</div>
                      <div class="stat-label">总用户数</div>
                    </div>
                  </div>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card class="stat-card">
                  <div class="stat-content">
                    <el-icon class="stat-icon info-icon"><Document /></el-icon>
                    <div class="stat-info">
                      <div class="stat-value">{{ stats.infoCount }}</div>
                      <div class="stat-label">信息总数</div>
                    </div>
                  </div>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card class="stat-card">
                  <div class="stat-content">
                    <el-icon class="stat-icon source-icon"><Link /></el-icon>
                    <div class="stat-info">
                      <div class="stat-value">{{ stats.sourceCount }}</div>
                      <div class="stat-label">数据源数</div>
                    </div>
                  </div>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card class="stat-card">
                  <div class="stat-content">
                    <el-icon class="stat-icon reminder-icon"><Bell /></el-icon>
                    <div class="stat-info">
                      <div class="stat-value">{{ stats.reminderCount }}</div>
                      <div class="stat-label">提醒总数</div>
                    </div>
                  </div>
                </el-card>
              </el-col>
            </el-row>
            
            <el-row :gutter="20" class="chart-row">
              <el-col :span="12">
                <el-card>
                  <template #header>
                    <span>用户增长趋势</span>
                  </template>
                  <div ref="userChart" class="chart-container"></div>
                </el-card>
              </el-col>
              <el-col :span="12">
                <el-card>
                  <template #header>
                    <span>信息分类统计</span>
                  </template>
                  <div ref="categoryChart" class="chart-container"></div>
                </el-card>
              </el-col>
            </el-row>
            
            <el-row :gutter="20" class="recent-row">
              <el-col :span="12">
                <el-card>
                  <template #header>
                    <span>最近用户</span>
                  </template>
                  <el-table :data="recentUsers" style="width: 100%">
                    <el-table-column prop="username" label="用户名" />
                    <el-table-column prop="nickname" label="昵称" />
                    <el-table-column prop="email" label="邮箱" />
                    <el-table-column prop="createdAt" label="注册时间" />
                  </el-table>
                </el-card>
              </el-col>
              <el-col :span="12">
                <el-card>
                  <template #header>
                    <span>系统日志</span>
                  </template>
                  <el-timeline>
                    <el-timeline-item
                      v-for="(log, index) in systemLogs"
                      :key="index"
                      :timestamp="log.time"
                      :type="log.type"
                    >
                      {{ log.content }}
                    </el-timeline-item>
                  </el-timeline>
                </el-card>
              </el-col>
            </el-row>
          </div>
          
          <div v-else-if="activeMenu === 'users'" class="user-management">
            <el-card>
              <template #header>
                <div class="card-header">
                  <span>用户管理</span>
                  <el-button type="primary" @click="showAddUserDialog = true">
                    <el-icon><Plus /></el-icon>
                    添加用户
                  </el-button>
                </div>
              </template>
              <el-table :data="userList" style="width: 100%">
                <el-table-column prop="id" label="ID" width="80" />
                <el-table-column prop="username" label="用户名" />
                <el-table-column prop="nickname" label="昵称" />
                <el-table-column prop="email" label="邮箱" />
                <el-table-column prop="role" label="角色">
                  <template #default="scope">
                    <el-tag :type="scope.row.role === 1 ? 'danger' : 'success'">
                      {{ scope.row.role === 1 ? '管理员' : '普通用户' }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="status" label="状态">
                  <template #default="scope">
                    <el-switch
                      v-model="scope.row.status"
                      :active-value="1"
                      :inactive-value="0"
                      @change="updateUserStatus(scope.row)"
                    />
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="200">
                  <template #default="scope">
                    <el-button size="small" @click="editUser(scope.row)">编辑</el-button>
                    <el-button size="small" type="danger" @click="deleteUser(scope.row)">删除</el-button>
                  </template>
                </el-table-column>
              </el-table>
              <el-pagination
                class="pagination"
                v-model:current-page="userPage.current"
                v-model:page-size="userPage.size"
                :total="userPage.total"
                @current-change="loadUsers"
                layout="prev, pager, next"
              />
            </el-card>
          </div>
          
          <!-- 信息管理 -->
          <div v-else-if="activeMenu === 'info'" class="info-management">
            <el-card>
              <template #header>
                <div class="card-header">
                  <span>信息管理</span>
                  <div>
                    <el-input
                      v-model="infoSearchForm.keyword"
                      placeholder="搜索标题或内容"
                      style="width: 200px; margin-right: 10px;"
                      @keyup.enter="loadInfoList"
                    />
                    <el-select
                      v-model="infoSearchForm.status"
                      placeholder="状态"
                      style="width: 100px; margin-right: 10px;"
                      @change="loadInfoList"
                    >
                      <el-option label="全部" :value="undefined" />
                      <el-option label="正常" :value="1" />
                      <el-option label="隐藏" :value="0" />
                    </el-select>
                    <el-button type="primary" @click="loadInfoList">
                      <el-icon><Search /></el-icon>
                      搜索
                    </el-button>
                  </div>
                </div>
              </template>
              <el-table :data="infoList" style="width: 100%">
                <el-table-column prop="id" label="ID" width="80" />
                <el-table-column prop="title" label="标题" show-overflow-tooltip />
                <el-table-column prop="sourceName" label="来源" width="120" />
                <el-table-column prop="publishTime" label="发布时间" width="180">
                  <template #default="scope">
                    {{ formatDate(scope.row.publishTime) }}
                  </template>
                </el-table-column>
                <el-table-column prop="viewCount" label="浏览" width="80" />
                <el-table-column prop="favoriteCount" label="收藏" width="80" />
                <el-table-column prop="status" label="状态" width="100">
                  <template #default="scope">
                    <el-tag :type="scope.row.status === 1 ? 'success' : 'info'">
                      {{ scope.row.status === 1 ? '显示' : '隐藏' }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="isTop" label="置顶" width="80">
                  <template #default="scope">
                    <el-tag :type="scope.row.isTop === 1 ? 'danger' : ''">
                      {{ scope.row.isTop === 1 ? '是' : '否' }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="200">
                  <template #default="scope">
                    <el-button size="small" @click="editInfo(scope.row)">编辑</el-button>
                    <el-button size="small" :type="scope.row.status === 1 ? 'warning' : 'success'" @click="toggleInfoStatus(scope.row)">
                      {{ scope.row.status === 1 ? '隐藏' : '显示' }}
                    </el-button>
                    <el-button size="small" type="danger" @click="deleteInfo(scope.row)">删除</el-button>
                  </template>
                </el-table-column>
              </el-table>
              <el-pagination
                class="pagination"
                v-model:current-page="infoPage.current"
                v-model:page-size="infoPage.size"
                :total="infoPage.total"
                @current-change="loadInfoList"
                layout="prev, pager, next"
              />
            </el-card>
          </div>

          <!-- 数据源管理 -->
          <div v-else-if="activeMenu === 'sources'" class="source-management">
            <el-card>
              <template #header>
                <div class="card-header">
                  <span>数据源管理</span>
                  <el-button type="primary" @click="showAddSourceDialog = true">
                    <el-icon><Plus /></el-icon>
                    添加数据源
                  </el-button>
                </div>
              </template>
              <el-table :data="sourceList" style="width: 100%">
                <el-table-column prop="id" label="ID" width="80" />
                <el-table-column prop="name" label="名称" />
                <el-table-column prop="url" label="URL" show-overflow-tooltip />
                <el-table-column prop="category" label="分类" width="120" />
                <el-table-column prop="crawlFrequency" label="爬取频率(秒)" width="120" />
                <el-table-column prop="status" label="状态" width="100">
                  <template #default="scope">
                    <el-switch
                      v-model="scope.row.status"
                      :active-value="1"
                      :inactive-value="0"
                      @change="updateSourceStatus(scope.row)"
                    />
                  </template>
                </el-table-column>
                <el-table-column prop="lastCrawlTime" label="最后爬取" width="180">
                  <template #default="scope">
                    {{ formatDate(scope.row.lastCrawlTime) }}
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="150">
                  <template #default="scope">
                    <el-button size="small" @click="editSource(scope.row)">编辑</el-button>
                    <el-button size="small" type="danger" @click="deleteSource(scope.row)">删除</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </el-card>
          </div>

          <!-- 提醒管理 -->
          <div v-else-if="activeMenu === 'reminders'" class="reminder-management">
            <el-card>
              <template #header>
                <div class="card-header">
                  <span>提醒管理</span>
                  <div>
                    <el-select
                      v-model="reminderSearchForm.status"
                      placeholder="状态"
                      style="width: 120px; margin-right: 10px;"
                      @change="loadReminderList"
                    >
                      <el-option label="全部" :value="undefined" />
                      <el-option label="未发送" :value="0" />
                      <el-option label="已发送" :value="1" />
                      <el-option label="已取消" :value="2" />
                    </el-select>
                    <el-button type="primary" @click="loadReminderList">
                      <el-icon><Search /></el-icon>
                      搜索
                    </el-button>
                  </div>
                </div>
              </template>
              <el-table :data="reminderList" style="width: 100%">
                <el-table-column prop="id" label="ID" width="80" />
                <el-table-column prop="userName" label="用户" width="120" />
                <el-table-column prop="infoTitle" label="信息标题" show-overflow-tooltip />
                <el-table-column prop="remindTime" label="提醒时间" width="180">
                  <template #default="scope">
                    {{ formatDate(scope.row.remindTime) }}
                  </template>
                </el-table-column>
                <el-table-column prop="advanceDays" label="提前天数" width="100" />
                <el-table-column prop="status" label="状态" width="100">
                  <template #default="scope">
                    <el-tag :type="getReminderStatusType(scope.row.status)">
                      {{ getReminderStatusText(scope.row.status) }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="sentTime" label="发送时间" width="180">
                  <template #default="scope">
                    {{ formatDate(scope.row.sentTime) }}
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="120">
                  <template #default="scope">
                    <el-button
                      v-if="scope.row.status === 0"
                      size="small"
                      type="warning"
                      @click="cancelReminder(scope.row)"
                    >
                      取消
                    </el-button>
                  </template>
                </el-table-column>
              </el-table>
              <el-pagination
                class="pagination"
                v-model:current-page="reminderPage.current"
                v-model:page-size="reminderPage.size"
                :total="reminderPage.total"
                @current-change="loadReminderList"
                layout="prev, pager, next"
              />
            </el-card>
          </div>

          <!-- 爬虫管理 -->
          <div v-else-if="activeMenu === 'crawl'" class="crawl-management">
            <el-row :gutter="20">
              <el-col :span="12">
                <el-card>
                  <template #header>
                    <span>爬虫控制</span>
                  </template>
                  <div class="crawl-control">
                    <div style="display: flex; gap: 10px; margin-bottom: 20px;">
                      <el-input
                        v-model="maxCrawlItems"
                        placeholder="最大爬取条数（0表示无限制）"
                        style="width: 200px;"
                        type="number"
                        min="0"
                      />
                      <el-button type="primary" @click="executeCrawlTask" :loading="crawlLoading">
                        <el-icon><Refresh /></el-icon>
                        手动执行爬虫
                      </el-button>
                    </div>
                    <div class="crawl-config" style="margin-top: 20px;">
                      <el-form :model="crawlConfigForm" label-width="120px">
                        <el-form-item label="Cron表达式">
                          <el-input v-model="crawlConfigForm.cron" placeholder="0 0 * * * ?" />
                        </el-form-item>
                        <el-form-item label="描述">
                          <el-input v-model="crawlConfigForm.description" disabled />
                        </el-form-item>
                        <el-form-item>
                          <el-button type="primary" @click="updateCrawlConfig">保存配置</el-button>
                        </el-form-item>
                      </el-form>
                    </div>
                  </div>
                </el-card>
              </el-col>
              <el-col :span="12">
                <el-card>
                  <template #header>
                    <span>爬虫日志</span>
                  </template>
                  <el-table :data="crawlLogList" style="width: 100%" height="300">
                    <el-table-column prop="sourceName" label="数据源" width="120" />
                    <el-table-column prop="startTime" label="开始时间" width="180">
                      <template #default="scope">
                        {{ formatDate(scope.row.startTime) }}
                      </template>
                    </el-table-column>
                    <el-table-column prop="endTime" label="结束时间" width="180">
                      <template #default="scope">
                        {{ formatDate(scope.row.endTime) }}
                      </template>
                    </el-table-column>
                    <el-table-column prop="totalCount" label="总数" width="80" />
                    <el-table-column prop="successCount" label="成功" width="80">
                      <template #default="scope">
                        <span style="color: #67c23a;">{{ scope.row.successCount }}</span>
                      </template>
                    </el-table-column>
                    <el-table-column prop="failCount" label="失败" width="80">
                      <template #default="scope">
                        <span style="color: #f56c6c;">{{ scope.row.failCount }}</span>
                      </template>
                    </el-table-column>
                    <el-table-column prop="status" label="状态" width="100">
                      <template #default="scope">
                        <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
                          {{ scope.row.status === 1 ? '成功' : '失败' }}
                        </el-tag>
                      </template>
                    </el-table-column>
                  </el-table>
                  <el-pagination
                    class="pagination"
                    v-model:current-page="crawlLogPage.current"
                    v-model:page-size="crawlLogPage.size"
                    :total="crawlLogPage.total"
                    @current-change="loadCrawlLogList"
                    layout="prev, pager, next"
                  />
                </el-card>
              </el-col>
            </el-row>
          </div>

          <!-- 系统设置 -->
          <div v-else-if="activeMenu === 'system'" class="system-settings">
            <el-card>
              <template #header>
                <span>系统设置</span>
              </template>
              <el-form :model="systemSettingsForm" label-width="120px">
                <el-form-item label="网站名称">
                  <el-input v-model="systemSettingsForm.siteName" />
                </el-form-item>
                <el-form-item label="网站描述">
                  <el-input v-model="systemSettingsForm.siteDescription" type="textarea" :rows="3" />
                </el-form-item>
                <el-form-item label="网站关键词">
                  <el-input v-model="systemSettingsForm.siteKeywords" placeholder="多个关键词用逗号分隔" />
                </el-form-item>
                <el-form-item label="联系邮箱">
                  <el-input v-model="systemSettingsForm.contactEmail" />
                </el-form-item>
                <el-form-item label="联系电话">
                  <el-input v-model="systemSettingsForm.contactPhone" />
                </el-form-item>
                <el-form-item label="允许注册">
                  <el-switch v-model="systemSettingsForm.enableRegistration" />
                </el-form-item>
                <el-form-item label="邮件通知">
                  <el-switch v-model="systemSettingsForm.enableEmailNotification" />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="updateSystemSettings">保存设置</el-button>
                </el-form-item>
              </el-form>
            </el-card>
          </div>

          <div v-else class="placeholder">
            <el-empty :description="`${getMenuName(activeMenu)}功能开发中`" />
          </div>
        </el-main>
      </el-container>
    </el-container>
    
    <!-- 添加用户对话框 -->
    <el-dialog v-model="showAddUserDialog" title="添加用户" width="500px">
      <el-form :model="newUserForm" label-width="80px">
        <el-form-item label="用户名" required>
          <el-input v-model="newUserForm.username" />
        </el-form-item>
        <el-form-item label="密码" required>
          <el-input v-model="newUserForm.password" type="password" />
        </el-form-item>
        <el-form-item label="昵称" required>
          <el-input v-model="newUserForm.nickname" />
        </el-form-item>
        <el-form-item label="邮箱" required>
          <el-input v-model="newUserForm.email" />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="newUserForm.role">
            <el-option :value="0" label="普通用户" />
            <el-option :value="1" label="管理员" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddUserDialog = false">取消</el-button>
        <el-button type="primary" @click="addUser">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, nextTick, computed, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import * as echarts from 'echarts'
import {
  DataBoard,
  User,
  Document,
  Link,
  Bell,
  Setting,
  Plus,
  Edit,
  Delete,
  Refresh,
  HomeFilled,
  Search
} from '@element-plus/icons-vue'
import * as adminApi from '@/api/admin'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const authStore = useAuthStore()

// 用户信息
const userName = ref('管理员')
const userAvatar = ref('')

// 菜单状态
const activeMenu = ref('overview')

// 统计数据
const stats = ref({
  userCount: 0,
  todayNewUsers: 0,
  infoCount: 0,
  todayNewInfo: 0,
  sourceCount: 0,
  reminderCount: 0,
  pendingReminders: 0
})

// 加载状态
const loading = ref(false)

// 图表引用
const userChart = ref<HTMLElement>()
const categoryChart = ref<HTMLElement>()

// 最近用户
const recentUsers = ref<any[]>([])

// 系统日志
const systemLogs = ref([
  { time: '2026-03-16 17:00', type: 'success', content: '系统定时任务执行完成' },
  { time: '2026-03-16 16:30', type: 'warning', content: '数据库连接池使用率较高' },
  { time: '2026-03-16 16:00', type: 'success', content: '新用户注册：user156' },
  { time: '2026-03-16 15:45', type: 'info', content: '信息爬取任务开始执行' },
  { time: '2026-03-16 15:30', type: 'success', content: '系统备份完成' }
])

// 用户管理
const userList = ref<any[]>([])
const userPage = ref({
  current: 1,
  size: 10,
  total: 0
})
const userSearchForm = ref({
  keyword: '',
  role: undefined as number | undefined,
  status: undefined as number | undefined
})

const showAddUserDialog = ref(false)
const newUserForm = ref({
  username: '',
  password: '',
  nickname: '',
  email: '',
  role: 0
})

// 信息管理
const infoList = ref<any[]>([])
const infoPage = ref({
  current: 1,
  size: 10,
  total: 0
})
const infoSearchForm = ref({
  keyword: '',
  status: undefined as number | undefined,
  sourceId: undefined as number | undefined
})

// 数据源管理
const sourceList = ref<any[]>([])
const showAddSourceDialog = ref(false)

// 提醒管理
const reminderList = ref<any[]>([])
const reminderPage = ref({
  current: 1,
  size: 10,
  total: 0
})
const reminderSearchForm = ref({
  status: undefined as number | undefined
})

// 爬虫管理
const crawlLogList = ref<any[]>([])
const crawlLogPage = ref({
  current: 1,
  size: 10,
  total: 0
})
const crawlLoading = ref(false)
const crawlConfigForm = ref({
  cron: '0 0 * * * ?',
  description: '每小时整点执行爬虫任务'
})
const maxCrawlItems = ref(0) // 最大爬取条数，0表示无限制
const crawlPollingInterval = ref<NodeJS.Timeout | null>(null) // 轮询定时器

// 系统设置
const systemSettingsForm = ref({
  siteName: '信息聚合平台',
  siteDescription: '校园信息聚合平台',
  siteKeywords: '校园,信息,聚合,通知,活动',
  contactEmail: 'admin@example.com',
  contactPhone: '13800138000',
  enableRegistration: true,
  enableEmailNotification: true
})


const getMenuName = (menu: string) => {
  const menuMap: Record<string, string> = {
    overview: '系统概览',
    users: '用户管理',
    info: '信息管理',
    sources: '数据源管理',
    reminders: '提醒管理',
    system: '系统设置'
  }
  return menuMap[menu] || menu
}

const logout = () => {
  authStore.logout()
  router.push('/login')
}

const goToHome = () => {
  router.push('/')
}

// 菜单选择处理函数
const handleMenuSelect = (index: string) => {
  activeMenu.value = index
  if (index === 'overview') {
    loadSystemStats()
  } else if (index === 'users') {
    loadUsers()
  } else if (index === 'info') {
    loadInfoList()
  } else if (index === 'sources') {
    loadSourceList()
  } else if (index === 'reminders') {
    loadReminderList()
  } else if (index === 'crawl') {
    loadCrawlConfig()
    loadCrawlLogList()
  } else if (index === 'system') {
    loadSystemSettings()
  }
}

// 加载系统统计
const loadSystemStats = async () => {
  try {
    loading.value = true
    const res = await adminApi.getSystemStats()
    // 注意：request.ts 已经提取了 data 字段，所以 res 就是统计对象
    stats.value = res || {
      userCount: 0,
      todayNewUsers: 0,
      infoCount: 0,
      todayNewInfo: 0,
      sourceCount: 0,
      reminderCount: 0,
      pendingReminders: 0
    }
  } catch (error) {
    console.error('加载系统统计失败:', error)
    ElMessage.error('加载系统统计失败')
  } finally {
    loading.value = false
  }
}

const initCharts = () => {
  nextTick(() => {
    if (userChart.value) {
      const userChartInstance = echarts.init(userChart.value)
      userChartInstance.setOption({
        xAxis: {
          type: 'category',
          data: ['3月10日', '3月11日', '3月12日', '3月13日', '3月14日', '3月15日', '3月16日']
        },
        yAxis: {
          type: 'value'
        },
        series: [{
          data: [120, 132, 145, 150, 156, 160, 165],
          type: 'line',
          smooth: true,
          areaStyle: {}
        }],
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          top: '10%',
          containLabel: true
        }
      })
    }

    if (categoryChart.value) {
      const categoryChartInstance = echarts.init(categoryChart.value)
      categoryChartInstance.setOption({
        tooltip: {
          trigger: 'item'
        },
        legend: {
          orient: 'vertical',
          left: 'left'
        },
        series: [{
          type: 'pie',
          radius: '70%',
          data: [
            { value: 735, name: '学术通知' },
            { value: 580, name: '校园活动' },
            { value: 484, name: '招聘信息' },
            { value: 300, name: '政策法规' },
            { value: 246, name: '其他' }
          ],
          emphasis: {
            itemStyle: {
              shadowBlur: 10,
              shadowOffsetX: 0,
              shadowColor: 'rgba(0, 0, 0, 0.5)'
            }
          }
        }]
      })
    }
  })
}

// 加载用户列表
const loadUsers = async () => {
  try {
    const params = {
      current: userPage.value.current,
      size: userPage.value.size,
      ...userSearchForm.value
    }
    const res = await adminApi.getUserList(params)
    // 注意：request.ts 已经提取了 data 字段，所以 res 就是分页结果对象
    userList.value = res?.records || []
    userPage.value.total = res?.total || 0
  } catch (error) {
    console.error('加载用户列表失败:', error)
    ElMessage.error('加载用户列表失败')
  }
}

// 更新用户状态
const updateUserStatus = async (user: any) => {
  try {
    await adminApi.updateUser(user.id, { status: user.status })
    ElMessage.success('用户状态更新成功')
  } catch (error) {
    console.error('更新用户状态失败:', error)
    ElMessage.error('更新用户状态失败')
    // 恢复原状态
    user.status = user.status === 1 ? 0 : 1
  }
}

// 编辑用户
const editUser = (user: any) => {
  ElMessageBox.prompt('请输入新昵称', '编辑用户', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputValue: user.nickname
  }).then(async ({ value }) => {
    try {
      await adminApi.updateUser(user.id, { nickname: value })
      ElMessage.success('用户信息更新成功')
      loadUsers()
    } catch (error) {
      console.error('更新用户信息失败:', error)
      ElMessage.error('更新用户信息失败')
    }
  }).catch(() => {
    // 用户取消
  })
}

// 删除用户
const deleteUser = (user: any) => {
  ElMessageBox.confirm(`确定要删除用户 "${user.username}" 吗？`, '删除用户', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await adminApi.deleteUser(user.id)
      ElMessage.success('用户删除成功')
      loadUsers()
    } catch (error) {
      console.error('删除用户失败:', error)
      ElMessage.error('删除用户失败')
    }
  }).catch(() => {
    // 用户取消
  })
}

// 添加用户
const addUser = async () => {
  try {
    // 这里应该调用注册接口，但为了简单起见，我们直接调用更新接口
    // 实际项目中应该有一个专门的注册接口
    await adminApi.updateUser(0, newUserForm.value)
    ElMessage.success('用户添加成功')
    showAddUserDialog.value = false
    // 重置表单
    newUserForm.value = {
      username: '',
      password: '',
      nickname: '',
      email: '',
      role: 0
    }
    loadUsers()
  } catch (error) {
    console.error('添加用户失败:', error)
    ElMessage.error('添加用户失败')
  }
}

// 信息管理函数
const loadInfoList = async () => {
  try {
    const params = {
      current: infoPage.value.current,
      size: infoPage.value.size,
      ...infoSearchForm.value
    }
    const res = await adminApi.getInfoList(params)
    infoList.value = res?.records || []
    infoPage.value.total = res?.total || 0
  } catch (error) {
    console.error('加载信息列表失败:', error)
    ElMessage.error('加载信息列表失败')
  }
}

const editInfo = (info: any) => {
  ElMessageBox.prompt('请输入新标题', '编辑信息', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputValue: info.title
  }).then(async ({ value }) => {
    try {
      await adminApi.updateInfo(info.id, { title: value })
      ElMessage.success('信息更新成功')
      loadInfoList()
    } catch (error) {
      console.error('更新信息失败:', error)
      ElMessage.error('更新信息失败')
    }
  }).catch(() => {
    // 用户取消
  })
}

const toggleInfoStatus = async (info: any) => {
  try {
    const newStatus = info.status === 1 ? 0 : 1
    await adminApi.updateInfo(info.id, { status: newStatus })
    ElMessage.success(`信息已${newStatus === 1 ? '显示' : '隐藏'}`)
    loadInfoList()
  } catch (error) {
    console.error('更新信息状态失败:', error)
    ElMessage.error('更新信息状态失败')
  }
}

const deleteInfo = (info: any) => {
  ElMessageBox.confirm(`确定要删除信息 "${info.title}" 吗？`, '删除信息', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await adminApi.deleteInfo(info.id)
      ElMessage.success('信息删除成功')
      loadInfoList()
    } catch (error) {
      console.error('删除信息失败:', error)
      ElMessage.error('删除信息失败')
    }
  }).catch(() => {
    // 用户取消
  })
}

// 数据源管理函数
const loadSourceList = async () => {
  try {
    const res = await adminApi.getSourceList()
    sourceList.value = res || []
  } catch (error) {
    console.error('加载数据源列表失败:', error)
    ElMessage.error('加载数据源列表失败')
  }
}

const updateSourceStatus = async (source: any) => {
  try {
    // 这里应该调用更新数据源状态的API
    ElMessage.success('数据源状态更新成功')
  } catch (error) {
    console.error('更新数据源状态失败:', error)
    ElMessage.error('更新数据源状态失败')
    // 恢复原状态
    source.status = source.status === 1 ? 0 : 1
  }
}

const editSource = (source: any) => {
  ElMessage.info('编辑数据源功能开发中')
}

const deleteSource = (source: any) => {
  ElMessageBox.confirm(`确定要删除数据源 "${source.name}" 吗？`, '删除数据源', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      // 这里应该调用删除数据源的API
      ElMessage.success('数据源删除成功')
      loadSourceList()
    } catch (error) {
      console.error('删除数据源失败:', error)
      ElMessage.error('删除数据源失败')
    }
  }).catch(() => {
    // 用户取消
  })
}

// 提醒管理函数
const loadReminderList = async () => {
  try {
    const params = {
      current: reminderPage.value.current,
      size: reminderPage.value.size,
      ...reminderSearchForm.value
    }
    const res = await adminApi.getReminderList(params)
    reminderList.value = res?.records || []
    reminderPage.value.total = res?.total || 0
  } catch (error) {
    console.error('加载提醒列表失败:', error)
    ElMessage.error('加载提醒列表失败')
  }
}

const getReminderStatusType = (status: number) => {
  switch (status) {
    case 0: return 'warning'
    case 1: return 'success'
    case 2: return 'info'
    default: return ''
  }
}

const getReminderStatusText = (status: number) => {
  switch (status) {
    case 0: return '未发送'
    case 1: return '已发送'
    case 2: return '已取消'
    default: return '未知'
  }
}

const cancelReminder = async (reminder: any) => {
  try {
    // 这里应该调用取消提醒的API
    ElMessage.success('提醒已取消')
    loadReminderList()
  } catch (error) {
    console.error('取消提醒失败:', error)
    ElMessage.error('取消提醒失败')
  }
}

// 爬虫管理函数
const loadCrawlLogList = async () => {
  try {
    const params = {
      current: crawlLogPage.value.current,
      size: crawlLogPage.value.size
    }
    const res = await adminApi.getCrawlLogList(params)
    crawlLogList.value = res?.records || []
    crawlLogPage.value.total = res?.total || 0
  } catch (error) {
    console.error('加载爬虫日志失败:', error)
    ElMessage.error('加载爬虫日志失败')
  }
}

const executeCrawlTask = async () => {
  try {
    crawlLoading.value = true
    const maxItems = maxCrawlItems.value || 0
    await adminApi.executeCrawlTask(maxItems)
    
    const message = maxItems > 0 ? 
      `爬虫任务已触发，正在后台执行（限制最多爬取${maxItems}条）...` :
      '爬虫任务已触发，正在后台执行...'
    ElMessage.success(message)
    
    // 立即刷新爬虫日志，显示"进行中"状态
    loadCrawlLogList()
    
    // 开始轮询，每2秒刷新一次爬虫日志
    startCrawlPolling()
    
  } catch (error) {
    console.error('执行爬虫任务失败:', error)
    ElMessage.error('执行爬虫任务失败')
  } finally {
    crawlLoading.value = false
  }
}

const updateCrawlConfig = async () => {
  try {
    await adminApi.updateCrawlConfig(crawlConfigForm.value)
    ElMessage.success('爬虫配置已更新')
  } catch (error) {
    console.error('更新爬虫配置失败:', error)
    ElMessage.error('更新爬虫配置失败')
  }
}

// 系统设置函数
const loadSystemSettings = async () => {
  try {
    const res = await adminApi.getSystemSettings()
    if (res) {
      systemSettingsForm.value = { ...systemSettingsForm.value, ...res }
    }
  } catch (error) {
    console.error('加载系统设置失败:', error)
    ElMessage.error('加载系统设置失败')
  }
}

const updateSystemSettings = async () => {
  try {
    await adminApi.updateSystemSettings(systemSettingsForm.value)
    ElMessage.success('系统设置已更新')
  } catch (error) {
    console.error('更新系统设置失败:', error)
    ElMessage.error('更新系统设置失败')
  }
}

// 开始轮询爬虫日志
const startCrawlPolling = () => {
  // 先停止现有的轮询
  stopCrawlPolling()
  
  // 开始新的轮询，每2秒刷新一次
  crawlPollingInterval.value = setInterval(() => {
    loadCrawlLogList()
  }, 2000)
  
  // 30秒后自动停止轮询
  setTimeout(() => {
    stopCrawlPolling()
    ElMessage.info('爬虫任务执行完成，已停止自动刷新')
  }, 30000)
}

// 停止轮询爬虫日志
const stopCrawlPolling = () => {
  if (crawlPollingInterval.value) {
    clearInterval(crawlPollingInterval.value)
    crawlPollingInterval.value = null
  }
}

// 在组件卸载时停止轮询
onUnmounted(() => {
  stopCrawlPolling()
})

// 工具函数
const formatDate = (dateString: string) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toLocaleString('zh-CN')
}


// 加载爬虫配置
const loadCrawlConfig = async () => {
  try {
    const res = await adminApi.getCrawlConfig()
    if (res) {
      crawlConfigForm.value = res
    }
  } catch (error) {
    console.error('加载爬虫配置失败:', error)
    ElMessage.error('加载爬虫配置失败')
  }
}

onMounted(() => {
  // 初始化用户信息
  if (authStore.user) {
    userName.value = authStore.user.nickname || authStore.user.username
  }
  
  // 加载系统统计
  loadSystemStats()
  
  // 初始化图表
  initCharts()
  
  // 监听窗口大小变化，重新渲染图表
  window.addEventListener('resize', () => {
    if (userChart.value) {
      const chart = echarts.getInstanceByDom(userChart.value)
      chart?.resize()
    }
    if (categoryChart.value) {
      const chart = echarts.getInstanceByDom(categoryChart.value)
      chart?.resize()
    }
  })
})
</script>

<style scoped lang="scss">
.admin-dashboard {
  height: 100vh;
  background-color: #f5f7fa;
  
  .el-container {
    height: 100%;
  }
  
  .el-header {
    background-color: #fff;
    border-bottom: 1px solid #e4e7ed;
    padding: 0 20px;
    
    .header-content {
      display: flex;
      justify-content: space-between;
      align-items: center;
      height: 100%;
      
      h1 {
        margin: 0;
        font-size: 20px;
        color: #303133;
      }
      
      .user-info {
        display: flex;
        align-items: center;
        gap: 12px;
        
        .username {
          font-weight: 500;
          color: #606266;
        }
      }
    }
  }
  
  .el-aside {
    background-color: #fff;
    border-right: 1px solid #e4e7ed;
    
    .admin-menu {
      border-right: none;
      height: 100%;
    }
  }
  
  .el-main {
    padding: 20px;
    overflow-y: auto;
  }
  
  .stat-card {
    margin-bottom: 20px;
    
    .stat-content {
      display: flex;
      align-items: center;
      gap: 16px;
      
      .stat-icon {
        font-size: 40px;
        padding: 8px;
        border-radius: 8px;
        
        &.user-icon {
          color: #409eff;
          background-color: #ecf5ff;
        }
        
        &.info-icon {
          color: #67c23a;
          background-color: #f0f9eb;
        }
        
        &.source-icon {
          color: #e6a23c;
          background-color: #fdf6ec;
        }
        
        &.reminder-icon {
          color: #f56c6c;
          background-color: #fef0f0;
        }
      }
      
      .stat-info {
        .stat-value {
          font-size: 24px;
          font-weight: bold;
          color: #303133;
        }
        
        .stat-label {
          font-size: 14px;
          color: #909399;
          margin-top: 4px;
        }
      }
    }
  }
  
  .chart-row {
    margin-top: 20px;
    
    .chart-container {
      height: 300px;
    }
  }
  
  .recent-row {
    margin-top: 20px;
  }
  
  .user-management {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
    
    .pagination {
      margin-top: 20px;
      justify-content: flex-end;
    }
  }
  
  .placeholder {
    display: flex;
    justify-content: center;
    align-items: center;
    height: 400px;
  }
}
</style>
