import { createSSRApp } from 'vue'
import { installApp } from '@/app/install'
import App from './App.vue'
import '@/design/generated/tokens.css'
import '@/design/generated/illustrations.css'
import '@/design/generated/logo.css'
import 'virtual:uno.css'

export function createApp() {
  const app = createSSRApp(App)
  installApp(app)
  return { app }
}
