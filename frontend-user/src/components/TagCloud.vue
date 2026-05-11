<template>
  <div class="tag-cloud-section glass-card">
    <h3 class="sidebar-title">
      <Tag :size="16" />
      热门标签
    </h3>
    <div ref="chartRef" class="tag-cloud-chart"></div>
    <div v-if="!hasEcharts" class="tag-cloud-fallback">
      <div class="tags-list">
        <button
          v-for="tag in hotTags"
          :key="tag.id"
          class="tag-cloud-item"
          :class="{ active: selectedTagId === tag.id }"
          :style="getTagStyle(tag.useCount)"
          @click="handleTagClick(tag.id)"
        >
          {{ tag.name }}
        </button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch, nextTick, computed } from 'vue'
import { Tag } from 'lucide-vue-next'
import { getHotTags } from '@/api'

const props = defineProps<{
  selectedTagId: number | null
}>()

const emit = defineEmits<{
  (e: 'select', tagId: number | null): void
}>()

const chartRef = ref<HTMLElement | null>(null)
const hotTags = ref<any[]>([])
const hasEcharts = ref(false)
let echartsInstance: any = null

const maxUseCount = computed(() => {
  if (hotTags.value.length === 0) return 1
  return Math.max(...hotTags.value.map(t => t.useCount || 0))
})

function getTagStyle(useCount: number) {
  const count = useCount || 0
  const ratio = maxUseCount.value > 0 ? count / maxUseCount.value : 0
  const size = 12 + ratio * 8
  const opacity = 0.6 + ratio * 0.4
  return {
    fontSize: `${size}px`,
    opacity,
  }
}

async function loadHotTags() {
  try {
    const res = await getHotTags()
    const data = res.data?.data ?? res.data ?? res
    hotTags.value = Array.isArray(data) ? data : []
  } catch {
    hotTags.value = []
  }
}

function handleTagClick(tagId: number) {
  if (props.selectedTagId === tagId) {
    emit('select', null)
  } else {
    emit('select', tagId)
  }
}

async function initEcharts() {
  try {
    const echarts = await import('echarts')
    const echartsWordcloud = await import('echarts-wordcloud')
    
    hasEcharts.value = true
    
    await nextTick()
    if (!chartRef.value) return
    
    echartsInstance = echarts.init(chartRef.value)
    
    const colors = [
      '#6366f1', '#8b5cf6', '#a855f7', '#d946ef',
      '#ec4899', '#f43f5e', '#f97316', '#eab308',
      '#84cc16', '#22c55e', '#14b8a6', '#06b6d4',
    ]
    
    function renderChart() {
      if (!echartsInstance || hotTags.value.length === 0) return
      
      const maxCount = Math.max(...hotTags.value.map(t => t.useCount || 1))
      
      const data = hotTags.value.map((tag, index) => ({
        name: tag.name,
        value: tag.useCount || 1,
        id: tag.id,
        textStyle: {
          color: colors[index % colors.length],
        },
      }))
      
      const option = {
        tooltip: {
          show: true,
          formatter: (params: any) => {
            return `${params.name}<br/>使用次数: ${params.value}`
          },
        },
        series: [{
          type: 'wordCloud',
          shape: 'circle',
          gridSize: 8,
          sizeRange: [12, 28],
          rotationRange: [-45, 45],
          rotationStep: 15,
          drawOutOfBound: false,
          textStyle: {
            fontFamily: 'sans-serif',
            fontWeight: 'bold',
          },
          emphasis: {
            textStyle: {
              shadowBlur: 10,
              shadowColor: 'rgba(99, 102, 241, 0.5)',
            },
          },
          data,
        }],
      }
      
      echartsInstance.setOption(option)
      
      echartsInstance.off('click')
      echartsInstance.on('click', (params: any) => {
        const clickedTag = hotTags.value.find(t => t.name === params.name)
        if (clickedTag) {
          handleTagClick(clickedTag.id)
        }
      })
    }
    
    watch(hotTags, () => {
      renderChart()
    }, { deep: true })
    
    renderChart()
    
    const handleResize = () => {
      echartsInstance?.resize()
    }
    window.addEventListener('resize', handleResize)
    
    return () => {
      window.removeEventListener('resize', handleResize)
      echartsInstance?.dispose()
    }
  } catch (e) {
    console.log('ECharts 或 echarts-wordcloud 未安装，使用备用标签展示方式')
    hasEcharts.value = false
  }
}

onMounted(async () => {
  await loadHotTags()
  await initEcharts()
})
</script>

<style lang="scss" scoped>
.tag-cloud-section {
  padding: var(--space-5);
}

.sidebar-title {
  display: flex;
  align-items: center;
  gap: var(--space-2);
  font-family: var(--font-heading);
  font-size: var(--text-sm);
  font-weight: var(--font-semibold);
  color: var(--text-secondary);
  margin-bottom: var(--space-4);
  text-transform: uppercase;
  letter-spacing: 0.05em;
}

.tag-cloud-chart {
  width: 100%;
  height: 220px;
}

.tag-cloud-fallback {
  .tags-list {
    display: flex;
    flex-wrap: wrap;
    gap: var(--space-2);
  }
}

.tag-cloud-item {
  padding: var(--space-1) var(--space-3);
  border-radius: var(--radius-full);
  border: 1px solid var(--border-subtle);
  background: transparent;
  cursor: pointer;
  transition: all var(--duration-fast) var(--ease-default);
  color: var(--text-secondary);

  &:hover {
    color: var(--color-primary-light);
    border-color: var(--color-primary);
    background: rgba(99, 102, 241, 0.05);
  }

  &.active {
    color: var(--color-primary-light);
    border-color: var(--color-primary);
    background: rgba(99, 102, 241, 0.1);
    font-weight: 600;
  }
}
</style>
