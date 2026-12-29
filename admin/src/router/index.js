import Vue from "vue";
import VueRouter from "vue-router";
import Manage from "@/views/Manage";
import store from "@/store";

Vue.use(VueRouter);

const routes = [
    {
        path: "/",
        component: Manage,
        redirect: "/home",

        children: [
            {path: "home", name: "主页", component: () => import("../views/Home")},
            {path: "user_management", name: "用户管理", component: () => import("../views/UserManagement.vue")},
            {path: "vehicle_info", name: "车辆信息管理", component: () => import("../views/VehicleList.vue")},
            {path: "food_type_management", name: "商家管理（旧接口）", component: () => import("../views/BusinessManagement.vue")},

            {path: "garage_info", name: "车库总览", component: () => import("../views/Garage.vue")},
            {path: "garage_detail", name: "车库详情", component: () => import("../views/GarageDetail.vue")},
            {path: "feedback", name: "用户反馈", component: () => import("../views/Feedback.vue")},

        ],
    },

    {
        path: "/login",
        name: "login",
        component: () => import("../views/Login"),
    },

    {
        path: "/register",
        name: "register",
        component: () => import("../views/Register"),
    },
];

const router = new VueRouter({
    mode: 'hash',
    base: process.env.BASE_URL,
    routes
})

router.beforeEach((to, from, next) => {
    localStorage.setItem("currentPathName", to.name)  // 设置当前的路由名称，为了在Header组件中去使用
    store.commit("setPath")  // 触发store的数据更新
    /***************检测是否有token，若无则返回登录页*****************/
    let user = localStorage.getItem("user") ? JSON.parse(localStorage.getItem("user")) : null
    const isLogin = !!user

    if (to.path === '/login' || to.path === '/register') {
        next()
    }else {
        isLogin ? next() : next('/login')
    }
})

export default router;
