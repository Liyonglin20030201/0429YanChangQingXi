<template>
  <div class="plan-container">
    <el-card class="search-container">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="计划名称">
          <el-input v-model="queryParams.planName" placeholder="请输入计划名称" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable style="width: 150px">
            <el-option label="禁用" :value="0" />
            <el-option label="启用" :value="1" />
            <el-option label="暂停" :value="2" />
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
          <span>清洗计划列表</span>
          <el-button type="primary" @click="handleAdd">新增计划</el-button>
        </div>
      </template>

      <el-table :data="tableData" stripe v-loading="loading">
        <el-table-column prop="planCode" label="计划编码" width="120" />
        <el-table-column prop="planName" label="计划名称" width="200" />
        <el-table-column prop="deviceName" label="设备名称" width="150" />
        <el-table-column prop="cleaningType" label="清洗类型" width="120">
          <template #default="{ row }">
            {{ getCleaningTypeText(row.cleaningType) }}
          </template>
        </el-table-column>
        <el-table-column prop="cleaningCycle" label="清洗周期(天)" width="120" />
        <el-table-column prop="executorName" label="执行人" width="100" />
        <el-table-column prop="nextExecutionDate" label="下次执行日期" width="150" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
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
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  planName: '',
  status: null
})

const getCleaningTypeText = (type) => {
  const map = { 1: '日常清洗', 2: '定期清洗', 3: '深度清洗' }
  return map[type] || '未知'
}

const getStatusType = (status) => {
  const map = { 0: 'info', 1: 'success', 2: 'warning' }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = { 0: '禁用', 1: '启用', 2: '暂停' }
  return map[status] || '未知'
}

const getList = async () => {
  loading.value = true
  try {
    const res = await request.get('/plan/page', { params: queryParams })
    tableData.value = res.data.records
    total.value = res.data.total
  } catch (error) {
    console.error('获取计划列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleQuery = () => {
  queryParams.pageNum = 1
  getList()
}

const resetQuery = () => {
  queryParams.planName = ''
  queryParams.status = null
  handleQuery()
}

const handleAdd = () => {
  ElMessage.info('请在完整版本中查看新增功能')
}

const handleEdit = (row) => {
  ElMessage.info('请在完整版本中查看编辑功能')
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该计划吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await request.delete(`/plan/${row.id}`)
    ElMessage.success('删除成功')
    getList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

onMounted(() => {
  getList()
})
</script>

<style lang="scss" scoped>
.plan-container {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}
</style>
