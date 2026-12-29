# 千预千寻 · 伯明翰停车场历史序列

[parking_clean.csv](parking_clean.csv) 收录 30 个场库的 35,116 个有效观测点。每行代表某一场库在一个时刻的容量、已占用车位和可用车位。原始数据来自英国伯明翰，不能据此推断其他城市或当前的余位。

## 来源、署名与许可

Daniel Stolfi (2017). *Parking Birmingham* [Dataset]. UCI Machine Learning Repository. [DOI 10.24432/C51K5Z](https://doi.org/10.24432/C51K5Z)。

[UCI 数据集 #482](https://archive.ics.uci.edu/dataset/482/parking+birmingham) 标注 [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/)，并注明上游为 Birmingham City Council 发布的 NCP 停车场数据，适用 UK Open Government Licence。保留上游[来源链接](https://data.birmingham.gov.uk/dataset/birmingham-parking)。本目录中的 [uci482.zip](uci482.zip) 为 [UCI 下载文件](https://archive.ics.uci.edu/static/public/482/parking+birmingham.zip)的原样副本。

衍生数据由 c1519278237 整理，按 CC BY 4.0 提供。修改包括去重、剔除冲突或异常计数、调整列序、排序并计算空位。再分发时请保留来源、许可和变更说明。

## 字段与观测范围

| 字段 | 解释 |
| --- | --- |
| SystemCodeNumber | UCI 场库标识，按字符串处理 |
| LastUpdated | 原始时间，格式 `YYYY-MM-DD HH:MM:SS`。源文件未指定时区，保留到秒 |
| Capacity | 车位总数 |
| Occupancy | 已占用车位数，原文件为整数计数 |
| Available | 派生空位数，等于 `Capacity - Occupancy` |

清洗后最早时间为 2016-10-04 07:46:28，最晚为 2016-12-19 16:30:35。77 个自然日中有 73 天至少出现一条记录。各场库保留 88 至 1,307 个点。源文件没有空字段，但观测时间不连续，采样间隔也不固定。未插值、补零或更换年份。

例如，`BHMBCCMKT01` 容量为 577，清洗后保留 1,307 个时间点，覆盖 73 天，观测空位为 4 至 575。按时间回测时应让训练记录严格早于测试记录。相邻两行不一定相隔半小时。

## 清洗与核对

1. 从官方 `dataset.csv` 读取 35,717 行。按场库标识和秒级时间分组，同键相同容量及占用数仅保留一次，合并 216 条重复行。同键出现不同数值时整组排除，本版为 0 组。
2. 排除容量非正的 0 条、占用数为负的 12 条、占用数超过容量的 373 条。余下 35,116 行按场库和时间升序排列，输出 UTF-8、LF 换行的 CSV。
3. 独立对照历史项目包中的 30 个两列文件。首行只有在字段恰为 `LastUpdated,Occupancy` 时才视作表头。将 UCI 时间截到分钟，仅用于匹配。按场库、分钟、占用数逐项核对，并按每条记录的出现次数计数。历史包 39,306 行中匹配 35,717 行，覆盖全部官方记录。剩余 3,589 行的来源不能由此确认，未纳入清洗版。历史包不参与公开 CSV 的生成。

## 复现

使用 Python 3.10 或更高版本的标准库。在本目录任选一种命令执行。

```bash
# 离线，从随附 ZIP 重建 CSV
python rebuild.py

# 在线，重新下载并校验官方 ZIP 后重建
python rebuild.py --download

# 可选，仅有原项目包时进行本机核对
python rebuild.py --compare-legacy /path/to/qyqx.zip
```

脚本固定校验原始 ZIP 和包内 CSV 的 SHA-256。上游版本变化时会停止，避免混用数据版本。历史项目包无需放入仓库。

| 文件 | SHA-256 |
| --- | --- |
| uci482.zip | `af7d1b1b5bb85aa6cbf0e5212d06e76470a7fbe6c42c86ea01bf4c36d3a56ad8` |
| dataset.csv | `f1e28b9c697769a1a05cd20148241b60b1a73fee4907611163efc6fd9d12770a` |
| parking_clean.csv | `803f70bbe1819e334f0ddeb34ad360be0b21253c928c25c0b1067bd3eea0b03a` |
