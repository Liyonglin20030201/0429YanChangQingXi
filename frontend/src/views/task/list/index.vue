<template>
  <div class="task-container">
    <el-card class="search-container">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="任务名称">
          <el-input v-model="queryParams.taskName" placeholder="请输入任务名称" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable style="width: 150px">
            <el-option label="待分配" :value="0" />
            <el-option label="待执行" :value="1" />
            <el-option label="执行中" :value="2" />
            <el-option label="已完成" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">搜索</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-container">
      <template #header>
        <div class="card-header">
          <span>任务列表</span>
          <el-button type="primary" @click="handleAdd">新增临时任务</el-button>
        </div>
      </template>

      <el-table :data="tableData" stripe v-loading="loading">
        <el-table-column prop="taskCode" label="任务编码" width="120" />
        <el-table-column prop="taskName" label="任务名称" width="200" />
        <el-table-column prop="deviceName" label="设备名称" width="150" />
        <el-table-column prop="priority" label="优先级" width="80">
          <template #default="{ row }">
            <el-tag :type="getPriorityType(row.priority)">{{ getPriorityText(row.priority) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="executorName" label="执行人" width="100" />
        <el-table-column prop="progress" label="进度" width="120">
          <template #default="{ row }">
            <el-progress :percentage="row.progress || 0" :status="row.progress === 100 ? 'success' : ''" />
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link v-if="row.status === 0" @click="handleAssign(row)">派发</el-button>
            <el-button type="success" link v-if="row.status === 1" @click="handleStart(row)">开始</el-button>
            <el-button type="warning" link v-if="row.status === 2" @click="handleProgress(row)">更新进度</el-button>
            <el-button type="primary" link @click="handleEdit(row)">查看</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :page-sizes="[10, 20, 50]"
          :total="total"
          layout="total, sizes, prev, pager, next"
          @size-change="getList"
          @current-change="getList"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  taskName: '',
  status: null
})

const getPriorityType = (priority) => {
  const map = { 1: 'danger', 2: 'warning', 3: 'info' }
  return map[priority] || 'info'
}

const getPriorityText = (priority) => {
  const map = { 1: '高', 2: '中', 3: '低' }
  return map[priority] || '未知'
}

const getStatusType = (status) => {
  const map = { 0: 'info', 1: 'warning', 2: 'primary', 3: 'success' }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = { 0: '待分配', 1: '待执行', 2: '执行中', 3: '已完成' }
  return map[status] || '未知'
}

const getList = async () => {
  loading.value = true
  try {
    const res = await request.get('/task/page', { params: queryParams })
    tableData.value = res.data.records
    total.value = res.data.total
  } catch (error) {
    console.error('获取任务列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleQuery = () => {
  queryParams.pageNum = 1
  getList()
}

const resetQuery = () => {
  queryParams.taskName = ''
  queryParams.status = null
  handleQuery()
}

const handleAdd = () => {
  ElMessage.info('请在完整版本中查看新增功能')
}

const handleEdit = (row) => {
  ElMessage.info('请在完整版本中查看详情功能')
}

const handleAssign = (row) => {
  ElMessage.info('请在完整版本中查看派发功能')
}

const handleStart = (row) => {
  ElMessage.info('请在完整版本中查看开始功能')
}

const handleProgress = (row) => {
  ElMessage.info('请在完整版本中查看进度更新功能')
}

onMounted(() => {
  getList()
})
</script>

<style lang="scss" scoped>
.task-container {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}
</style>
