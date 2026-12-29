<template>
    <div>

        <div>
            <document-toolbar @search="showTableData = $event"
                              @search-total="total = $event"
                              :del-tag= 0
                              :page-num=this.pageIndex
                              :page-size=this.pageSize
            >
            </document-toolbar>
        </div>

        <el-table :data="showTableData" stripe style="width: 100%">
            <el-table-column prop="parkUuid" label="车库编号" width="200"></el-table-column>
            <el-table-column prop="name" label="名称" width="200"></el-table-column>
            <el-table-column prop="address" label="详细地址" width="240"></el-table-column>
            <el-table-column prop="areaName" label="区域" width="120"></el-table-column>
            <el-table-column prop="parkType" label="类型" width="120"></el-table-column>
            <el-table-column prop="priceDesc" label="收费" width="300"></el-table-column>
            <el-table-column prop="total" label="车位数量" width="120"></el-table-column>

            <el-table-column label="操作">
                <el-button size="mini" type="success" icon="el-icon-info" @click="getGarageDetail">详情</el-button>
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
    </div>
</template>

<script>
import DocumentToolbar from "@/components/DocumentToolbar";

export default {
    name: "GarageOverview",
    components: {
        DocumentToolbar
    },
    data() {
        return {
            /***分页变量****/
            pageIndex: 1, // 第几页
            pageSize: 10, // 每页几条数据
            total: 0, // 总条目数
            showTableData: [], // 当前展示的数据
            garageList: [],
        }
    },
    created() {
        this.getGarageList()
    },
    methods: {

        getGarageList() {
            this.axios.get('/admin/parking/details', {})
                .then(response => {
                    this.garageList = response.data.data.list
                    this.total = this.garageList.length
                    this.getShowTableData()
                })
                .catch(error => {
                    this.$message.info(error.data)
                })
        },

        getGarageDetail(){
            this.$router.push({ path: `/garage_detail/` });
        },

        /********************分页*******************/

        getShowTableData() {

            let begin = (this.pageIndex - 1) * this.pageSize;

            let end = this.pageIndex * this.pageSize;

            this.showTableData = this.garageList.slice(begin, end);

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

        dateFormat(row, column) {

            let date = row[column.property];
            if (date == undefined) {
                return "";
            }
            return this.$moment(date).format("YYYY-MM-DD");
        },
    }
}
</script>

<style scoped>

</style>
