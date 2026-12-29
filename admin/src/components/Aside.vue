<template>
    <el-menu
        :default-openeds="['1', '2']"
        style="min-height: 100%; overflow-x: hidden"
        background-color="rgb(48, 65, 86)"
        text-color="#fff"
        active-text-color="#ffd04b"
        :default-active="$route.path"
        :collapse-transition="false"
        :collapse="isCollapse"
        router
    >

        <div style="height: 60px; line-height: 60px; text-align: center">
            <i class="el-icon-location-outline" style="color: white"></i>

            <b style="color: white" v-show="logoTextShow">流动车位后台管理系统</b>
        </div>

        <el-menu-item index="/home">
            <template slot="title">
                <i class="el-icon-house"></i>
                <span slot="title">主页</span>
            </template>
        </el-menu-item>

        <el-menu-item index="/vehicle_info">
            <i class="el-icon-sort"></i>
            <span slot="title">车辆信息管理</span>
        </el-menu-item>
        <el-menu-item index="/food_type_management">
            <i class="el-icon-partly-cloudy"></i>
            <span slot="title">商家管理（旧接口）</span>
        </el-menu-item>
        <el-menu-item index="/garage_info">
            <i class="el-icon-bangzhu"></i>
            <span slot="title">车库总览</span>
        </el-menu-item>
        <el-menu-item index="/feedback">
            <i class="el-icon-info"></i>
            <span slot="title">用户反馈</span>
        </el-menu-item>

    </el-menu>
</template>

<script>
export default {

    name: "Aside",
    props: {
        isCollapse: Boolean,
        logoTextShow: Boolean,
    },
};
</script>

<style scoped>
</style>
