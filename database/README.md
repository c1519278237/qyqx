# 千预千寻 · MySQL 8 演示库

原归档没有提供建表脚本。这套结构根据 [Java 实体](../backend/src/main/java/com/example/parking/pojo/entity)、[Mapper 与批量写入代码](../backend/src/main/java/com/example/parking/mapper)、[XML 查询](../backend/src/main/resources/mapper)推导。表名和字段对应现有接口，字段宽度、非空约束、精度、默认值、外键和索引是为本地演示选择的。所有样例均为合成数据。

## 初始化顺序

在隔离的 MySQL 8 实例中新建并选中一个 **utf8mb4 空库**，确保 Java 连接指向同一个库。使用 MySQL 8.0.16 或更新版本，让 CHECK 约束生效。若使用保留了 `carpark.` 限定名的历史版 Mapper，库名也要选 `carpark`，或先统一 Mapper 的库名。以下命令在当前目录启动的 MySQL 客户端内执行。

```sql
SELECT DATABASE();
SHOW TABLES;
SOURCE 01_schema.sql
SOURCE 02_seed.sql
SOURCE 03_history.sql
```

第一步先确认选中的库确实为空。脚本不创建或切换数据库，不删除表，也不覆盖同名记录。每个脚本只执行一次；遇到重名或约束错误请停止导入。MySQL 建表会隐式提交，测试重置时请另选新空库。

1. [01_schema.sql](01_schema.sql) 建立 10 张业务表。分页类 PageInfoHelper 不落库。
2. [02_seed.sql](02_seed.sql) 写入三座虚构车库、两条公告、两篇文章和八个功能入口。图标使用内嵌 SVG 数据 URI，名称与[小程序首页](../miniprogram/pages/parking/parking.js)的跳转分支一致。图标在不同微信基础库上的实际显示仍需验证。
3. [03_history.sql](03_history.sql) 导入三座演示车库各 720 个小时的合成空位记录。启动 Flask 和 Java 后，调用 `POST /admin/forecast/all-with-n?n=720` 一次生成预测。未执行预测时结果表为空。账号、管理员、反馈和车辆进出记录也保持为空，没有默认登录凭据、电话、车牌或真实定位。

## 数据约定

| 车库 ID | 地址关键词 | 总车位 | 演示余位 |
| --- | --- | ---: | ---: |
| 1 | 演示园区东门 | 120 | 36 |
| 2 | 演示园区西门 | 180 | 62 |
| 3 | 演示园区南门 | 240 | 115 |

- `parking_lot.left_num` 是固定展示值。历史采样和预测写入不会自动修改它。
- 历史记录写入 `parking(time, capacity, parking_lot_id)`，ID 自增。`time` 为本地 DATETIME，格式为 `yyyy-MM-dd HH:mm:ss`。若走 Java 的 `POST /admin/parking/insertData`，上传带表头的两列 CSV，字段顺序为时间、容量，日期改用 `yyyy/MM/dd HH:mm`，另传 `parkingLotId`。
- 预测结果写入 `parking_prediction(ds, yhat, yhat_lower, yhat_upper, probability, parking_lot_id)`，ID 自增。`ds` 也使用本地 DATETIME。Java 按区间相对位置计算 `probability`，不能据此推断真实停车成功率。上下界相等时位置为 NULL。新版表对 `(parking_lot_id, ds)` 强制唯一。重跑更新同一行。请在独立空库中使用新版建表脚本复现。旧版普通索引不能防重，若自行迁移，需先核对和处理重复记录，再加唯一约束并允许 `probability` 为空。
- 两张时序表分别按车库和时间建复合索引，历史表另建全局时间索引。`location` 按地址包含关系匹配，输入“演示园区”可匹配三座车库。地址查询使用前后通配符，普通前缀索引无法直接定位子串。

## 检查查询

```sql
SELECT id, address, total, left_num FROM parking_lot ORDER BY id;
SELECT COUNT(*) AS icons FROM t_feature_icon;
SELECT parking_lot_id, COUNT(*) AS samples, MIN(time), MAX(time)
FROM parking GROUP BY parking_lot_id;
SELECT parking_lot_id, COUNT(*) AS predictions, MIN(ds), MAX(ds)
FROM parking_prediction GROUP BY parking_lot_id;
```

可用 `GET /parking/details/1` 查车库、`GET /featureicon` 查入口、`GET /announcements` 查公告。预测数据导入后，使用 `GET /forecast/result/1` 查东库。小程序列表请求 `GET /forecast/resultAndSort`，传入 `location=演示园区`、预测范围内的 `arrivalTime`、`sortType=3`、`page=1`、`pageSize=10`。时间窗口包括指定时刻前后各 30 分钟。

已静态比对 10 个实体的所有持久化字段与八个入口名称。在 H2 2.1.214 的 MySQL 兼容模式中，使用独立内存库执行建表和样例写入，临时将 `START TRANSACTION` 换为 `SET AUTOCOMMIT FALSE`，另测了单条采样、预测入库和按车库关联查询。未在原生 MySQL 8 或完整客户端中实测。
