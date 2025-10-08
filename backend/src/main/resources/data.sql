INSERT INTO city (name, base_social_security, base_housing_fund) VALUES
('北京', 5360, 2300),
('上海', 5975, 2300),
('广州', 2100, 2100),
('深圳', 2200, 2200),
('杭州', 3054, 2300);

INSERT INTO tax_deduction (name, amount, description) VALUES
('子女教育', 1000, '每月专项附加扣除'),
('3岁以下婴幼儿照护', 1000, '每月专项附加扣除'),
('继续教育', 400, '每月专项附加扣除'),
('住房贷款利息', 1000, '每月专项附加扣除'),
('住房租金', 1500, '每月专项附加扣除'),
('赡养老人', 2000, '每月专项附加扣除');

INSERT INTO tax_form (salary, deductions, tax_amount) VALUES
(10000, 2500, 800),
(15000, 3500, 1800);

INSERT INTO social_insurance_type (name, city_name, base_lower, base_upper, employer_ratio, employee_ratio) VALUES
('养老保险', '上海', 7460, 37302, 0.16, 0.08),
('医疗生育保险', '上海', 7460, 37302, 0.09, 0.02),
('失业保险', '上海', 7460, 37302, 0.005, 0.005),
('工伤保险', '上海', 7460, 37302, 0.0016, 0.0),
('养老保险', '广州', 5500, 27501, 0.16, 0.08),
('医疗生育保险', '广州', 6236, 31179, 0.0535, 0.02),
('失业保险', '广州', 2300, 39579, 0.008, 0.002),
('工伤保险', '广州', 2300, 39579, 0.004, 0.0);

INSERT INTO housing_fund (city_name, base_lower, base_upper, employer_ratio, employee_ratio) VALUES
('上海', 2690, 37302, 0.12, 0.12),
('广州', 2500, 39828, 0.08, 0.12);
