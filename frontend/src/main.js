import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import { ElMessage } from 'element-plus'
import 'element-plus/dist/index.css'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import router from './router'
import App from './App.vue'
import './style.css'

// 全局提示消息默认显示 1 秒
;['success', 'warning', 'info', 'error'].forEach((type) => {
  const original = ElMessage[type]
  ElMessage[type] = (options) => {
    const opts = typeof options === 'string' ? { message: options } : { ...options }
    if (opts.duration === undefined) opts.duration = 1000
    return original(opts)
  }
})

const app = createApp(App)
app.use(createPinia())
app.use(ElementPlus, { locale: zhCn })
app.use(router)
app.mount('#app')
