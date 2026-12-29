<template>
    <div>

        <div>
            <el-input style="width: 200px" placeholder="请输入名称" suffix-icon="el-icon-search"
                      v-model="userName"></el-input>

            <el-button type="primary" style="margin-left: 5px;" @click="searchDoc">搜索 <i
                class="el-icon-search"></i></el-button>
            <el-button type="primary" style="margin-left: 5px;" @click="refresh">刷新 <i class="el-icon-refresh"></i>
            </el-button>
        </div>
    </div>
</template>

<script>
export default {
    name: "DocumentToolbar",
    data() {
        return {
            userName: '',

            /****************新建文档**************************/
        }
    },
    props: {
        pageNum: Number,
        pageSize: Number,
        delTag: Number
    },
    methods: {

        searchDoc() {
            this.axios.get('/back_system_user/selectUserByPage', {

                params: {
                    pageNum: this.pageNum,
                    pageSize: this.pageSize,
                    userName: this.userName,
                    delTag: this.delTag
                }
            })
                .then(response => {

                    let data = response.data.data.userList
                    let total = response.data.data.total

                    this.$emit('search', data);
                    this.$emit('search-total', total)
                })
                .catch(error => {

                    this.$message.error("错误")
                })
        },

        refresh() {
            location.reload()
        },
    }
}
</script>

<style scoped>

</style>
