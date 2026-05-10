<template>
  <div class="operation-log-container">
    <!-- 顶部导航 -->
    <header class="header">
      <div class="header-content">
        <div class="header-left">
          <el-button icon="el-icon-arrow-left" @click="goBack">返回</el-button>
          <h2 class="page-title">操作审计日志</h2>
        </div>
        <div class="user-section">
          <el-avatar :size="36" class="avatar">
            {{ userInfo.nickname ? userInfo.nickname.charAt(0) : 'U' }}
          </el-avatar>
          <span class="username">{{ userInfo.nickname || userInfo.username }}</span>
        </div>
      </div>
    </header>

    <!-- 主要内容 -->
    <main class="main-content">
      <!-- 筛选区域 -->
      <div class="filter-card">
        <el-form :inline="true" :model="queryForm" class="filter-form">
          <el-form-item label="操作类型">
            <el-select
              v-model="queryForm.operationType"
              placeholder="请选择操作类型"
              clearable
              style="width: 180px"
            >
              <el-option
                v-for="(label, key) in operationTypes"
                :key="key"
                :label="label"
                :value="key"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="开始时间">
            <el-date-picker
              v-model="startDateTime"
              type="datetime"
              placeholder="选择开始时间"
              value-format="yyyy-MM-dd HH:mm:ss"
              style="width: 200px"
            />
          </el-form-item>
          <el-form-item label="结束时间">
            <el-date-picker
              v-model="endDateTime"
              type="datetime"
              placeholder="选择结束时间"
              value-format="yyyy-MM-dd HH:mm:ss"
              style="width: 200px"
            />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch" :loading="loading">
              <i class="el-icon-search"></i>查询
            </el-button>
            <el-button @click="handleReset">
              <i class="el-icon-refresh"></i>重置
            </el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 日志列表卡片 -->
      <div class="logs-card">
        <div class="card-header">
          <h3 class="card-title">
            <i class="el-icon-document"></i>
            日志列表
          </h3>
          <span class="total-count">共 {{ pagination.total }} 条记录</span>
        </div>

        <!-- 日志表格 -->
        <el-table
          v-loading="loading"
          :data="logs"
          stripe
          style="width: 100%"
        >
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="operatorName" label="操作人" width="120" />
          <el-table-column prop="targetUsername" label="被操作账号" width="130" />
          <el-table-column prop="operationTypeDesc" label="操作类型" width="130">
            <template slot-scope="{ row }">
              <el-tag :type="getOperationTypeTag(row.operationType)" size="small">
                {{ row.operationTypeDesc }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="operationDetail" label="操作详情" min-width="250" show-overflow-tooltip />
          <el-table-column prop="oldValue" label="变更前值" width="100">
            <template slot-scope="{ row }">
              <span class="old-value">{{ formatValue(row.operationType, row.oldValue) }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="newValue" label="变更后值" width="100">
            <template slot-scope="{ row }">
              <span class="new-value">{{ formatValue(row.operationType, row.newValue) }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="ip" label="IP地址" width="130" />
          <el-table-column prop="createTime" label="操作时间" width="170">
            <template slot-scope="{ row }">
              {{ formatTime(row.createTime) }}
            </template>
          </el-table-column>
        </el-table>

        <!-- 分页 -->
        <div class="pagination-wrapper">
          <el-pagination
            background
            layout="total, sizes, prev, pager, next, jumper"
            :total="pagination.total"
            :page-size="pagination.pageSize"
            :page-sizes="[10, 20, 50, 100]"
            :current-page="pagination.pageNum"
            @size-change="handleSizeChange"
            @current-change="handlePageChange"
          />
        </div>
      </div>
    </main>
  </div>
</template>

<script>
import { getOperationLogs, getOperationTypes } from '@/api/user'

export default {
  name: 'OperationLog',
  data() {
    return {
      userInfo: {},
      logs: [],
      loading: false,
      operationTypes: {},
      queryForm: {
        operationType: ''
      },
      startDateTime: '',
      endDateTime: '',
      pagination: {
        pageNum: 1,
        pageSize: 10,
        total: 0
      }
    }
  },
  created() {
    this.loadUserInfo()
    this.loadOperationTypes()
    this.loadLogs()
  },
  methods: {
    loadUserInfo() {
      const userInfoStr = localStorage.getItem('userInfo')
      if (userInfoStr) {
        this.userInfo = JSON.parse(userInfoStr)
      }
    },

    async loadOperationTypes() {
      try {
        const res = await getOperationTypes()
        this.operationTypes = res.data
      } catch (error) {
        console.error('加载操作类型失败:', error)
      }
    },

    async loadLogs() {
      this.loading = true
      try {
        const params = {
          operationType: this.queryForm.operationType || undefined,
          startTime: this.startDateTime || undefined,
          endTime: this.endDateTime || undefined,
          pageNum: this.pagination.pageNum,
          pageSize: this.pagination.pageSize
        }
        const res = await getOperationLogs(params)
        this.logs = res.data.list
        this.pagination.total = res.data.total
        this.pagination.pageSize = res.data.pageSize
        this.pagination.pageNum = res.data.pageNum
      } catch (error) {
        console.error('加载操作日志失败:', error)
      } finally {
        this.loading = false
      }
    },

    handleSearch() {
      this.pagination.pageNum = 1
      this.loadLogs()
    },

    handleReset() {
      this.queryForm.operationType = ''
      this.startDateTime = ''
      this.endDateTime = ''
      this.pagination.pageNum = 1
      this.loadLogs()
    },

    handleSizeChange(val) {
      this.pagination.pageSize = val
      this.pagination.pageNum = 1
      this.loadLogs()
    },

    handlePageChange(val) {
      this.pagination.pageNum = val
      this.loadLogs()
    },

    formatTime(time) {
      if (!time) return '-'
      return new Date(time).toLocaleString('zh-CN')
    },

    formatValue(operationType, value) {
      if (!value && value !== 0) return '-'
      if (operationType === 'UPDATE_STATUS') {
        return value === '1' || value === 1 ? '启用' : '禁用'
      }
      if (operationType === 'UPDATE_ROLE') {
        return value === 'admin' ? '管理员' : '普通用户'
      }
      return value
    },

    getOperationTypeTag(type) {
      if (type === 'UPDATE_ROLE') return 'warning'
      if (type === 'UPDATE_STATUS') return 'danger'
      return 'info'
    },

    goBack() {
      this.$router.push('/home')
    }
  }
}
</script>

<style scoped>
.operation-log-container {
  min-height: 100vh;
  background: #f5f7fa;
}

.header {
  background: #fff;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-content {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 24px;
  height: 64px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.page-title {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin: 0;
}

.user-section {
  display: flex;
  align-items: center;
  gap: 10px;
}

.avatar {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  font-weight: 500;
}

.username {
  font-size: 14px;
  color: #333;
}

.main-content {
  max-width: 1400px;
  margin: 0 auto;
  padding: 24px;
}

.filter-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px 24px;
  margin-bottom: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
}

.filter-form {
  margin-bottom: 0;
}

.logs-card {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 8px;
}

.card-title i {
  color: #667eea;
}

.total-count {
  font-size: 14px;
  color: #666;
}

.old-value {
  color: #f56c6c;
  text-decoration: line-through;
}

.new-value {
  color: #67c23a;
  font-weight: 500;
}

.pagination-wrapper {
  margin-top: 24px;
  display: flex;
  justify-content: flex-end;
}

/* 表格样式优化 */
.logs-card >>> .el-table th {
  background: #fafafa;
  font-weight: 600;
  color: #333;
}

.logs-card >>> .el-table td {
  padding: 12px 0;
}

@media (max-width: 768px) {
  .header-content {
    padding: 0 16px;
  }

  .main-content {
    padding: 16px;
  }

  .filter-card,
  .logs-card {
    padding: 16px;
  }

  .filter-form >>> .el-form-item {
    margin-right: 0;
    margin-bottom: 12px;
    width: 100%;
  }
}
</style>
