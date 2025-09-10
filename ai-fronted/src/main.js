import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import { createHead } from '@vueuse/head'
import './style.css'
import Antd from 'ant-design-vue';
import 'ant-design-vue/dist/reset.css';
import { createPinia } from "pinia";
import './assets/tailwind.css'

const app = createApp(App)
const head = createHead()
const pinia = createPinia();

app.use(router)
app.use(head)
app.use(Antd)
app.use(pinia);
app.mount('#app')
