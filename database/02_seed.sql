-- Synthetic UI fixtures for a fresh schema. Run once, before loading time series.
-- No logins, devices, plate numbers, telephone numbers or coordinates.
START TRANSACTION;

INSERT INTO parking_lot
  (id, park_uuid, name, park_type, city_name, area_name, address,
   total, left_num, price, price_unit, price_desc, is_destine, timezone_id,
   update_time, park_status, payment, opening_times, height)
VALUES
  (1, 'demo-lot-01', '演示园区东库', '地面', '示例市', '演示区', '演示园区东门',
   120, 36, 3.00, '元/时', '示例费率，每小时 3 元', '0', 'Asia/Shanghai',
   '2025-01-01 08:00:00', '开放', '模拟支付', '全天开放', NULL),
  (2, 'demo-lot-02', '演示园区西库', '地下', '示例市', '演示区', '演示园区西门',
   180, 62, 5.00, '元/时', '示例费率，每小时 5 元', '0', 'Asia/Shanghai',
   '2025-01-01 08:00:00', '开放', '模拟支付', '06:00–23:00', 2.10),
  (3, 'demo-lot-03', '演示园区南库', '立体', '示例市', '演示区', '演示园区南门',
   240, 115, 4.00, '元/时', '示例费率，每小时 4 元', '0', 'Asia/Shanghai',
   '2025-01-01 08:00:00', '开放', '模拟支付', '全天开放', 2.00);

INSERT INTO announcement (id, title, content, create_time, update_time) VALUES
  (1, '如何查询演示车库', '目的地填写“演示园区”，选择预测样例覆盖的时间。填写“东门”可以只查看东库。', '2025-01-01 08:00:00', '2025-01-01 08:00:00'),
  (2, '关于样例数据', '车库、余位、价格和预测记录仅用于展示页面，不能用于真实出行、预约或付费。', '2025-01-01 09:00:00', '2025-01-01 09:00:00');

INSERT INTO car_life_articles (id, title, content, create_time) VALUES
  (1, '为什么选择到达时间', '查询会在所填时刻的前后各取 30 分钟。若列表为空，可核对目的地及样例时间范围。', '2025-01-01 08:00:00'),
  (2, '如何理解车库余位', '列表中的剩余数和总数来自车库资料。历史采样和预测结果分别存放，页面展示的余位不会自动随预测变化。', '2025-01-01 09:00:00');

