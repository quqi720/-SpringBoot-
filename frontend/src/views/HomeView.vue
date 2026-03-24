<template>
  <div class="home-container">
    <!-- 导航栏 -->
    <el-header class="header">
      <div class="header-left">
        <h1 class="logo">信息聚合平台</h1>
        <el-menu
          :default-active="activeMenu"
          mode="horizontal"
          @select="handleMenuSelect"
        >
          <el-menu-item index="home">首页</el-menu-item>
          <el-menu-item index="calendar">日历</el-menu-item>
          <el-menu-item index="favorites">收藏</el-menu-item>
          <el-menu-item index="profile">个人中心</el-menu-item>
          <el-menu-item v-if="isAdmin" index="admin">管理后台</el-menu-item>
        </el-menu>
      </div>
      <div class="header-right">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索信息..."
          class="search-input"
          @keyup.enter="handleSearch"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <template v-if="isAuthenticated">
          <el-dropdown>
            <span class="user-info">
              <el-avatar :size="32" :src="user?.avatar" />
              <span class="username">{{ user?.nickname || user?.username }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="goToProfile">个人中心</el-dropdown-item>
                <el-dropdown-item @click="handleLogout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
        <template v-else>
          <el-button type="link" @click="goToLogin">登录</el-button>
          <el-button type="primary" @click="goToRegister">注册</el-button>
        </template>
      </div>
    </el-header>

    <!-- 主内容区 -->
    <div class="main-content">
      <!-- 筛选栏 -->
      <div class="filter-bar">
        <el-tabs v-model="activeTab" @tab-change="handleTabChange">
          <el-tab-pane label="全部" name="all" />
          <el-tab-pane label="竞赛" name="competition" />
          <el-tab-pane label="招聘" name="recruitment" />
          <el-tab-pane label="通知" name="notice" />
          <el-tab-pane label="订阅" name="subscribed" />
        </el-tabs>
        <div class="filter-actions">
          <el-select v-model="filter.sourceId" placeholder="选择信息源" clearable>
            <el-option
              v-for="source in infoSources"
              :key="source.id"
              :label="source.name"
              :value="source.id"
            />
          </el-select>
          <el-select v-model="filter.tag" placeholder="选择标签" clearable>
            <el-option
              v-for="tag in tags"
              :key="tag"
              :label="tag"
              :value="tag"
            />
          </el-select>
          <el-date-picker
            v-model="filter.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
          />
          <el-button type="primary" @click="loadInfoList">筛选</el-button>
          <el-button @click="resetFilter">重置</el-button>
        </div>
      </div>

      <!-- 信息列表 -->
      <div class="info-list">
        <el-empty v-if="infoList.length === 0 && !loading" description="暂无数据" />
        <div v-else class="info-cards">
          <el-card
            v-for="info in infoList"
            :key="info.id"
            class="info-card"
            @click="goToInfoDetail(info.id)"
          >
            <template #header>
              <div class="card-header">
                <div class="info-source">
                  <el-avatar :size="24" :src="info.source?.icon" />
                  <span class="source-name">{{ info.source?.name }}</span>
                  <el-tag
                    v-for="tag in info.tags?.slice(0, 2)"
                    :key="tag"
                    size="small"
                    class="tag"
                  >
                    {{ tag }}
                  </el-tag>
                </div>
                <div class="card-actions">
                  <el-button
                    :type="info.isFavorited ? 'danger' : 'default'"
                    size="small"
                    circle
                    @click.stop="toggleFavorite(info)"
                  >
                    <el-icon><Star /></el-icon>
                  </el-button>
                  <el-button
                    v-if="info.deadline"
                    :type="info.hasReminder ? 'success' : 'default'"
                    size="small"
                    circle
                    @click.stop="toggleReminder(info)"
                  >
                    <el-icon><Bell /></el-icon>
                  </el-button>
                </div>
              </div>
            </template>
            <div class="card-content">
              <h3 class="info-title">{{ info.title }}</h3>
              <p class="info-summary">{{ info.summary }}</p>
              <div class="card-footer">
                <div class="info-meta">
                  <span class="publish-time">
                    <el-icon><Clock /></el-icon>
                    {{ formatTime(info.publishTime) }}
                  </span>
                  <span v-if="info.deadline" class="deadline">
                    <el-icon><Calendar /></el-icon>
                    截止: {{ formatDate(info.deadline) }}
                  </span>
                  <span class="view-count">
                    <el-icon><View /></el-icon>
                    {{ info.viewCount }}
                  </span>
                </div>
              </div>
            </div>
          </el-card>
        </div>
        <div v-if="loading" class="loading">
          <el-icon class="loading-icon"><Loading /></el-icon>
          加载中...
        </div>
        <div v-if="hasMore" class="load-more">
          <el-button type="link" @click="loadMore">加载更多</el-button>
        </div>
      </div>

      <!-- 侧边栏 -->
      <div class="sidebar">
        <el-card class="sidebar-card">
          <template #header>
            <div class="sidebar-header">热门标签</div>
          </template>
          <div class="tag-cloud">
            <el-tag
              v-for="tag in hotTags"
              :key="tag.name"
              :type="tag.type"
              size="large"
              class="tag-item"
              @click="filterByTag(tag.name)"
            >
              {{ tag.name }} ({{ tag.count }})
            </el-tag>
          </div>
        </el-card>
        <el-card class="sidebar-card">
          <template #header>
            <div class="sidebar-header">猜你喜欢</div>
          </template>
          <div class="recommend-list">
            <div
              v-for="item in recommendList"
              :key="item.id"
              class="recommend-item"
              @click="goToInfoDetail(item.id)"
            >
              <h4 class="recommend-title">{{ item.title }}</h4>
              <div class="recommend-meta">
                <span class="source">{{ item.source?.name }}</span>
                <span class="time">{{ formatTime(item.publishTime) }}</span>
              </div>
            </div>
          </div>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { getInfoList, toggleFavorite as apiToggleFavorite, setReminder, cancelReminder, getHotTags, getRecommendList } from '@/api/info'
import { getInfoSources } from '@/api/source'
import { Search, ArrowDown, Star, Bell, Clock, Calendar, View, Loading } from '@element-plus/icons-vue'
import type { Info } from '@/types/info'
import type { InfoSource } from '@/types/source'
import dayjs from 'dayjs'
import relativeTime from 'dayjs/plugin/relativeTime'
import 'dayjs/locale/zh-cn'

// 配置 dayjs
dayjs.extend(relativeTime)
dayjs.locale('zh-cn')

const router = useRouter()
const authStore = useAuthStore()

const user = computed(() => authStore.user)
const isAdmin = computed(() => authStore.isAdmin)
const isAuthenticated = computed(() => authStore.isAuthenticated)

// 数据
const infoList = ref<Info[]>([])
const infoSources = ref<InfoSource[]>([])
const tags = ref<string[]>([])
const hotTags = ref<Array<{ name: string; count: number; type: string }>>([])
const recommendList = ref<Info[]>([])
const loading = ref(false)
const hasMore = ref(true)

// 筛选条件
const activeMenu = ref('home')
const activeTab = ref('all')
const searchKeyword = ref('')
const filter = ref({
  sourceId: null as number | null,
  tag: '',
  dateRange: [] as Date[],
})

// 分页
const pagination = ref({
  current: 1,
  size: 10,
  total: 0,
})

// 加载信息列表
const loadInfoList = async (reset = false) => {
  if (loading.value) return

  if (reset) {
    pagination.value.current = 1
    infoList.value = []
    hasMore.value = true
  }

  if (!hasMore.value) return

  loading.value = true
  try {
    const params = {
      current: pagination.value.current,
      size: pagination.value.size,
      sourceId: filter.value.sourceId,
      category: activeTab.value === 'all' ? undefined : activeTab.value,
      tag: filter.value.tag,
      keyword: searchKeyword.value,
      startTime: filter.value.dateRange[0] ? dayjs(filter.value.dateRange[0]).format('YYYY-MM-DD') : undefined,
      endTime: filter.value.dateRange[1] ? dayjs(filter.value.dateRange[1]).format('YYYY-MM-DD') : undefined,
    }

    const response = await getInfoList(params)
    const { records, total } = response

    if (reset) {
      infoList.value = records
    } else {
      infoList.value.push(...records)
    }

    pagination.value.total = total
    hasMore.value = records.length === pagination.value.size
  } catch (error) {
    console.error('加载信息列表失败:', error)
  } finally {
    loading.value = false
  }
}

// 加载更多
const loadMore = () => {
  pagination.value.current++
  loadInfoList()
}

// 切换收藏
const toggleFavorite = async (info: Info) => {
  try {
    await apiToggleFavorite(info.id)
    info.isFavorited = !info.isFavorited
    info.favoriteCount += info.isFavorited ? 1 : -1
  } catch (error) {
    console.error('切换收藏失败:', error)
  }
}

// 切换提醒
const toggleReminder = async (info: Info) => {
  try {
    if (info.hasReminder) {
      // 取消提醒 - 使用提醒ID
      if (info.reminderId) {
        await cancelReminder(info.reminderId)
        info.hasReminder = false
        info.reminderId = null
      }
    } else {
      // 设置提醒
      await setReminder(info.id, 1, 'site')
      info.hasReminder = true
      // 注意：这里需要从后端获取新创建的提醒ID
      // 在实际应用中，应该重新加载数据或从响应中获取提醒ID
    }
  } catch (error) {
    console.error('切换提醒失败:', error)
  }
}

// 搜索
const handleSearch = () => {
  loadInfoList(true)
}

// 重置筛选
const resetFilter = () => {
  filter.value = {
    sourceId: null,
    tag: '',
    dateRange: [],
  }
  searchKeyword.value = ''
  loadInfoList(true)
}

// 标签筛选
const filterByTag = (tag: string) => {
  filter.value.tag = tag
  loadInfoList(true)
}

// 标签切换
const handleTabChange = () => {
  loadInfoList(true)
}

// 菜单选择
const handleMenuSelect = (index: string) => {
  router.push({ name: index })
}

// 跳转到信息详情
const goToInfoDetail = (id: number) => {
  router.push({ name: 'info-detail', params: { id } })
}

// 跳转到登录页
const goToLogin = () => {
  router.push({ name: 'login' })
}

// 跳转到注册页
const goToRegister = () => {
  router.push({ name: 'register' })
}

// 跳转到个人中心
const goToProfile = () => {
  router.push({ name: 'profile' })
}

// 退出登录
const handleLogout = async () => {
  try {
    await authStore.logout()
    router.push('/login')
  } catch (error) {
    console.error('退出登录失败:', error)
  }
}

// 格式化时间
const formatTime = (time: string) => {
  return dayjs(time).fromNow()
}

// 格式化日期
const formatDate = (date: string) => {
  return dayjs(date).format('YYYY-MM-DD')
}

  // 初始化
onMounted(() => {
  loadInfoList()
  // 加载信息源 - 使用默认数据
  infoSources.value = [
    { id: 1, name: '赛氪网', icon: '/icons/saikr.png', category: 'competition' },
    { id: 2, name: '我爱竞赛网', icon: '/icons/52jingsai.png', category: 'competition' },
    { id: 3, name: '牛客网招聘', icon: '/icons/nowcoder.png', category: 'recruitment' },
  ]
  // 加载热门标签 - 使用默认数据
  hotTags.value = [
    { name: '竞赛', count: 123, type: 'danger' },
    { name: '招聘', count: 89, type: 'success' },
    { name: '实习', count: 67, type: 'warning' },
    { name: '通知', count: 45, type: 'info' },
    { name: '讲座', count: 32, type: 'primary' },
  ]
  tags.value = hotTags.value.map(tag => tag.name)
  // 加载推荐信息 - 使用空列表
  recommendList.value = []
})
</script>

<style scoped lang="scss">
.home-container {
  min-height: 100vh;
  background-color: #f5f7fa;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background-color: #fff;
  border-bottom: 1px solid #e4e7ed;
  padding: 0 24px;

  .header-left {
    display: flex;
    align-items: center;

    .logo {
      margin-right: 40px;
      font-size: 20px;
      color: #409eff;
    }
  }

  .header-right {
    display: flex;
    align-items: center;
    gap: 20px;

    .search-input {
      width: 300px;
    }

    .user-info {
      display: flex;
      align-items: center;
      gap: 8px;
      cursor: pointer;

      .username {
        font-size: 14px;
      }
    }
  }
}

.main-content {
  display: flex;
  max-width: 1400px;
  margin: 0 auto;
  padding: 20px;
  gap: 20px;
}

.filter-bar {
  flex: 1;
  background-color: #fff;
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 20px;

  .filter-actions {
    display: flex;
    gap: 10px;
    margin-top: 15px;
    flex-wrap: wrap;
  }
}

.info-list {
  flex: 3;

  .info-cards {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
    gap: 20px;
  }

  .info-card {
    cursor: pointer;
    transition: transform 0.2s, box-shadow 0.2s;

    &:hover {
      transform: translateY(-4px);
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
    }

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;

      .info-source {
        display: flex;
        align-items: center;
        gap: 8px;

        .source-name {
          font-size: 14px;
          color: #666;
        }

        .tag {
          margin-left: 4px;
        }
      }

      .card-actions {
        display: flex;
        gap: 4px;
      }
    }

    .card-content {
      .info-title {
        margin: 0 0 12px 0;
        font-size: 16px;
        line-height: 1.4;
        color: #333;
        display: -webkit-box;
        -webkit-line-clamp: 2;
        -webkit-box-orient: vertical;
        overflow: hidden;
      }

      .info-summary {
        margin: 0 0 16px 0;
        font-size: 14px;
        color: #666;
        line-height: 1.5;
        display: -webkit-box;
        -webkit-line-clamp: 3;
        -webkit-box-orient: vertical;
        overflow: hidden;
      }

      .card-footer {
        .info-meta {
          display: flex;
          gap: 16px;
          font-size: 12px;
          color: #999;

          span {
            display: flex;
            align-items: center;
            gap: 4px;
          }
        }
      }
    }
  }

  .loading {
    text-align: center;
    padding: 40px;
    color: #999;

    .loading-icon {
      animation: rotate 1s linear infinite;
      margin-right: 8px;
    }
  }

  .load-more {
    text-align: center;
    padding: 20px;
  }
}

.sidebar {
  flex: 1;
  min-width: 300px;

  .sidebar-card {
    margin-bottom: 20px;

    .sidebar-header {
      font-weight: bold;
      color: #333;
    }

    .tag-cloud {
      display: flex;
      flex-wrap: wrap;
      gap: 8px;

      .tag-item {
        cursor: pointer;
        transition: transform 0.2s;

        &:hover {
          transform: scale(1.05);
        }
      }
    }

    .recommend-list {
      .recommend-item {
        padding: 12px 0;
        border-bottom: 1px solid #f0f0f0;
        cursor: pointer;

        &:last-child {
          border-bottom: none;
        }

        &:hover {
          background-color: #f5f7fa;
        }

        .recommend-title {
          margin: 0 0 8px 0;
          font-size: 14px;
          line-height: 1.4;
          color: #333;
          display: -webkit-box;
          -webkit-line-clamp: 2;
          -webkit-box-orient: vertical;
          overflow: hidden;
        }

        .recommend-meta {
          display: flex;
          justify-content: space-between;
          font-size: 12px;
          color: #999;
          
          .source {
            color: #409eff;
          }
          
          .time {
            color: #666;
          }
        }
      }
    }
  }
}

@keyframes rotate {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}
</style>
