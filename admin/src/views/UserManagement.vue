<template>
    <div>

        <div>
            <document-toolbar @search="showTableData = $event"
                              @search-total="total = $event"
                              :del-tag = 1
                              :page-num = this.pageIndex
                              :page-size = this.pageSize
            >
            </document-toolbar>
        </div>

        <el-table :data="showTableData" stripe style="width: 100%">
            <el-table-column prop="userid" label="序号" width="200"></el-table-column>
            <el-table-column prop="userimg" label="用户头像" width="200">
                <template v-slot:default="scope">
                    <img v-if="scope.row.userimg" :src="scope.row.userimg" style="width: 50px; height: 50px;">
                    <i v-else class="el-icon-picture-outline"></i>
                </template>
            </el-table-column>
            <el-table-column prop="username" label="用户名" width="200"></el-table-column>
            <el-table-column prop="phone" label="电话" width="200"></el-table-column>
            <el-table-column prop="usersex" label="性别" width="200">
                <template v-slot:default="scope">
                    <span>{{ scope.row.usersex === 1 ? '男' : '女' }}</span>
                </template>
            </el-table-column>

            <el-table-column label="操作">
                <template v-slot:default="scope">
                    <el-popconfirm
                        confirm-button-text='确认！'
                        cancel-button-text='点错了~'
                        icon="el-icon-info"
                        icon-color="red"
                        title="确认将该用户加入黑名单？"
                        @confirm="prohibitUser(scope.row)"
                    >
                        <el-button size="mini" type="danger" icon="el-icon-delete" slot="reference">禁用</el-button>
                    </el-popconfirm>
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
    </div>
</template>

<script>
import DocumentToolbar from "@/components/DocumentToolbar";

export default {
    name: "UserManagement",
    components:{
        DocumentToolbar
    },
    data() {
        return {
            userList: [],
            /***分页变量****/
            pageIndex: 1, // 第几页
            pageSize: 5, // 每页几条数据
            total: 0, // 总条目数
            showTableData: [], // 当前展示的数据
        }
    },
    created() {
        this.getAllUser()
    },
    mounted() {

        setTimeout(() => {

            this.total = this.userList.length;

            this.getShowTableData();

        }, 500);
    },
    methods: {

        getAllUser(){
            this.axios.get('/back_system_user/getAllUser', {
            })
                .then(response => {

                    this.userList = response.data.data
                })
                .catch(error => {

                    this.$message.info(error.data)
                })
        },

        prohibitUser(row){

            this.axios.delete('/back_system_user/prohibitUser', {
                params: {
                    userId: row.userid,
                }
            })
                .then(response => {

                    this.$message.success(response.data.msg)
                })
                .catch(error => {

                    this.$message.error("失败！")
                })
        },

        /********************分页*******************/

        getShowTableData() {

            let begin = (this.pageIndex - 1) * this.pageSize;

            let end = this.pageIndex * this.pageSize;

            this.showTableData = this.userList.slice(begin, end);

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
