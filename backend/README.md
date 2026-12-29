# 千预千寻 · 停车服务后端

由 [c1519278237](https://github.com/c1519278237) 整理的历史项目 Java 模块。这里保留业务源码、Mapper、Maven 构建说明和脱敏后的本地配置。[演示表结构](../database/README.md)根据现有查询与实体重建。演示使用合成数据，不包含原数据库、个人配置、构建产物或 Maven Wrapper。

## 技术与职责

| 模块 | 实现 |
| --- | --- |
| HTTP 服务 | Java 17、Spring Boot 2.7.17、Spring MVC。入口为 [ParkingApplication](src/main/java/com/example/parking/ParkingApplication.java)。 |
| 存储与分页 | MyBatis-Plus 3.4.2、MySQL Connector/J 8.0.28、Druid、PageHelper。注解 SQL 与 XML Mapper 共同负责查询。 |
| 预测服务调用 | Spring RestTemplate 上传历史车位记录，接收外部模型服务的预测文件。Java 端负责解析、入库和查询，模型训练在此模块之外。 |
| 其他接口 | JJWT 用于令牌处理，Knife4j 用于接口文档。项目另有阿里云 OSS 工具类和 GLM 对话适配器。 |

## 一次预测如何流转

1. `POST /admin/parking/insertData` 接收 multipart 参数 `file` 和 `parkingLotId`。[导入服务](src/main/java/com/example/parking/service/Impl/ParkingServiceImpl.java)跳过首行，读取逗号分隔的时间和容量，时间格式为 `yyyy/MM/dd HH:mm`。
2. `POST /admin/forecast` 遍历车库取历史记录。[默认查询](src/main/java/com/example/parking/mapper/ParkingMapper.java)虽然名为 `findLatest1000ByParkingLotId`，SQL 仅按车库筛选。若需明确取最近 n 条，`POST /admin/forecast/all-with-n?n=100` 使用按时间倒序且带 LIMIT 的另一条查询。
3. [预测服务](src/main/java/com/example/parking/service/Impl/ForecastServiceImpl.java)将时间与容量写为**无表头、逗号分隔**的 `data.csv`，以 multipart 字段 `file` 发送至本地 Flask 的 `POST /forecast`。返回值按 UTF-8 解码，跳过首行，再按**制表符**读取四列 `ds`、`yhat`、`yhat_lower`、`yhat_upper`。并行任务会共用同名临时文件，联调时应避免同时触发多个预测任务。
4. [管理端控制器](src/main/java/com/example/parking/controller/admin/ForecastController.java)按车库保存结果。字段 `probability` 取值为 `(yhat - lower) / (upper - lower)`，只反映点预测在区间内的相对位置。上下界重合时没有除零保护。不能将它当作已校准的停车成功概率。

## 查询接口

| 方法与路径 | 行为 |
| --- | --- |
| `GET /parking/findAll`、`GET /parking/findLatest1000` | 读取全部或最近的停车记录。 |
| `GET /forecast` | Java 服务读取最近的停车记录并按时间排序。与 Flask 的同名 POST 接口分属两个服务。 |
| `GET /forecast/result/{parkinglotid}` | 读取指定车库的预测结果。 |
| `GET /forecast/result` | 根据 `location` 匹配地址，接受分页参数 `page`、`pageSize`。 |
| `GET /forecast/resultAndSort` | 在地点和分页参数之外读取 `arrivalTime`、`sortType`。按地址及到达时刻前后各 30 分钟筛选，在当前页内排序。 |
| `GET /announcements`、`GET /featureicon` | 读取公告与功能图标。 |
| `POST /user/feedback/create`、`GET /admin/feedback/all` | 提交反馈和读取反馈列表。 |
| `POST /zhipuai/generate` | 接收含 `prompt` 的 JSON，调用另行配置的模型接口。 |

[筛选 SQL](src/main/resources/mapper/ForecastMapper.xml)与[用户端控制器](src/main/java/com/example/parking/controller/user/ForecastController.java)共同决定返回范围。`sortType=1` 按预测时刻与当前系统时刻的差值排序，`3` 按上述区间相对位置降序。距离优先分支 `2` 留空，快捷停车 `4` 的距离项固定为零，时间项直接使用毫秒差。现有代码没有完整实现价格、车位功能和真实距离的联合推荐。

## 本地配置与限制

### 在内存库中复现预测链路

准备 JDK 17 或兼容的更新版 JDK、Maven 与安装了预测服务依赖的 Python 环境。从本目录分别在两个终端运行以下命令。第一个终端启动 Flask，待其监听本机 5000 端口后，再在第二个终端运行测试。

```sh
python ../forecast/api.py
```

```sh
mvn -Dtest=ForecastIT test
```

[ForecastIT](src/test/java/com/example/parking/ForecastIT.java) 使用测试专用的 h2demo 配置，在随机本机端口启动 Spring Boot，创建独立 H2 内存库。它依次导入 01 建表、02 基础样例和 03 历史序列，适配 H2 事务语法，不加载预先生成的预测记录。Java 服务按车库上传数据，再从数据库读取预测数量并验证小程序的筛选请求。测试时的 CSV 位于临时目录。执行完成后 Java 服务及数据库自动关闭，手动启动的 Flask 可在第一个终端按 Ctrl+C 停止。

本地联调使用 Maven 3.9.11、JBR 25 和 Java 17 编译目标。三座演示车库各有 720 条历史记录。调用 `POST /admin/forecast/all-with-n?n=720` 后，Flask 收到三次请求并全部返回 HTTP 200。空预测表新增 2,160 条记录，每库覆盖 2024 年 7 月 1 日 00:00 至 7 月 30 日 23:00。按 7 月 1 日 09:00 查询，“演示园区”返回三座车库，“东门”返回一座。完整的三条筛选结果保存在测试生成的 `target/forecast-filter.json`。这次联调验证了传输、入库和查询，未测试原生 MySQL、微信客户端或真实停车场预测精度。

兼容性调整包括移除历史库名前缀、消除附近车库查询中的重复距离列，并以 TIMESTAMPADD 表达同一时间窗口。构建时显式启用 Lombok 注解处理。Maven 仍会报告旧版 Druid 依赖模型及 Commons IO 迁移警告。

### 使用独立 MySQL 演示库

[application.yml](src/main/resources/application.yml) 默认只监听 `127.0.0.1:8080`。需另备 JDK 17、Maven、隔离的 MySQL 测试库及匹配表结构，使用合成数据。数据库连接和密钥通过进程环境提供，勿写入版本库。

| 环境变量 | 用途 |
| --- | --- |
| `PARKING_DB_URL`、`PARKING_DB_USER`、`PARKING_DB_PASSWORD` | 默认连接本机 3306 端口的 parking 库，账号与密码必填。 |
| `PARKING_USER_JWT_SECRET`、`PARKING_ADMIN_JWT_SECRET` | 分别提供两个独立的本地测试签名密钥。 |
| `PARKING_PORT`、`PARKING_FORECAST_URL` | 应用端口和预测服务完整 URL，默认分别为 `8080` 和 `http://127.0.0.1:5000/forecast`。 |
| `PARKING_OSS_ENDPOINT`、`PARKING_OSS_BUCKET`、`PARKING_OSS_ACCESS_KEY_ID`、`PARKING_OSS_ACCESS_KEY_SECRET` | 对象存储适配器，未附带云端凭据。 |
| `PARKING_GLM_ENDPOINT`、`PARKING_GLM_AUTHORIZATION` | 对话适配器的完整地址及 Authorization 请求头。默认指向本机，未附带可用模型服务。 |

**仅限本地审阅。** 历史版本没有注册 JWT 拦截器，账户模块仍使用旧式密码摘要。公开整理版收窄了跨域来源，移除了联系方式、配置与请求日志中的敏感内容，并将对象存储上传异常改为不含服务端详情的错误。请勿直接部署到公网或接入真实用户数据。
