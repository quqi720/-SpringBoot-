<template>
  <div class="not-found">
    <div class="content">
      <div class="error-code">404</div>
      <div class="error-title">页面未找到</div>
      <div class="error-description">
        抱歉，您访问的页面不存在或已被移除。
      </div>
      <div class="actions">
        <el-button type="primary" @click="goHome">返回首页</el-button>
        <el-button @click="goBack">返回上一页</el-button>
      </div>
      <div class="suggestions">
        <p>您可以尝试：</p>
        <ul>
          <li>检查网址是否正确</li>
          <li>使用搜索功能查找内容</li>
          <li>联系管理员获取帮助</li>
        </ul>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'

const router = useRouter()

const goHome = () => {
  router.push('/')
}

const goBack = () => {
  router.back()
}
</script>

<style scoped lang="scss">
.not-found {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;
  
  .content {
    text-align: center;
    background-color: rgba(255, 255, 255, 0.95);
    padding: 60px 40px;
    border-radius: 20px;
    box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
    max-width: 600px;
    width: 100%;
    
    .error-code {
      font-size: 120px;
      font-weight: bold;
      color: #f56c6c;
      line-height: 1;
      margin-bottom: 20px;
      text-shadow: 3px 3px 0 rgba(0, 0, 0, 0.1);
    }
    
    .error-title {
      font-size: 32px;
      font-weight: 600;
      color: #303133;
      margin-bottom: 16px;
    }
    
    .error-description {
      font-size: 18px;
      color: #606266;
      margin-bottom: 40px;
      line-height: 1.6;
    }
    
    .actions {
      display: flex;
      justify-content: center;
      gap: 20px;
      margin-bottom: 40px;
      
      .el-button {
        min-width: 120px;
        padding: 12px 24px;
        font-size: 16px;
      }
    }
    
    .suggestions {
      text-align: left;
      background-color: #f5f7fa;
      padding: 20px;
      border-radius: 8px;
      border-left: 4px solid #409eff;
      
      p {
        font-weight: 500;
        color: #303133;
        margin-bottom: 10px;
      }
      
      ul {
        list-style-type: none;
        padding: 0;
        margin: 0;
        
        li {
          color: #606266;
          padding: 6px 0;
          padding-left: 20px;
          position: relative;
          
          &::before {
            content: "•";
            color: #409eff;
            font-size: 20px;
            position: absolute;
            left: 0;
            top: 4px;
          }
        }
      }
    }
  }
}

@media (max-width: 768px) {
  .not-found {
    .content {
      padding: 40px 20px;
      
      .error-code {
        font-size: 80px;
      }
      
      .error-title {
        font-size: 24px;
      }
      
      .error-description {
        font-size: 16px;
      }
      
      .actions {
        flex-direction: column;
        align-items: center;
        
        .el-button {
          width: 100%;
          max-width: 200px;
        }
      }
    }
  }
}
</style>
