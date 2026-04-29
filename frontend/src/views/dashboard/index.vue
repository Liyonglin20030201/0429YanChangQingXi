<template>
  <div class="dashboard-container">
    <el-row :gutter="20">
      <el-col :span="6" v-for="card in statCards" :key="card.title">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-icon" :style="{ background: card.color }">
            <el-icon :size="30"><component :is="card.icon" /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ card.value }}</div>
            <div class="stat-label">{{ card.title }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <span>设备状态分布</span>
          </template>
          <div ref="deviceChartRef" style="height: 300px"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <span>任务完成趋势</span>
          </template>
          <div ref="taskChartRef" style="height: 300px"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="16">
        <el-card shadow="hover">
          <template #header>
            <span>待处理任务</span>
          </template>
          <el-table :data="pendingTasks" stripe style="width: 100%">
            <el-table-column prop="taskName" label="任务名称" />
            <el-table-column prop="deviceName" label="设备名称" />
            <el-table-column prop="executorName" label="执行人" />
            <el-table-column prop="plannedStartTime" label="计划开始时间">
              <template #default="{ row }">
                {{ formatDate(row.plannedStartTime) }}
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <template #header>
            <span>库存预警</span>
          </template>
          <el-table :data="lowStockItems" stripe style="width: 100%">
            <el-table-column prop="itemName" label="物品名称" />
            <el-table-column prop="currentQuantity" label="当前库存">
              <template #default="{ row }">
                <span style="color: #f56c6c; font-weight: bold">{{ row.currentQuantity }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="minQuantity" label="预警值" />
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue'
import * as echarts from 'echarts'
import request from '@/utils/request'

const deviceChartRef = ref(null)
const taskChartRef = ref(null)

const statCards = reactive([
  { title: '设备总数', value: 0, icon: 'Monitor', color: '#409EFF' },
  { title: '运行中', value: 0, icon: 'CircleCheck', color: '#67C23A' },
  { title: '待清洗', value: 0, icon: 'Warning', color: '#E6A23C' },
  { title: '待处理任务', value: 0, icon: 'List', color: '#F56C6C' }
])

const pendingTasks = ref([
  { taskName: '卷烟机A1定期清洗', deviceName: '高速卷烟机A1', executorName: '清洗人员', plannedStartTime: '2026-04-30 08:00:00', status: 1 },
  { taskName: '包装机B1深度清洗', deviceName: '包装机B1', executorName: '清洗人员', plannedStartTime: '2026-05-01 09:00:00', status: 0 }
])

const lowStockItems = ref([
  { itemName: '防护手套', currentQuantity: 5, minQuantity: 20 },
  { itemName: '季铵盐消毒液', currentQuantity: 5, minQuantity: 8 }
])

const formatDate = (date) => {
  if (!date) return '-'
  return date
}

const getStatusType = (status) => {
  const map = { 0: 'info', 1: 'warning', 2: 'primary', 3: 'success' }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = { 0: '待分配', 1: '待执行', 2: '执行中', 3: '已完成' }
  return map[status] || '未知'
}

const initDeviceChart = () => {
  const chart = echarts.init(deviceChartRef.value)
  chart.setOption({
    tooltip: { trigger: 'item' },
    legend: { bottom: '5%', left: 'center' },
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      avoidLabelOverlap: false,
      itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
      label: { show: false },
      emphasis: { label: { show: true, fontSize: 16, fontWeight: 'bold' } },
      data: [
        { value: 4, name: '运行中', itemStyle: { color: '#67C23A' } },
        { value: 1, name: '维护中', itemStyle: { color: '#409EFF' } },
        { value: 1, name: '待清洗', itemStyle: { color: '#E6A23C' } }
      ]
    }]
  })
}

const initTaskChart = () => {
  const chart = echarts.init(taskChartRef.value)
  chart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['已完成', '待完成'] },
    xAxis: { type: 'category', data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'] },
    yAxis: { type: 'value' },
    series: [
      { name: '已完成', type: 'bar', data: [5, 7, 6, 8, 4, 3, 2], itemStyle: { color: '#67C23A' } },
      { name: '待完成', type: 'bar', data: [2, 1, 3, 0, 4, 2, 1], itemStyle: { color: '#E6A23C' } }
    ]
  })
}

const loadStatistics = async () => {
  try {
    const deviceRes = await request.get('/device/info/statistics')
    if (deviceRes.data && deviceRes.data.length >= 4) {
      statCards[0].value = deviceRes.data[0]
      statCards[1].value = deviceRes.data[1]
      statCards[2].value = deviceRes.data[3]
    }
    
    const taskRes = await request.get('/task/statistics')
    if (taskRes.data && taskRes.data.length >= 4) {
      statCards[3].value = taskRes.data[1]
    }
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

onMounted(() => {
  initDeviceChart()
  initTaskChart()
  loadStatistics()
})
</script>

<style lang="scss" scoped>
.dashboard-container {
  .stat-card {
    display: flex;
    align-items: center;
    padding: 20px;
    
    .stat-icon {
      width: 60px;
      height: 60px;
      border-radius: 10px;
      display: flex;
      align-items: center;
      justify-content: center;
      color: #fff;
    }
    
    .stat-info {
      margin-left: 20px;
      
      .stat-value {
        font-size: 28px;
        font-weight: bold;
        color: #333;
      }
      
      .stat-label {
        font-size: 14px;
        color: #999;
        margin-top: 5px;
      }
    }
  }
}
</style>
