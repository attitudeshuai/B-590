<template>
  <div class="operation-logs-container">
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
      <el-alert
        v-if="!isAdmin"
        title="您当前为普通用户，无权限查看操作审计日志"
        type="warning"
        show-icon
        :closable="false"
        class="permission-alert"
      />

      <div v-if="isAdmin" class="logs-card">
        <div class="filter-section">
          <el-form :inline="true" :model="filterForm" class="filter-form">
            <el-form-item label="操作类型">
              <el-select v-model="filterForm.operationType" placeholder="全部" clearable style="width: 150px">
                <el-option label="修改角色" value="UPDATE_ROLE" />
                <el-option label="修改状态" value="UPDATE_STATUS" />
              </el-select>
            </el-form-item>
            <el-form-item label="开始时间">
              <el-date-picker
                v-model="filterForm.startTime"
                type="datetime"
                placeholder="选择开始时间"
                style="width: 180px"
                value-format="yyyy-MM-dd HH:mm:ss"
              />
            </el-form-item>
            <el-form-item label="结束时间">
              <el-date-picker
                v-model="filterForm.endTime"
                type="datetime"
                placeholder="选择结束时间"
                style="width: 180px"
                value-format="yyyy-MM-dd HH:mm:ss"
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSearch">
                <i class="el-icon-search"></i>
                查询
              </el-button>
              <el-button @click="handleReset">
                <i class="el-icon-refresh"></i>
                重置
              </el-button>
            </el-form-item>
          </el-form>
        </div>

        <el-table
          v-loading="loading"
          :data="logList"
          stripe
          style="width: 100%"
        >
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="operatorUsername" label="操作人" width="120" />
          <el-table-column prop="targetUsername" label="被操作账号" width="140" />
          <el-table-column prop="operationType" label="动作类型" width="120">
            <template slot-scope="{ row }">
              <el-tag :type="getOperationTypeColor(row.operationType)" size="small">
                {{ getOperationTypeName(row.operationType) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="变更详情" min-width="200">
            <template slot-scope="{ row }">
              <span v-if="row.oldValue !== null && row.newValue !== null">
                <span class="old-value">{{ formatValue(row.operationType, row.oldValue) }}</span>
                <i class="el-icon-arrow-right arrow-icon"></i>
                <span class="new-value">{{ formatValue(row.operationType, row.newValue) }}</span>
              </span>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column prop="ipAddress" label="IP地址" width="140" />
          <el-table-column prop="createTime" label="操作时间" width="180">
            <template slot-scope="{ row }">
              {{ formatTime(row.createTime) }}
            </template>
          </el-table-column>
        </el-table>

        <div class="pagination-wrapper">
          <el-pagination
            background
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
            :current-page="pagination.pageNum"
            :page-sizes="[10, 20, 50, 100]"
            :page-size="pagination.pageSize"
            layout="total, sizes, prev, pager, next, jumper"
            :total="pagination.total"
          >
          </el-pagination>
        </div>
      </div>
    </main>
  </div>
</template>

<script>
import { getOperationLogs } from '@/api/user'

export default {
  name: 'OperationLogs',
  data() {
    return {
      userInfo: {},
      logList: [],
      loading: false,
      filterForm: {
        operationType: '',
        startTime: '',
        endTime: ''
      },
      pagination: {
        pageNum: 1,
        pageSize: 10,
        total: 0
      }
    }
  },
  computed: {
    isAdmin() {
      return this.userInfo.role === 'admin'
    }
  },
  created() {
    this.loadUserInfo()
    if (this.isAdmin) {
      this.loadLogs()
    }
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
          pageNum: this.pagination.pageNum,
          pageSize: this.pagination.pageSize
        }
        if (this.filterForm.operationType) {
          params.operationType = this.filterForm.operationType
        }
        if (this.filterForm.startTime) {
          params.startTime = this.filterForm.startTime
        }
        if (this.filterForm.endTime) {
          params.endTime = this.filterForm.endTime
        }

        const res = await getOperationLogs(params)
        this.logList = res.data.list
        this.pagination.total = res.data.total
      } catch (error) {
        console.error('加载操作日志失败:', error)
        this.$message.error('加载操作日志失败')
      } finally {
        this.loading = false
      }
    },

    handleSearch() {
      this.pagination.pageNum = 1
      this.loadLogs()
    },

    handleReset() {
      this.filterForm = {
        operationType: '',
        startTime: '',
        endTime: ''
      }
      this.pagination.pageNum = 1
      this.loadLogs()
    },

    handleSizeChange(size) {
      this.pagination.pageSize = size
      this.loadLogs()
    },

    handleCurrentChange(page) {
      this.pagination.pageNum = page
      this.loadLogs()
    },

    getOperationTypeName(type) {
      const typeMap = {
        'UPDATE_ROLE': '修改角色',
        'UPDATE_STATUS': '修改状态'
      }
      return typeMap[type] || type
    },

    getOperationTypeColor(type) {
      const colorMap = {
        'UPDATE_ROLE': 'warning',
        'UPDATE_STATUS': 'danger'
      }
      return colorMap[type] || 'info'
    },

    formatValue(type, value) {
      if (type === 'UPDATE_STATUS') {
        return value === '1' ? '启用' : value === '0' ? '禁用' : value
      }
      if (type === 'UPDATE_ROLE') {
        return value === 'admin' ? '管理员' : value === 'user' ? '普通用户' : value
      }
      return value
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
.operation-logs-container {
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

.permission-alert {
  margin-bottom: 24px;
}

.logs-card {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
}

.filter-section {
  margin-bottom: 20px;
  padding-bottom: 20px;
  border-bottom: 1px solid #eee;
}

.filter-form {
  margin: 0;
}

.old-value {
  color: #f56c6c;
  text-decoration: line-through;
}

.new-value {
  color: #67c23a;
  font-weight: 500;
}

.arrow-icon {
  margin: 0 8px;
  color: #909399;
}

.pagination-wrapper {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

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

  .logs-card {
    padding: 16px;
  }
}
</style>
