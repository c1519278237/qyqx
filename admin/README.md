# 千预千寻 · 停车管理端

由 [c1519278237](https://github.com/c1519278237) 整理的 Vue 管理端源码。面向管理员，提供登录、车库列表、车辆记录和反馈分析等页面。仅保留路由引用的页面、组件、入口与依赖配置。原压缩包中的无关编辑器和食品管理页面、照片、视频、头像、构建目录与依赖目录均未收录。

## 本地配置

项目使用 Vue 2.7、Vue Router 3（Hash 路由）、Vuex 3、Element UI 2、Axios、Moment 和 ECharts 5，构建工具为 Vue CLI 5。依赖版本见 [package-lock.json](package-lock.json)。

1. 准备 Node.js 和 npm。在本目录运行 `npm ci` 安装依赖。
2. 本地 Java 服务地址默认是 `http://127.0.0.1:8080`。如需更改，将 [.env.example](.env.example) 复制为 `.env.local`，设置 `VUE_APP_API_BASE_URL` 为后端根地址并重启开发服务器。Axios 和上传控件共用该地址。前端变量会进入客户端构建文件，不要填入密钥。
3. 运行 `npm run serve -- --host 127.0.0.1`，访问 `http://127.0.0.1:8088/#/login`。后端需允许该开发来源的跨域请求。请使用本地测试账号，仓库不提供真实凭据。运行 `npm run build` 可生成静态目录 `dist/`。

## 接口和数据来源

下表描述前端发出的请求和预期响应，未进行服务端联调。

| 页面 | 请求 | 前端行为 |
| --- | --- | --- |
| [登录](src/views/Login.vue) | `POST /admin/login` | 提交 `name`、`password`。响应体的 `code` 为数字 1 时，按字段白名单保存管理员资料并进入首页。 |
| [注册](src/views/Register.vue) | `POST /admin/register` | 提交 `name`、`password`、`phone` 和 `sex`。 |
| [车库总览](src/views/Garage.vue) | `GET /admin/parking/details` | 读取响应体的 `data.list`，前端分页展示车库编号、名称、地址、区域、类型、收费说明和车位数。 |

[路由守卫](src/router/index.js)只检查浏览器本地的 `user` 记录。服务端仍需独立验证身份和权限。退出时清除本地用户记录。请在隔离的本地环境使用模拟资料。

## 演示与旧接口

- [首页](src/views/Home.vue)展示示例统计和动态生成的图表。[车辆列表](src/views/VehicleList.vue)用虚构编号演示分页与停车时长计算。[车库详情](src/views/GarageDetail.vue)展示模拟进出场记录，未接入监控、闸机或支付服务。[用户反馈](src/views/Feedback.vue)按预设关键词统计示例文本。
- 原“预测数据”菜单实际引用 [BusinessManagement.vue](src/views/BusinessManagement.vue)，已标为“商家管理（旧接口）”。该页调用 `GET /business/getAllBusinessType`、`GET /business/getBusinessListByType`、`PUT /business/updateBusinessInfo` 和 `POST /business/upload`，未调用车位预测模型。
- 历史用户管理页和通用搜索栏仍引用 `/back_system_user/getAllUser`、`/back_system_user/prohibitUser`、`/back_system_user/selectUserByPage`。首页头像上传引用 `/back_system_admin/upload`。这些路径需要对应服务支持，不能据此判断停车后端已提供相关功能。

第三方依赖由 npm 获取，许可信息以对应版本的软件包为准。公开整理时移除了硬编码服务地址和调试输出，改用示例数据与图标占位，并让车库分页在收到响应后更新。未附带生产数据或预编译文件。
