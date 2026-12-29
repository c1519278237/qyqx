# 车位预测与复盘

## 运行接口

在仓库根目录安装 `forecast/requirements.txt`，运行 `python forecast/api.py`。服务默认只监听本机 5000 端口。

```sh
curl -F "file=@forecast/sample.csv" http://127.0.0.1:5000/forecast -o forecast.tsv
```

请求采用无表头的 UTF-8 CSV，每行形如 `2024/06/01 00:00,103`。每次只传一个车库。示例由 [demo.py](demo.py) 固定随机种子生成，与 [03_history.sql](../database/03_history.sql) 中东库记录相同。使用 `python forecast/demo.py` 可重新生成这两个文件。总容量为 120、180 和 240，按工作日、时段与固定种子波动构造余位，范围限定在 0 到总容量之间。

Flask 在内存中读取文件，检查重复时刻、负数、非整数和无效日期，按时间正序拟合。返回带表头的 TSV，列为 ds、yhat、yhat_lower、yhat_upper。首行时间是历史最后一个时刻再加一小时，共 720 行。由于线性趋势没有容量边界，点估计或区间可能越界。预测区间具有抽样波动。

从项目的单文件 fbprophet 服务迁移到 prophet。保留线性趋势、changepoint_prior_scale 0.15、changepoint_range 1、interval_width 0.6。移除不参与线性增长计算的 cap 和 floor，使用小写小时频率，避免同名文件上传时相互覆盖。旧包中其他 60 小时试验脚本未混入此服务。

## 真实观测的独立回测

运行 `python forecast/backtest.py`。脚本直接在原采样时刻评估同一模型，不通过 720 小时等间隔接口。具体做法如下。

1. 读取[清洗后的官方停车数据](../data/)。建模目标是空位总数，即容量减去已占用车位。时间沿用数据集原始记录。
2. 以 2016-12-13 00:00 切分，之前的数据按车库分别拟合。固定训练数据，逐点预测至 2016-12-20 00:00 之前。BHMBRTARC01 缺少训练数据，NIA North 缺少留出期观测，均跳过。
3. 用最后一次训练读数，以及上一周同一时刻前后 15 分钟内最接近的训练读数作对照。后者命中 3,111 次，另 153 次使用训练末值。无插值，无测试期滚动更新。Prophet 关闭区间采样，只比较点预测。
4. [逐点明细](holdout.csv) 中 y 为实测空位，prophet、last 和 weekly 为三种预测，week_available 表示能否找到上周同期记录。[汇总](metrics.json)按观测点加权计算绝对误差均值，另列每个车库的误差。容量大的车库会产生更大的绝对差值。

一次留出周的结果只描述这一时段。进一步评估可以增加滚动窗口，在每个窗口内固定预测提前量，按车库容量分层并检查预测区间的覆盖率。

数据与派生回测表使用 [UCI Parking Birmingham](https://doi.org/10.24432/C51K5Z) 的观测，遵循 [数据目录中的许可与署名说明](../data/README.md)。
