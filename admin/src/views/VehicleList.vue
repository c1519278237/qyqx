<template>
    <div>
        <el-alert title="演示数据 · 不代表实际停车记录" type="info" :closable="false" />

        <document-toolbar @search="showTableData = $event"
                          @search-total="total = $event"
                          :del-tag=0
                          :page-num="pageIndex"
                          :page-size="pageSize">
        </document-toolbar>

        <el-table :data="showTableData" stripe style="width: 100%">
            <el-table-column prop="id" label="车辆编号" width="100"></el-table-column>
            <el-table-column prop="licensePlate" label="车牌号" width="200"></el-table-column>
            <el-table-column prop="entryTime" label="最近进场时间" width="200"></el-table-column>
            <el-table-column prop="exitTime" label="近期出场时间" width="200"></el-table-column>
            <el-table-column prop="paymentStatus" label="支付状态" width="200">
                <template v-slot:default="scope">
                    <span :style="{ color: scope.row.paymentStatus === 1 ? 'green' : 'red' }">
                        {{ scope.row.paymentStatus === 1 ? '已支付' : '未支付' }}
                    </span>
                </template>
            </el-table-column>
            <el-table-column label="操作">
                <template v-slot:default="scope">
                    <el-button size="mini" type="success" icon="el-icon-info" @click="openGarageDetail(scope.row)">详情</el-button>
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
            :total="total">
        </el-pagination>

        <el-dialog title="出入车库记录详情" :visible.sync="dialogVisible" width="50%">
            <el-table :data="selectedVehicleRecords" stripe>
                <el-table-column prop="entryTime" label="进场时间" width="200"></el-table-column>
                <el-table-column prop="exitTime" label="出场时间" width="200"></el-table-column>
                <el-table-column prop="parkingDuration" label="停留时长" width="150">
                    <template v-slot:default="scope">
                        {{ formatDuration(scope.row.entryTime, scope.row.exitTime) }}
                    </template>
                </el-table-column>
                <el-table-column prop="paymentStatus" label="支付状态" width="150">
                    <template v-slot:default="scope">
                        <span :style="{ color: scope.row.paymentStatus === 1 ? 'green' : 'red' }">
                            {{ scope.row.paymentStatus === 1 ? '已支付' : '未支付' }}
                        </span>
                    </template>
                </el-table-column>
            </el-table>
        </el-dialog>
    </div>
</template>

<script>
import DocumentToolbar from "@/components/DocumentToolbar";
import moment from "moment";

export default {
    name: "VehicleList",
    components: {
        DocumentToolbar
    },
    data() {
        return {
            pageIndex: 1,
            pageSize: 10,
            total: 0,
            showTableData: [],
            vehicleList: [],
            dialogVisible: false,
            selectedVehicleRecords: []
        };
    },
    created() {
        this.loadMockData();
    },
    methods: {

        loadMockData() {
            this.vehicleList = Array.from({ length: 12 }, (_, i) => ({
                id: i + 1,
                licensePlate: 'DEMO-' + (i + 1),
                entryTime: '2000-01-01 08:00:00',
                exitTime: '2000-01-01 09:30:00',
                paymentStatus: i % 2
            }));

            this.total = this.vehicleList.length;
            this.getShowTableData();
        },

        getShowTableData() {
            let begin = (this.pageIndex - 1) * this.pageSize;
            let end = this.pageIndex * this.pageSize;
            this.showTableData = this.vehicleList.slice(begin, end);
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

        openGarageDetail() {
            this.selectedVehicleRecords = [{ entryTime: '2000-01-01 08:00:00', exitTime: '2000-01-01 09:30:00', paymentStatus: 1 }];

            this.dialogVisible = true;
        },

        formatDuration(entryTime, exitTime) {
            if (!entryTime || !exitTime) return "未知";
            let duration = moment(exitTime).diff(moment(entryTime), 'minutes');
            return `${Math.floor(duration / 60)}小时${duration % 60}分钟`;
        }
    }
};
</script>
