<template>
  <div class="audit-log-container">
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

    <main class="main-content">
      <div class="filter-card">
        <div class="card-header">
          <h3 class="card-title">
            <i class="el-icon-search"></i>
            筛选条件
          </h3>
          <div class="filter-actions">
            <el-button size="small" @click="resetFilters">重置</el-button>
            <el-button type="primary" size="small" @click="search">查询</el-button>
          </div>
        </div>
        <div class="filter-form">
          <div class="filter-item">
            <span class="filter-label">操作类型</span>
            <el-select v-model="filters.actionType" placeholder="全部" clearable size="small" style="width: 180px">
              <el-option label="修改角色" value="UPDATE_ROLE" />
              <el-option label="修改状态" value="UPDATE_STATUS" />
            </el-select>
          </div>
          <div class="filter-item">
            <span class="filter-label">开始时间</span>
            <el-date-picker
              v-model="filters.startTime"
              type="datetime"
              placeholder="选择开始时间"
              size="small"
              style="width: 200px"
              value-format="yyyy-MM-dd HH:mm:ss"
            />
          </div>
          <div class="filter-item">
            <span class="filter-label">结束时间</span>
            <el-date-picker
              v-model="filters.endTime"
              type="datetime"
              placeholder="选择结束时间"
              size="small"
              style="width: 200px"
              value-format="yyyy-MM-dd HH:mm:ss"
            />
          </div>
        </div>
      </div>

      <div class="log-card">
        <div class="card-header">
          <h3 class="card-title">
            <i class="el-icon-document"></i>
            审计日志
          </h3>
          <span class="total-count">共 {{ total }} 条记录</span>
        </div>

        <el-table
          v-loading="loading"
          :data="logs"
          stripe
          style="width: 100%"
        >
          <el-table-column prop="id" label="ID" width="70" />
          <el-table-column prop="operatorName" label="操作人" width="120">
            <template slot-scope="{ row }">
              <span class="operator-name">{{ row.operatorName }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="targetUsername" label="被操作账号" width="120">
            <template slot-scope="{ row }">
              {{ row.targetUsername || '-' }}
            </template>
          </el-table-column>
          <el-table-column prop="actionType" label="操作类型" width="120">
            <template slot-scope="{ row }">
              <el-tag :type="getActionTagType(row.actionType)" size="small">
                {{ getActionLabel(row.actionType) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="detail" label="操作详情" min-width="200">
            <template slot-scope="{ row }">
              {{ row.detail || '-' }}
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="操作时间" width="170">
            <template slot-scope="{ row }">
              {{ formatTime(row.createTime) }}
            </template>
          </el-table-column>
        </el-table>

        <div class="pagination-wrapper" v-if="total > 0">
          <el-pagination
            background
            layout="prev, pager, next, jumper"
            :total="total"
            :page-size="pageSize"
            :current-page.sync="currentPage"
            @current-change="handlePageChange"
          />
        </div>
      </div>
    </main>
  </div>
</template>

<script>
import { getAuditLogs } from '@/api/audit'

export default {
  name: 'AuditLog',
  data() {
    return {
      userInfo: {},
      loading: false,
      logs: [],
      total: 0,
      currentPage: 1,
      pageSize: 10,
      filters: {
        actionType: '',
        startTime: null,
        endTime: null
      }
    }
  },
  created() {
    this.loadUserInfo()
    this.loadLogs()
  },
  methods: {
    loadUserInfo() {
      const userInfoStr = localStorage.getItem('userInfo')
      if (userInfoStr) {
        this.userInfo = JSON.parse(userInfoStr)
      }
    },

    async loadLogs() {
      this.loading = true
      try {
        const params = {
          page: this.currentPage,
          size: this.pageSize
        }
        if (this.filters.actionType) {
          params.actionType = this.filters.actionType
        }
        if (this.filters.startTime) {
          params.startTime = this.filters.startTime
        }
        if (this.filters.endTime) {
          params.endTime = this.filters.endTime
        }

        const res = await getAuditLogs(params)
        const data = res.data
        this.logs = data.content
        this.total = data.totalElements
        this.pageSize = data.pageSize
      } catch (error) {
        console.error('加载审计日志失败:', error)
      } finally {
        this.loading = false
      }
    },

    search() {
      this.currentPage = 1
      this.loadLogs()
    },

    resetFilters() {
      this.filters = {
        actionType: '',
        startTime: null,
        endTime: null
      }
      this.currentPage = 1
      this.loadLogs()
    },

    handlePageChange(page) {
      this.currentPage = page
      this.loadLogs()
    },

    getActionLabel(actionType) {
      const map = {
        UPDATE_ROLE: '修改角色',
        UPDATE_STATUS: '修改状态'
      }
      return map[actionType] || actionType
    },

    getActionTagType(actionType) {
      const map = {
        UPDATE_ROLE: 'warning',
        UPDATE_STATUS: 'danger'
      }
      return map[actionType] || 'info'
    },

    formatTime(time) {
      if (!time) return '-'
      return new Date(time).toLocaleString('zh-CN')
    },

    goBack() {
      this.$router.push('/home')
    }
  }
}
</script>

<style scoped>
.audit-log-container {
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
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
  margin-bottom: 24px;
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

.filter-form {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
  align-items: center;
}

.filter-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.filter-label {
  font-size: 14px;
  color: #666;
  white-space: nowrap;
}

.filter-actions {
  display: flex;
  gap: 8px;
}

.log-card {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
}

.total-count {
  font-size: 13px;
  color: #999;
}

.operator-name {
  color: #667eea;
  font-weight: 500;
}

.pagination-wrapper {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.log-card >>> .el-table th {
  background: #fafafa;
  font-weight: 600;
  color: #333;
}

.log-card >>> .el-table td {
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
  .log-card {
    padding: 16px;
  }

  .filter-form {
    flex-direction: column;
    gap: 12px;
  }

  .filter-item {
    width: 100%;
  }

  .filter-item .el-select,
  .filter-item .el-date-editor {
    width: 100% !important;
  }
}
</style>
