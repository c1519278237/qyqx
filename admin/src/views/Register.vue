<template>
    <div class="register-wrap">
        <el-form class="register-container">
            <h1 class="title">用户注册</h1>
            <el-form-item>
                <el-input
                    v-model="user.userId"
                    autocomplete="off"
                    disabled
                    placeholder="用户id"
                    prefix-icon="el-icon-key"
                    type="text"
                ></el-input>
            </el-form-item>
            <el-form-item>
                <el-input
                    v-model="user.name"
                    autocomplete="off"
                    placeholder="用户名"
                    prefix-icon="el-icon-user"
                    type="text"
                ></el-input>
            </el-form-item>
            <el-form-item>
                <el-input
                    v-model="user.phone"
                    autocomplete="off"
                    placeholder="号码"
                    prefix-icon="el-icon-phone"
                    type="text"
                ></el-input>
            </el-form-item>
            <el-form-item>
                <el-input
                    v-model="user.password"
                    autocomplete="off"
                    placeholder="注册密码"
                    prefix-icon="el-icon-lock"
                    show-password
                    type="password"
                ></el-input>
            </el-form-item>
            <el-form-item>
                <el-input
                    v-model="checkPassword"
                    autocomplete="off"
                    placeholder="确认密码"
                    prefix-icon="el-icon-lock"
                    show-password
                    type="password"
                ></el-input>
            </el-form-item>
            <el-form-item>
                <el-button style="width: 100%" type="primary" @click="doRegister"
                >注册
                </el-button
                >
            </el-form-item>
        </el-form>
    </div>
</template>

<script>

export default {

    name: "Register",
    data() {
        return {
            user: {
                name: "",
                password: "",
                phone: "",
                sex: 0
            },
            checkPassword: '',
        };
    },
    methods: {

        doRegister() {
            let url = "/admin/register";
            this.axios.post(url, this.user).then((res) => {

                this.$message.success(res.data)
            }).catch((err) => {

                this.$message.error(err.response.data)
            });
        },

    },
};
</script>

<style scoped>
.register-wrap {
    display: flex;
    justify-content: center;
    align-items: center;
    height: 95vh;
    background-color: #fff;
}

.register-container {
    width: 350px;
    padding: 30px 35px 15px 35px;
    border-radius: 10px;
    box-shadow: 0px 0px 20px rgba(0, 0, 0, 0.1);
    background-color: #fff;
}

.title {
    text-align: center;
    margin-bottom: 20px;
}

.el-input__inner {
    border-radius: 6px;
}

.el-button {
    border-radius: 6px;
}
</style>
