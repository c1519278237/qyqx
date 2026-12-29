# 千预千寻 · 微信小程序

这是停车项目归档中的原生微信小程序前端。页面使用 JavaScript、WXML、WXSS 和 JSON，组件使用 Vant Weapp。首页接收目的地和预计到达时间，列表页向后端请求停车场排序。小程序本身不训练预测模型。

## 本地配置

1. 在本目录执行 `npm install --ignore-scripts`，用微信开发者工具导入本目录。公开版 `project.config.json` 的 `appid` 留空，导入时选择自己的测试号或开发 AppID。不要提交个人配置。
2. 在开发者工具中执行「工具 → 构建 npm」。全局组件引用 `@vant/weapp/button/index` 和 `@vant/weapp/icon/index`。保留原项目 npm 清单中的 ISC 许可标识，第三方组件遵循各自的许可证。
3. 在本机运行配套后端，默认地址为 `http://127.0.0.1:8080`。若端口不同，修改 `pages/utils/request.js` 中的 `BASE_URL`。回环地址只用于同机开发环境。真机需使用设备可访问的合规 HTTPS 测试域名并配置小程序合法域名。
4. 从「停车服务」输入测试目的地、选择时间，点击「查询」。可在列表切换排序或打开停车场导航。在「找车位」页使用模拟位置，按测试帐号的隐私配置授权定位。该页使用微信的模糊定位和选点接口，将经纬度发送给配置的后端。请使用虚构资料和测试账号。

## 客户端调用

下表列出归档源码中的请求。实际可用性取决于后端版本、权限和数据。通用请求封装只将 HTTP 200 作为成功响应，返回响应体，业务状态由各页自行判断。

| 方法 | 相对路径 | 用途和关键参数 |
| --- | --- | --- |
| GET | `/forecast/resultAndSort` | `arrivalTime`、`location`（目的地）、`sortType`、`page`、`pageSize` |
| GET | `/admin/parking/nearby` | `latitude`、`longitude`、`page`、`pageSize` |
| GET | `/announcements`、`/announcements/{id}`、`/featureicon` | 首页公告、公告详情和功能入口 |
| POST | `/user/login`、`/user/register` | 登录传 `name`、`password`、`phone`，注册传 `name`、`password`、`sex` |
| POST | `/user/feedback/create/` | `message`、`userId`，请求头带登录后缓存的 `token` |
| GET | `/user/car-life-articles`、`/user/vehicles` | 车辆文章和车辆列表，后者位于未注册的 mycar 页 |
| GET | `/admin/parkingRecords/listAll` | 车辆记录页直接调用 wx.request，使用本地登录令牌，需要后端授权 |
| POST | `/zhipuai/generate` | 未注册的客服页传 `prompt`，客户端没有模型密钥 |

## 到达查询的归档版与公开修复版

归档版默认使用快捷停车，列表将车库资料的余位当作主要读数，未展示模型返回的预测余位。它还按百分比展示区间位置，并在缺少评分时随机生成分数或显示固定星级。

公开修复版保留原接口及每页 10 条的设置。[列表页](pages/parkingList/parkingList.js)与[显示字段映射](pages/parkingList/forecast-view.js)做了以下调整。

- `yhat` 是 `ds` 时刻的预测余位，负数或超过已知容量时标为“越界”。`parkingLot.total` 是总车位。`leftNum` 与 `updateTime` 来自车库资料，单独标记为记录余位及资料更新时间，不保证实时更新。缺失值显示“暂无”，保留有效的零值。
- `probability` 显示为三位小数的区间位置。计算式为 `(yhat - lower) / (upper - lower)`，不能解释为停车成功率。仅显示服务返回的有效评分，缺失时列表与详情都显示“暂无”。
- 按预计到达时间前后各 30 分钟查询。只允许按接近当前系统时间（默认 1）或区间位置降序（3）进行页内排序。距离分支未实现，快捷分支的距离项固定为零，因此不提供这两项。服务端可能只返回当前页的数量，小程序以不足一页作为加载结束条件。

### 离线验证

在本目录使用 Node.js 18 或更新版本运行以下命令。测试读取[三座车库的联调响应](../forecast/example-response.json)，在本地替代微信请求，检查显示字段、越界与缺失处理，以及实际发给请求封装的参数。无需安装 npm 依赖，不访问网络或定位服务。

```sh
node --test tests/forecast-view.test.cjs
```

## 整理范围与已知限制

- 移除了固定令牌、地图密钥、AppID、原服务地址、个人资料、静态出行记录、开票资料、号码和调试日志。原定位页只初始化了第三方地图对象，未调用其方法，公开版移除了该初始化和 SDK 副本。
- 未收录 Git 历史、依赖目录、打包产物、录制测试数据、未引用的示例数据和来源不明的图片。原来的图片标签改为 Vant 图标，底部栏改为文字。时间选择器按其 `Component` 定义注册为组件。
- 保留原页面注册范围。客服、月卡、挪车、我的车辆、发票和缴费有源码但未注册。文章详情、订单详情、优惠券详情、常见问题详情、充值缺少对应页面。部分预约和支付交互仅使用本地状态或提示。
- 到达查询已做 Node 离线映射与请求参数测试，尚未在微信开发者工具或真机验证页面渲染与交互。
