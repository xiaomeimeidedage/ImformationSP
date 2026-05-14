<template>
  <div class="space-y-6">
    <div class="flex items-center justify-between">
      <h2 class="text-2xl font-bold text-white flex items-center gap-2">
        <el-icon class="text-emerald-500"><Compass /></el-icon>
        学术资源导航
      </h2>
    </div>

    <!-- Category Tabs -->
    <div class="flex gap-2 overflow-x-auto pb-2 custom-scrollbar">
      <button 
        v-for="cat in categories" 
        :key="cat.id"
        @click="activeCategory = cat.id"
        class="px-4 py-2 rounded-full text-sm font-medium transition-all whitespace-nowrap"
        :class="activeCategory === cat.id 
          ? 'bg-emerald-600 text-white shadow-[0_0_15px_rgba(5,150,105,0.4)]' 
          : 'bg-neutral-900 text-neutral-400 hover:text-white hover:bg-neutral-800 border border-white/[0.1]'"
      >
        {{ cat.name }}
      </button>
    </div>

    <!-- Resource Grid -->
    <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
      <a 
        v-for="item in filteredResources" 
        :key="item.id"
        :href="item.url"
        target="_blank"
        class="group bg-neutral-900 border border-white/[0.1] rounded-xl p-5 hover:border-emerald-500/[0.5] transition-all duration-300 hover:-translate-y-1 relative overflow-hidden block"
      >
        <div class="absolute inset-0 bg-gradient-to-br from-emerald-500/[0.05] to-transparent opacity-0 group-hover:opacity-100 transition-opacity pointer-events-none"></div>
        
        <div class="relative z-10 flex items-start gap-4">
          <div class="p-3 bg-neutral-800 rounded-lg group-hover:bg-emerald-500/[0.1] transition-colors">
            <img :src="item.icon" :alt="item.title" class="w-8 h-8 object-contain opacity-80 group-hover:opacity-100" />
          </div>
          <div class="flex-1 min-w-0">
            <h3 class="text-base font-bold text-white mb-1 group-hover:text-emerald-400 transition-colors truncate">{{ item.title }}</h3>
            <p class="text-xs text-neutral-500 line-clamp-2" :title="item.description">{{ item.description }}</p>
          </div>
          <el-icon class="text-neutral-600 group-hover:text-emerald-500 transition-colors -rotate-45"><ArrowRight /></el-icon>
        </div>
      </a>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { Compass, ArrowRight } from '@element-plus/icons-vue'
import { listResources } from '@/api/resource'

const activeCategory = ref('all')
const resources = ref([])

const iconMap = {
  'www.cnki.net': 'https://www.cnki.net/favicon.ico',
  'scholar.google.com': 'https://www.google.com/favicon.ico',
  'www.webofscience.com': 'https://www.webofscience.com/favicon.ico',
  'aisel.aisnet.org': 'https://aisel.aisnet.org/favicon.ico',
  'ieeexplore.ieee.org': 'https://ieeexplore.ieee.org/assets/img/favicon.ico',
  'dl.acm.org': 'https://avatars.githubusercontent.com/u/6665790?s=64',
  'www.csdn.net': 'https://g.csdnimg.cn/static/logo/favicon32.ico',
  'github.com': 'https://github.githubassets.com/favicons/favicon-dark.png',
  'stackoverflow.com': 'https://cdn.sstatic.net/Sites/stackoverflow/Img/favicon.ico',
  'developer.mozilla.org': 'https://developer.mozilla.org/favicon.ico',
  'juejin.cn': 'https://lf3-cdn-tos.bytescm.com/obj/static/xitu_juejin_web/static/favicons/favicon-32x32.png',
  'www.woshipm.com': 'https://image.woshipm.com/favicon.ico',
  'www.processon.com': 'https://www.processon.com/favicon.ico',
  'www.canva.cn': 'https://static.canva.cn/static/images/favicon.ico',
  'www.overleaf.com': 'https://www.overleaf.com/favicon.ico',
  'www.notion.so': 'https://www.notion.so/images/favicon.ico',
  'www.figma.com': 'https://static.figma.com/app/icon/1/favicon.ico',
  'www.coursera.org': 'https://d3njjcbhbojbot.cloudfront.net/web/images/favicons/icon-blue-96x96.png',
  'www.icourse163.org': 'https://www.google.com/s2/favicons?domain=www.icourse163.org&sz=128',
  'www.bilibili.com': 'https://www.bilibili.com/favicon.ico'
}

const categories = [
  { id: 'all', name: '全部资源' },
  { id: 'academic', name: '学术数据库' },
  { id: 'tech', name: '技术文档' },
  { id: 'tool', name: '在线工具' },
  { id: 'mooc', name: '在线课程' },
]

onMounted(async () => {
  try {
    const res = await listResources({ status: 1 }) // Fetch only published resources
    
    // Check if res is an array or has data property (standard Result structure)
    let dataList = []
    if (Array.isArray(res)) {
        dataList = res
    } else if (res && res.data && Array.isArray(res.data)) {
        dataList = res.data
    } else if (res && res.code === 200 && Array.isArray(res.data)) {
        dataList = res.data
    }

    if (dataList.length > 0) {
      resources.value = dataList.map(item => {
        let domain = item.url
        try {
          domain = new URL(item.url).hostname
        } catch (e) {
          // ignore invalid url
        }
        return {
          ...item,
          icon: iconMap[domain] || `https://www.google.com/s2/favicons?domain=${domain}&sz=64`
        }
      })
    } else {
        resources.value = []
    }
  } catch (error) {
    console.error('Failed to fetch resources:', error)
  }
})

const filteredResources = computed(() => {
  if (activeCategory.value === 'all') return resources.value
  return resources.value.filter(r => r.category === activeCategory.value)
})
</script>

<style scoped>
/* Custom scrollbar for horizontal tabs */
.custom-scrollbar::-webkit-scrollbar {
  height: 4px;
}
.custom-scrollbar::-webkit-scrollbar-thumb {
  background: rgba(255, 255, 255, 0.1);
  border-radius: 2px;
}
</style>