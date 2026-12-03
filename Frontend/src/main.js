import './assets/main.css'
import './plugins/chart'

import { createApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'
import router from './router'

// Pinia antes do router: o guard de rotas já lê a store da sessão na primeira navegação
createApp(App)
  .use(createPinia())
  .use(router)
  .mount('#app')