-- Names are navigation keys in miniprogram/pages/parking/parking.js.
-- Inline SVG symbols are local demo artwork; there is no external image service.
INSERT INTO t_feature_icon (id, name, icon_path, create_time, update_time) VALUES
  (1, '开具发票', 'data:image/svg+xml,%3Csvg%20xmlns%3D%22http%3A%2F%2Fwww.w3.org%2F2000%2Fsvg%22%20viewBox%3D%220%200%2032%2032%22%3E%3Cpath%20d%3D%22M7%205H25V27L22%2025%2019%2027%2016%2025%2013%2027%2010%2025%207%2027ZM11%2011H21M11%2016H18%22%20fill%3D%22none%22%20stroke%3D%22%232858cb%22%20stroke-width%3D%222%22%20stroke-linejoin%3D%22round%22%20stroke-linecap%3D%22round%22%2F%3E%3C%2Fsvg%3E', '2025-01-01 08:00:00', '2025-01-01 08:00:00'),
  (2, '停车缴费', 'data:image/svg+xml,%3Csvg%20xmlns%3D%22http%3A%2F%2Fwww.w3.org%2F2000%2Fsvg%22%20viewBox%3D%220%200%2032%2032%22%3E%3Cpath%20d%3D%22M4%208H28V24H4ZM4%2013H28M9%2019H14%22%20fill%3D%22none%22%20stroke%3D%22%232858cb%22%20stroke-width%3D%222%22%20stroke-linejoin%3D%22round%22%20stroke-linecap%3D%22round%22%2F%3E%3C%2Fsvg%3E', '2025-01-01 08:00:00', '2025-01-01 08:00:00'),
  (3, '客户服务', 'data:image/svg+xml,%3Csvg%20xmlns%3D%22http%3A%2F%2Fwww.w3.org%2F2000%2Fsvg%22%20viewBox%3D%220%200%2032%2032%22%3E%3Cpath%20d%3D%22M6%2020V15A10%2010%200%200%201%2026%2015V22Q26%2027%2019%2027H16M6%2015H10V22H6ZM26%2015H22V22H26%22%20fill%3D%22none%22%20stroke%3D%22%232858cb%22%20stroke-width%3D%222%22%20stroke-linejoin%3D%22round%22%20stroke-linecap%3D%22round%22%2F%3E%3C%2Fsvg%3E', '2025-01-01 08:00:00', '2025-01-01 08:00:00'),
  (4, '我的卡券', 'data:image/svg+xml,%3Csvg%20xmlns%3D%22http%3A%2F%2Fwww.w3.org%2F2000%2Fsvg%22%20viewBox%3D%220%200%2032%2032%22%3E%3Cpath%20d%3D%22M4%208H28V13A3%203%200%200%200%2028%2019V24H4V19A3%203%200%200%200%204%2013ZM20%209V12M20%2015V17M20%2020V23%22%20fill%3D%22none%22%20stroke%3D%22%232858cb%22%20stroke-width%3D%222%22%20stroke-linejoin%3D%22round%22%20stroke-linecap%3D%22round%22%2F%3E%3C%2Fsvg%3E', '2025-01-01 08:00:00', '2025-01-01 08:00:00'),
  (5, '车位预约', 'data:image/svg+xml,%3Csvg%20xmlns%3D%22http%3A%2F%2Fwww.w3.org%2F2000%2Fsvg%22%20viewBox%3D%220%200%2032%2032%22%3E%3Cpath%20d%3D%22M5%208H27V27H5ZM5%2014H27M10%205V11M22%205V11M12%2020L15%2023%2021%2017%22%20fill%3D%22none%22%20stroke%3D%22%232858cb%22%20stroke-width%3D%222%22%20stroke-linejoin%3D%22round%22%20stroke-linecap%3D%22round%22%2F%3E%3C%2Fsvg%3E', '2025-01-01 08:00:00', '2025-01-01 08:00:00'),
  (6, '月卡购买', 'data:image/svg+xml,%3Csvg%20xmlns%3D%22http%3A%2F%2Fwww.w3.org%2F2000%2Fsvg%22%20viewBox%3D%220%200%2032%2032%22%3E%3Cpath%20d%3D%22M4%207H28V25H4ZM19%2011A6%206%200%201%200%2022%2020A7%207%200%200%201%2019%2011Z%22%20fill%3D%22none%22%20stroke%3D%22%232858cb%22%20stroke-width%3D%222%22%20stroke-linejoin%3D%22round%22%20stroke-linecap%3D%22round%22%2F%3E%3C%2Fsvg%3E', '2025-01-01 08:00:00', '2025-01-01 08:00:00'),
  (7, '车生活', 'data:image/svg+xml,%3Csvg%20xmlns%3D%22http%3A%2F%2Fwww.w3.org%2F2000%2Fsvg%22%20viewBox%3D%220%200%2032%2032%22%3E%3Cpath%20d%3D%22M6%2023V15L10%208H22L26%2015V23ZM6%2015H26M9%2019H11M21%2019H23M9%2024V26M23%2024V26%22%20fill%3D%22none%22%20stroke%3D%22%232858cb%22%20stroke-width%3D%222%22%20stroke-linejoin%3D%22round%22%20stroke-linecap%3D%22round%22%2F%3E%3C%2Fsvg%3E', '2025-01-01 08:00:00', '2025-01-01 08:00:00'),
  (8, '挪车', 'data:image/svg+xml,%3Csvg%20xmlns%3D%22http%3A%2F%2Fwww.w3.org%2F2000%2Fsvg%22%20viewBox%3D%220%200%2032%2032%22%3E%3Cpath%20d%3D%22M5%2011H26L21%206M27%2021H6L11%2026%22%20fill%3D%22none%22%20stroke%3D%22%232858cb%22%20stroke-width%3D%222%22%20stroke-linejoin%3D%22round%22%20stroke-linecap%3D%22round%22%2F%3E%3C%2Fsvg%3E', '2025-01-01 08:00:00', '2025-01-01 08:00:00');

COMMIT;
