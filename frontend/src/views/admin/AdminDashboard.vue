<template>
  <div class="admin-dashboard">
    <el-container>
      <el-header>
        <div class="header-content">
          <h1>管理员仪表板</h1>
          <div class="user-info">
            <el-avatar :size="40" :src="userAvatar" />
            <span class="username">{{ userName }}</span>
            <el-button type="link" @click="logout">退出</el-button>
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
              <el-icon><Crawl /></el-icon>
              <span>爬虫管理</span>
            </el-menu-item>
            <el-menu-item index="system">
              <el-icon><Setting /></el-icon>
              <span>系统设置</span>
            </el-menu-item>
          </el-menu>
        </el-aside>
        
        <el-main>
          <!-- 系统概览 -->
          <div v-if="activeMenu === 'overview'" class="overview">
            <el-row :gutter="20">
              <el-col :span="6">
                <el-card class="stat-card">
                  <div class="stat-content">
                    <el-icon class="stat-icon user-icon"><User /></el-icon>
                    <div class="stat-info">
                      <div class="stat-value">{{ stats.userCount }}</div>
                      <div class="stat-label">总用户数</div>
                      <div class="stat-sub">今日新增: {{ stats.todayNewUsers }}</div>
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
                      <div class="stat-sub">今日新增: {{ stats.todayNewInfo }}</div>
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
                      <div class="stat-sub">待处理: {{ stats.pendingReminders }}</div>
                    </div>
                  </div>
                </el-card>
              </el-col>
            </el-row>
            
            <el-row :gutter="20" class="action-row">
              <el-col :span="24">
                <el-card>
                  <template #header>
                    <span>快速操作</span>
                  </template>
                  <div class="quick-actions">
                    <el-button type="primary" @click="executeCrawlTask">
                      <el-icon><Crawl /></el-icon>
                      手动执行爬虫
                    </el-button>
                    <el-button type="success" @click="activeMenu = 'users'">
                      <el-icon><User /></el-icon>
                      管理用户
                    </el-button>
                    <el-button type="warning" @click="activeMenu = 'info'">
                      <el-icon><Document /></el-icon>
                      管理信息
                    </el-button>
                    <el-button type="info" @click="activeMenu = 'system'">
                      <el-icon><Setting /></el-icon>
                      系统设置
                    </el-button>
                  </div>
                </el-card>
              </el-col>
            </el-row>
          </div>
          
          <!-- 用户管理 -->
          <div v-else-if="activeMenu === 'users'" class="user-management">
            <el-card>
              <template #header>
                <div class="card-header">
                  <span>用户管理</span>
                  <div class="header-actions">
                    <el-input
                      v-model="userSearchForm.keyword"
                      placeholder="搜索用户名/昵称/邮箱"
                      style="width: 200px; margin-right: 10px;"
                      @keyup.enter="loadUsers"
                    />
                    <el-select
                      v-model="userSearchForm.role"
                      placeholder="角色"
                      style="width: 100px; margin-right: 10px;"
                      @change="loadUsers"
                    >
                      <el-option label="全部" :value="undefined" />
                      <el-option label="普通用户" :value="0" />
                      <el-option label="管理员" :value="1" />
                    </el-select>
                    <el-select
                      v-model="userSearchForm.status"
                      placeholder="状态"
                      style="width: 100px; margin-right: 10px;"
                      @change="loadUsers"
                    >
                      <el-option label="全部" :value="undefined" />
                      <el-option label="正常" :value="1" />
                      <el-option label="禁用" :value="0" />
                    </el-select>
                    <el-button type="primary" @click="showAddUserDialog = true">
                      <el-icon><Plus /></el-icon>
                      添加用户
                    </el-button>
                  </div>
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
                  <div class="header-actions">
                    <el-input
                      v-model="infoSearchForm.keyword"
                      placeholder="搜索标题/内容"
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
                <el-table-column prop="source.name" label="来源" width="120" />
                <el-table-column prop="viewCount" label="浏览量" width="80" />
                <el-table-column prop="favoriteCount" label="收藏数" width="80" />
                <el-table-column prop="status" label="状态" width="80">
                  <template #default="scope">
                    <el-tag :type="scope.row.status === 1 ? 'success' : 'info'">
                      {{ scope.row.status === 1 ? '正常' : '隐藏' }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="createdTime" label="创建时间" width="150" />
                <el-table-column label="操作" width="200">
                  <template #default="scope">
                    <el-button size="small" @click="editInfo(scope.row)">编辑</el-button>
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
                <el-table-column prop="category" label="分类" width="100">
                  <template #default="scope">
                    <el-tag>{{ scope.row.category }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="crawlFrequency" label="抓取频率" width="100">
                  <template #default="scope">
                    {{ scope.row.crawlFrequency }}秒
                  </template>
                </el-table-column>
                <el-table-column prop="status" label="状态" width="80">
                  <template #default="scope">
                    <el-switch
                      v-model="scope.row.status"
                      :active-value="1"
                      :inactive-value="0"
                      @change="updateSourceStatus(scope.row)"
                    />
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="200">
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
                  <div class="header-actions">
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
                      <el-icon><Refresh /></el-icon>
                      刷新
                    </el-button>
                  </div>
                </div>
              </template>
              <el-table :data="reminderList" style="width: 100%">
                <el-table-column prop="id" label="ID" width="80" />
                <el-table-column prop="user.username" label="用户" />
                <el-table-column prop="info.title" label="信息标题" show-overflow-tooltip />
                <el-table-column prop="remindTime" label="提醒时间" width="150" />
                <el-table-column prop="status" label="状态" width="100">
                  <template #default="scope">
                    <el-tag :type="getReminderStatusType(scope.row.status)">
                      {{ getReminderStatusText(scope.row.status) }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="sentTime" label="发送时间" width="150" />
                <el-table-column label="操作" width="120">
                  <template #default="scope">
                    <el-button size="small" type="danger" @click="cancelReminder(scope.row)" v-if="scope.row.status === 0">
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
            <el-card>
              <template #header>
                <div class="card-header">
                  <span>爬虫管理</span>
                  <div class="header-actions">
                    <el-button type="primary" @click="executeCrawlTask">
                      <el-icon><Crawl /></el-icon>
                      手动执行爬虫
                    </el-button>
                    <el-button type="success" @click="showCrawlConfigDialog = true">
                      <el-icon><Setting /></el-icon>
                      配置爬虫
                    </el-button>
                  </div>
                </div>
              </template>
              
              <el-row :gutter="20">
                <el-col :span="12">
                  <el-card>
                    <template #header>
                      <span>爬虫配置</span>
                    </template>
                    <div class="crawl-config">
                      <div class="config-item">
                        <span class="config-label">当前配置:</span>
                        <span class="config-value">{{ crawlConfig.cron }}</span>
                      </div>
                      <div class="config-item">
                        <span class="config-label">描述:</span>
                        <span class="config-value">{{ crawlConfig.description }}</span>
                      </div>
                      <div class="config-item">
                        <span class="config-label">下次执行:</span>
                        <span class="config-value">每小时整点</span>
                      </div>
                    </div>
                  </el-card>
                </el-col>
                <el-col :span="12">
                  <el-card>
                    <template #header>
                      <span>最近爬虫日志</span>
                    </template>
                    <el-table :data="crawlLogList" style="width: 100%">
                      <el-table-column prop="sourceName" label="数据源" />
                      <el-table-column prop="startTime" label="开始时间" width="150" />
                      <el-table-column prop="totalCount" label="总数" width="80" />
                      <el-table-column prop="successCount" label="成功" width="80">
                        <template #