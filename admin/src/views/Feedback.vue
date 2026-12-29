<template>
    <div>
        <el-alert title="演示数据 · 不代表实际停车记录" type="info" :closable="false" />

        <div>
            <document-toolbar @search="showTableData = $event"
                              @search-total="total = $event"
                              :del-tag="0"
                              :page-num="this.pageIndex"
                              :page-size="this.pageSize"
            >
            </document-toolbar>
        </div>

        <el-table :data="showTableData" border style="margin-top: 5px">
            <el-table-column prop="userId" label="用户 ID" width="120"/>
            <el-table-column prop="message" label="反馈内容"/>
            <el-table-column label="操作" width="150">
                <template slot-scope="{ row }">
                    <el-button type="danger" size="small" @click="deleteFeedback(row.id)">删除</el-button>
                </template>
            </el-table-column>
        </el-table>

        <el-pagination
            background
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
            :current-page="pageIndex"
            :page-size="pageSize"
            :page-sizes="[5, 10, 20, 50]"
            :total="total"
        >
        </el-pagination>

        <div style="margin-top: 20px;">

            <div id="keywordChart" style="width: 100%; height: 400px;"></div>
        </div>
    </div>
</template>

<script>
import DocumentToolbar from "@/components/DocumentToolbar";
import * as echarts from 'echarts';  // 使用echarts库来绘制图表

export default {
    name: "BlackList",
    components: {
        DocumentToolbar
    },
    data() {
        return {
            filteredFeedback: [],
            showTableData: [],  // 当前展示的数据
            pageIndex: 1,  // 第几页
            pageSize: 5,  // 每页几条数据
            total: 0,  // 总条目数
            keywords: [],  // 存储关键字和频率
        };
    },
    created() {
        this.getFeedBackList();
    },
    mounted() {
        setTimeout(() => {
            this.total = this.filteredFeedback.length;
            this.getShowTableData();
            this.calculateKeywordFrequency();  // 计算关键字频率
            this.renderKeywordChart();  // 渲染图表
        }, 500);
    },
    methods: {
        getFeedBackList() {

            this.filteredFeedback = ['示例：界面操作', '示例：优化搜索', '示例：系统响应'].map((message, index) => ({
                id: index + 1, userId: 'DEMO-' + (index + 1), message
            }));

        },

        getShowTableData() {
            let begin = (this.pageIndex - 1) * this.pageSize;
            let end = this.pageIndex * this.pageSize;
            this.showTableData = this.filteredFeedback.slice(begin, end);
        },

        handleCurrentChange(currentPage) {
            this.pageIndex = currentPage;
            this.getShowTableData();
        },

        handleSizeChange(pageSize) {
            this.pageIndex = 1;
            this.pageSize = pageSize;
            this.getShowTableData();
        },

        deleteFeedback(id) {
            this.filteredFeedback = this.filteredFeedback.filter(item => item.id !== id);
            this.total = this.filteredFeedback.length;
            this.getShowTableData();
            this.calculateKeywordFrequency();  // 更新关键字统计
            this.renderKeywordChart();  // 更新图表
        },

        calculateKeywordFrequency() {
            const keywordsList = ["系统", "优化", "界面", "支付", "搜索", "数据", "操作", "响应", "客服"];
            let keywordCount = {};

            this.filteredFeedback.forEach(feedback => {
                keywordsList.forEach(keyword => {
                    if (feedback.message.includes(keyword)) {
                        if (keywordCount[keyword]) {
                            keywordCount[keyword]++;
                        } else {
                            keywordCount[keyword] = 1;
                        }
                    }
                });
            });
            this.keywords = Object.entries(keywordCount).map(([key, value]) => ({ name: key, value }));
        },

        renderKeywordChart() {
            const chartDom = document.getElementById("keywordChart");
            const myChart = echarts.init(chartDom);
            const option = {
                title: {
                    text: '关键字频率统计',
                    subtext: '用户反馈中的常见关键词'
                },
                tooltip: {
                    trigger: 'item'
                },
                xAxis: {
                    type: 'category',
                    data: this.keywords.map(item => item.name),
                },
                yAxis: {
                    type: 'value'
                },
                series: [
                    {
                        data: this.keywords.map(item => item.value),
                        type: 'bar',
                    }
                ]
            };

            myChart.setOption(option);
        }
    }
}
</script>

<style scoped>
/* 可以根据需要调整样式 */
</style>
