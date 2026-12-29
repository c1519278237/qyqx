# 千预千寻 · 出行停车辅助系统

[项目实录与交互回测](https://c1519278237.github.io/projects/parking/) · [c1519278237](https://github.com/c1519278237) · 2023 年国家级大学生创新训练项目

司机在出发前填入目的地和到达时间，小程序请求候选车库。后端提前按车库生成时间序列预测，查询时直接读取到达时刻前后 30 分钟的记录，避免每次请求都训练模型。

## 技术架构

批处理与司机查询依靠预测表交接，Flask 不访问业务库。司机端、车库管理和模型服务各自使用独立的输入输出。Java 在请求内构造 CSV，校验 Flask 返回的四列 TSV 与连续 720 个小时。全部车库通过校验后，按车库与时刻唯一键在一个事务内写入。重跑更新已有预测，需使用[新版表结构或旧库升级工具](database/)。

![车位查询和按车库批量预测的技术架构](website/architecture.svg)

| 代码 | 技术与职责 |
| --- | --- |
| [微信小程序](miniprogram/) | JavaScript、WXML、WXSS、Vant Weapp。目的地、到达时间、车库列表和附近车库。 |
| [管理端](admin/) | Vue 2.7、Vuex、Vue Router、Element UI、Axios、ECharts。注册、登录、分页车库列表。 |
| [业务后端](backend/) | Java 17、Spring Boot 2.7、RestTemplate、MyBatis-Plus、Druid、MySQL 8、PageHelper。历史导入、任务编排、预测落库与筛选。 |
| [预测服务](forecast/) | Python、Flask、pandas、NumPy、Prophet。输入单个场库的时间序列，输出未来 720 小时的点估计与区间。 |
| [数据库](database/) | 根据实体与 Mapper 复原 10 张表。三座演示车库及 2,160 条合成历史，与公开观测分开。 |
| [历史数据](data/) | UCI Parking Birmingham 的校验、去重、异常检查与空位换算。提供原始公开副本及离线重建脚本。 |
| [项目官网](website/index.html) | 可本地打开的项目介绍和[小程序演示片段](website/video.mp4)。 |

## 实现架构

![预测与到达查询的实现时序，包含批量取数、拟合、写回与查询](website/implementation.svg)

预测先按车库落库，查询只读取现有结果。管理后台的车库列表和批处理调用分开。小程序复原版分别显示预计余位、车库记录余位与总容量，负数和超容量值标为越界，缺失评分显示“暂无”。历史演示片段保留当年的界面。

## 最短复现路径

在仓库根目录使用独立的 Python 3.11 环境，运行以下命令。数据重建默认读取仓库内已校验的 UCI 压缩包。

```sh
python -m pip install -r forecast/requirements.txt
python data/rebuild.py
python -m pytest -q forecast
python forecast/backtest.py
node --test miniprogram/tests/forecast-view.test.cjs
```

最后一项使用 Node.js 18 或更新版本验证小程序的字段映射与请求参数。若要复现 Java 与 Python 的实际请求，在第一个终端运行 `python forecast/api.py`，在第二个终端执行以下命令。需要 JDK 17 和 Maven，首次构建会获取依赖。

```sh
cd backend
mvn "-Dtest=ForecastIT,ForecastCodecTest" test
```

测试在本机随机端口启动 Spring Boot，使用独立 H2 内存库。实测三个车库的预测全部写入，按“演示园区”筛选返回三条，按“东门”筛选返回一条。[示例响应](forecast/example-response.json)仅含合成车库。同时提交两个批次后，2,160 条预测保留原编号。区间抽样有波动，重跑数值可以变化。集成测试退出后，临时数据库随之关闭。

![本地 Vue 管理端读取三座演示车库](website/garage.png)

管理端已完成生产构建，并在本地对接 Spring Boot 与临时 H2，通过测试账号注册、登录和车库列表查询。需要常驻数据库时，按[初始化说明](database/)和[后端环境配置](backend/)使用独立的 MySQL 测试库。微信真机尚未验证。

## 原生 MySQL 与浏览器查询

在 Windows x64 上解压 [MySQL Community Server 8.4 的 ZIP 版](https://dev.mysql.com/downloads/mysql/8.4.html)，准备好上文的 Python 依赖、JDK 与 Maven。在仓库根目录运行以下命令，替换 MySQL 解压目录即可。无需启动已有数据库或 Flask 服务。

```powershell
python database/mysql_demo.py --mysql-home "D:\tools\mysql-8.4.13.1-winx64" --view-seconds 120
```

看到 `Query demo` 后，在浏览器打开其后的本机地址。这个[网页](backend/src/main/resources/static/availability.html)和小程序请求同一查询接口。默认 2024 年 7 月 1 日 09:00，“演示园区”返回 3 条，“东门”返回 1 条。09:30 园区返回 6 条，三个车库各列出相邻两个整点。页面分开显示模型预计余位、样例记录余位和总容量。

实测 [MySQL 临时实例](database/mysql_demo.py) 和 Spring Boot、Flask、Prophet 联调通过。完成查询演示后，测试会验证历史不足的失败分支并退出。[隔离方式和验证范围](database/README.md#原生-mysql-隔离测试)。

## 按时间回测

2016 年 12 月 13 日之前逐库拟合，12 月 13 至 19 日保留作测试。30 个场库中，28 个在两段都有观测。以下是 3,264 个观测点的平均绝对误差，单位为车位，越低越好。

| 方案 | 平均绝对误差 |
| --- | ---: |
| 上周同期，缺测时用训练末值 | 72.003 |
| Prophet 线性趋势 | 96.665 |
| 训练期最后一次读数 | 236.697 |

在这周的 28 个车库中，Prophet 在 4 个车库优于上周同期法。价格、距离和车位功能是推荐设计考虑的因素，历史服务没有完成三者的联合排序。旧字段 probability 表示点预测在区间内的相对位置，不能当作停车成功概率。

[每个场库的误差](forecast/metrics.json) · [逐点预测及观测](forecast/holdout.csv) · [数据出处与许可](data/README.md)

## 整理范围

本仓库由 [c1519278237](https://github.com/c1519278237) 从项目归档整理。保留核心业务代码，补充本地配置、建表脚本、合成样例、集成测试和回测。未引入旧仓库历史、密钥、账号数据、原始后台快照和构建产物。小程序中的部分旧菜单、管理页和历史接口仍属示例，详见各模块说明。旧版身份校验和密码存储方式仅适用于隔离演示，请勿接入真实用户或将服务直接开放到公网。

停车数据来自 Daniel Stolfi 的 [Parking Birmingham](https://doi.org/10.24432/C51K5Z)，原始信息由 Birmingham City Council 提供。数据及其衍生表按 [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/) 署名。依赖和第三方组件遵循各自的许可。
