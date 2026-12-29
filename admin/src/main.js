import Vue from "vue";
import App from "./App.vue";
import router from "./router";
import store from './store'

import axios from 'axios'
Vue.prototype.axios = axios

import moment from "moment"
Vue.prototype.$moment = moment

axios.defaults.baseURL = (process.env.VUE_APP_API_BASE_URL || 'http://127.0.0.1:8080').replace(/\/+$/, '');
Vue.prototype.$apiBase = axios.defaults.baseURL;

import ElementUI from "element-ui";
import "element-ui/lib/theme-chalk/index.css";
Vue.use(ElementUI);

Vue.config.productionTip = false;

new Vue({
    el: "#onlineEdit",
    router,
    store,
    render: (h) => h(App),
});
