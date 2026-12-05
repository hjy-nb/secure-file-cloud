import { createApp } from 'vue';
import { createPinia } from 'pinia';
import App from './App.vue';
import router from './router/index';
import 'virtual:uno.css'; // 引入 UnoCSS 样式
import 'element-plus/es/components/message/style/css'; // 引入 Element Plus 样式

const app = createApp(App)

app.use(createPinia())
   .use(router)
   .mount('#app')
