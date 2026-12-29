<template>
    <div class="parking-system">
        <el-alert title="演示数据 · 不代表实际停车记录" type="info" :closable="false" />
        <el-container>

            <el-header class="header">
                <div class="time">{{ currentTime }}</div>
            </el-header>

            <el-container>

                <el-aside width="200px" class="sidebar">
                    <el-menu default-active="1">
                        <el-menu-item index="1">选择停车场</el-menu-item>
                    </el-menu>
                </el-aside>

                <el-main>
                    <el-row :gutter="20">

                        <el-col :span="12">
                            <el-card>
                                <div class="camera-title">入口</div>
                                <p>演示占位 · 未接入摄像头</p>

                                <div class="camera-controls">
                                    <el-button type="primary">开闸放行</el-button>
                                    <el-button>抓拍</el-button>
                                    <el-button type="danger">关闭</el-button>
                                </div>
                            </el-card>
                        </el-col>
                        <el-col :span="12">
                            <el-card>
                                <div class="camera-title">出口</div>
                                <p>演示占位 · 未接入摄像头</p>

                                <div class="camera-controls">
                                    <el-button type="primary">开闸放行</el-button>
                                    <el-button>抓拍</el-button>
                                    <el-button type="danger">关闭</el-button>
                                </div>
                            </el-card>
                        </el-col>
                    </el-row>

                    <el-card class="payment-section">
                        <div class="section-title">待缴费车辆</div>
                        <div class="vehicle-info">
                        <div class="plate-number">DEMO-1</div>
                        <div class="fee">演示金额 ¥0</div>

                            <el-button type="success">收费放行</el-button>
                            <el-button type="danger">异常放行</el-button>
                        </div>
                    </el-card>

                    <el-row :gutter="20">
                        <el-col :span="12">
                            <el-card>
                                <div class="section-title">最近入场记录</div>
                                <el-table :data="entryRecords" border>
                                    <el-table-column prop="plate" label="车牌号"/>
                                    <el-table-column prop="type" label="车型"/>
                                    <el-table-column prop="time" label="入场时间"/>
                                </el-table>
                            </el-card>
                        </el-col>
                        <el-col :span="12">
                            <el-card>
                                <div class="section-title">最近出场记录</div>
                                <el-table :data="exitRecords" border>
                                    <el-table-column prop="plate" label="车牌号"/>
                                    <el-table-column prop="type" label="车型"/>
                                    <el-table-column prop="time" label="出场时间"/>
                                </el-table>
                            </el-card>
                        </el-col>
                    </el-row>
                </el-main>
            </el-container>
        </el-container>
    </div>
</template>

<script>
export default {
    data() {
        return {
            currentTime: new Date().toLocaleString(),
            entryRecords: [{ plate: 'DEMO-1', type: '示例', time: '08:00' }],
            exitRecords: [{ plate: 'DEMO-1', type: '示例', time: '09:30' }]

        };
    },
    mounted() {
        setInterval(() => {
            this.currentTime = new Date().toLocaleString();
        }, 1000);
    }
};
</script>

<style scoped>
.parking-system {
    background-color: #1e1e2d;
    color: #ffffff;
    height: 100vh;
}
.header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    background: #2b2b3a;
    padding: 15px;
    font-size: 18px;
    font-weight: bold;
}
.sidebar {
    background: #2b2b3a;
    height: 100vh;
}
.camera-title {
    font-size: 16px;
    margin-bottom: 10px;
}
.camera-video {
    border-radius: 5px;

    width: 500px;
    height: 300px;
}
.camera-controls {
    display: flex;
    justify-content: space-around;
    margin-top: 10px;
}
.payment-section {
    margin-top: 20px;
    padding: 20px;
    text-align: center;
    background: #33334d;
}
.section-title {
    font-size: 24px;
    margin-bottom: 10px;
    color: white;
}
.vehicle-info {
    font-size: 16px;
    color: white;
}
</style>
