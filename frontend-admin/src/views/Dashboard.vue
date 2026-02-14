<template>
  <div class="page-container">
    <div class="page-header">
      <h2>仪表盘</h2>
    </div>

    <!-- Stat Cards -->
    <div class="stat-grid">
      <div
        v-for="(card, index) in statCards"
        :key="card.key"
        class="stat-card"
        :class="`fade-in-up-${index + 1}`"
      >
        <div class="stat-icon" :style="{ background: card.gradient }">
          <el-icon :size="24"><component :is="card.icon" /></el-icon>
        </div>
        <div class="stat-info">
          <span class="stat-label">{{ card.label }}</span>
          <span class="stat-value">{{ statsData[card.key] ?? '-' }}</span>
        </div>
      </div>
    </div>

    <!-- Charts -->
    <div class="chart-grid">
      <div class="chart-card fade-in-up-5">
        <h3 class="chart-title">近 7 天资源趋势</h3>
        <div ref="resourceChartRef" class="chart-container"></div>
      </div>
      <div class="chart-card fade-in-up-6">
        <h3 class="chart-title">近 7 天浏览趋势</h3>
        <div ref="viewChartRef" class="chart-container"></div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onBeforeUnmount, markRaw } from 'vue'
import * as echarts from 'echarts'
import { getDashboardStats, getDashboardTrends } from '@/api'

interface StatsData {
  totalUsers: number
  totalResources: number
  todayViews: number
  totalFavorites: number
  [key: string]: number
}

const statsData = ref<StatsData>({
  totalUsers: 0,
  totalResources: 0,
  todayViews: 0,
  totalFavorites: 0,
})

const statCards = [
  {
    key: 'totalUsers',
    label: '用户总数',
    icon: 'User',
    gradient: 'linear-gradient(135deg, #6366F1, #8B5CF6)',
  },
  {
    key: 'totalResources',
    label: '资源总数',
    icon: 'Document',
    gradient: 'linear-gradient(135deg, #10B981, #34D399)',
  },
  {
    key: 'todayViews',
    label: '今日浏览',
    icon: 'View',
    gradient: 'linear-gradient(135deg, #F59E0B, #FBBF24)',
  },
  {
    key: 'totalFavorites',
    label: '收藏总数',
    icon: 'Star',
    gradient: 'linear-gradient(135deg, #EF4444, #F87171)',
  },
]

const resourceChartRef = ref<HTMLElement>()
const viewChartRef = ref<HTMLElement>()
let resourceChart: echarts.ECharts | null = null
let viewChart: echarts.ECharts | null = null

function getChartOption(dates: string[], values: number[], color: string, areaColor: string) {
  return {
    tooltip: {
      trigger: 'axis',
      backgroundColor: '#1E293B',
      borderColor: 'transparent',
      textStyle: { color: '#F8FAFC', fontSize: 13 },
      axisPointer: { type: 'shadow' },
    },
    grid: {
      top: 20,
      right: 20,
      bottom: 30,
      left: 50,
    },
    xAxis: {
      type: 'category',
      data: dates,
      axisLine: { lineStyle: { color: '#E2E8F0' } },
      axisTick: { show: false },
      axisLabel: {
        color: '#94A3B8',
        fontSize: 12,
        fontFamily: 'DM Sans, Noto Sans SC',
      },
    },
    yAxis: {
      type: 'value',
      splitLine: { lineStyle: { color: '#F1F5F9', type: 'dashed' } },
      axisLine: { show: false },
      axisTick: { show: false },
      axisLabel: {
        color: '#94A3B8',
        fontSize: 12,
        fontFamily: 'DM Sans',
      },
    },
    series: [
      {
        type: 'line',
        data: values,
        smooth: true,
        symbol: 'circle',
        symbolSize: 6,
        lineStyle: { width: 3, color },
        itemStyle: { color, borderWidth: 2, borderColor: '#fff' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: areaColor },
            { offset: 1, color: 'rgba(255,255,255,0)' },
          ]),
        },
      },
    ],
  }
}

async function fetchStats() {
  try {
    const res: any = await getDashboardStats()
    const data = res.data ?? res
    statsData.value = data
  } catch {
    // keep default zeros
  }
}

async function fetchTrends() {
  try {
    const res: any = await getDashboardTrends()
    const data = res.data ?? res

    const resourceDates = (data.resourceTrends || []).map((t: any) => t.date)
    const resourceValues = (data.resourceTrends || []).map((t: any) => t.count)
    const viewDates = (data.viewTrends || []).map((t: any) => t.date)
    const viewValues = (data.viewTrends || []).map((t: any) => t.count)

    if (resourceChart) {
      resourceChart.setOption(
        getChartOption(resourceDates, resourceValues, '#6366F1', 'rgba(99,102,241,0.15)'),
      )
    }
    if (viewChart) {
      viewChart.setOption(
        getChartOption(viewDates, viewValues, '#F59E0B', 'rgba(245,158,11,0.15)'),
      )
    }
  } catch {
    // charts stay empty
  }
}

function handleResize() {
  resourceChart?.resize()
  viewChart?.resize()
}

onMounted(() => {
  if (resourceChartRef.value) {
    resourceChart = markRaw(echarts.init(resourceChartRef.value))
  }
  if (viewChartRef.value) {
    viewChart = markRaw(echarts.init(viewChartRef.value))
  }
  fetchStats()
  fetchTrends()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  resourceChart?.dispose()
  viewChart?.dispose()
})
</script>

<style lang="scss" scoped>
.stat-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: var(--space-5);
  margin-bottom: var(--space-6);
}

.stat-card {
  background: var(--surface-white);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-card);
  padding: var(--space-5) var(--space-6);
  display: flex;
  align-items: center;
  gap: var(--space-4);
  transition: all var(--transition-fast);

  &:hover {
    box-shadow: var(--shadow-card-hover);
    transform: translateY(-2px);
  }
}

.stat-icon {
  width: 52px;
  height: 52px;
  border-radius: var(--radius-lg);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  flex-shrink: 0;
}

.stat-info {
  display: flex;
  flex-direction: column;
}

.stat-label {
  font-size: var(--text-sm);
  color: var(--text-secondary);
  margin-bottom: var(--space-1);
}

.stat-value {
  font-family: var(--font-heading);
  font-size: var(--text-2xl);
  font-weight: 700;
  color: var(--text-primary);
}

.chart-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: var(--space-5);
}

.chart-card {
  background: var(--surface-white);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-card);
  padding: var(--space-6);
}

.chart-title {
  font-family: var(--font-heading);
  font-size: var(--text-base);
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: var(--space-4);
}

.chart-container {
  height: 300px;
}
</style>
