import React, { useState } from 'react';
import './SalaryCalculator.css';
import { salaryApi } from '../services/salaryApi';
import type { SalaryRequest, Salary } from '../types/Salary';

// 个税专项抵扣类型
interface DeductionTypes {
  childrenEducation: boolean;    // 子女教育
  elderlyCare: boolean;         // 赡养老人
  housingLoanInterest: boolean; // 住房贷款利息
  housingRent: boolean;         // 住房租金
  continuingEducation: boolean; // 继续教育
  childrenCare: boolean; //3岁以下婴幼儿照护
  medicalExpenses: boolean;     // 大病医疗
}

interface SalaryInputs {
  monthlyBasicSalary: number;     // 月基本工资
  yearEndBonus: number;           // 年终奖
  deductions: DeductionTypes;     // 专项抵扣
  city: string;                   // 城市
  companyHousingFundRate: number; // 公司公积金比例
  personalHousingFundRate: number; // 个人公积金比例
}

export const SalaryCalculator: React.FC = () => {
  const [inputs, setInputs] = useState<SalaryInputs>({
    monthlyBasicSalary: 15000,
    yearEndBonus: 30000,
    deductions: {
      childrenEducation: false,
      elderlyCare: false,
      housingLoanInterest: false,
      housingRent: true,
      continuingEducation: false,
      childrenCare: true,
      medicalExpenses: false,
    },
    city: '上海',
    companyHousingFundRate: 7,
    personalHousingFundRate: 7,
  });

  const [apiResult, setApiResult] = useState<Salary | null>(null);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const handleInputChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const { name, value } = e.target;
    setInputs(prev => ({
      ...prev,
      [name]: parseFloat(value) || 0
    }));
  };

  const handleSelectChange = (e: React.ChangeEvent<HTMLSelectElement>) => {
    const { name, value } = e.target;
    setInputs(prev => ({
      ...prev,
      [name]: value
    }));
  };

  const handleDeductionChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const { name, checked } = e.target;
    setInputs(prev => ({
      ...prev,
      deductions: {
        ...prev.deductions,
        [name]: checked
      }
    }));
  };

  // 将专项抵扣转换为API需要的ID数组
  const getDeductionIds = (deductions: DeductionTypes): number[] => {
    const deductionMap: Record<string, number> = {
      childrenEducation: 1,
      childrenCare: 2,
      continuingEducation: 3,
      housingLoanInterest: 4,
      housingRent: 5,
      elderlyCare: 6
    };

    return Object.entries(deductions)
      .filter(([, enabled]) => enabled)
      .map(([key]) => deductionMap[key])
      .filter(id => id !== undefined);
  };

  const handleCalculate = async () => {
    setIsLoading(true);
    setError(null);
    setApiResult(null);

    try {
      const salaryRequest: SalaryRequest = {
        preTaxSalary: inputs.monthlyBasicSalary,
        annualBonus: inputs.yearEndBonus,
        cityName: inputs.city,
        housingFundPercentageEmployer: inputs.companyHousingFundRate/100,
        housingFundPercentageEmployee: inputs.personalHousingFundRate/100,
        deductionIds: getDeductionIds(inputs.deductions),
      };

      const result = await salaryApi.create(salaryRequest);
      setApiResult(result);
    } catch (err) {
      setError(err instanceof Error ? err.message : '计算失败，请重试');
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className="salary-calculator">
      <h2>工资计算器</h2>
      
      <div className="calculator-inputs">
        <div className="input-group">
          <h3>基本信息</h3>
          <div className="input-field">
            <label>月基本工资</label>
            <input
              type="number"
              name="monthlyBasicSalary"
              value={inputs.monthlyBasicSalary}
              onChange={handleInputChange}
            />
          </div>
          <div className="input-field">
            <label>年终奖</label>
            <input
              type="number"
              name="yearEndBonus"
              value={inputs.yearEndBonus}
              onChange={handleInputChange}
            />
          </div>
          <div className="input-field">
            <label>所在城市</label>
            <select
              name="city"
              value={inputs.city}
              onChange={handleSelectChange}
            >
              <option value="上海">上海</option>
              <option value="广州">广州</option>
            </select>
          </div>
        </div>

        <div className="input-group">
          <h3>个税专项抵扣</h3>
          <div className="checkbox-group">
            <label className="checkbox-label">
              <input
                type="checkbox"
                name="childrenEducation"
                checked={inputs.deductions.childrenEducation}
                onChange={handleDeductionChange}
              />
              <span>子女教育 (1000元/月)</span>
            </label>
            <label className="checkbox-label">
              <input
                type="checkbox"
                name="childrenCare"
                checked={inputs.deductions.childrenCare}
                onChange={handleDeductionChange}
              />
              <span>3岁以下婴幼儿照护 (1000元/月)</span>
            </label>
            <label className="checkbox-label">
              <input
                type="checkbox"
                name="continuingEducation"
                checked={inputs.deductions.continuingEducation}
                onChange={handleDeductionChange}
              />
              <span>继续教育 (400元/月)</span>
            </label>
            <label className="checkbox-label">
              <input
                type="checkbox"
                name="housingLoanInterest"
                checked={inputs.deductions.housingLoanInterest}
                onChange={handleDeductionChange}
              />
              <span>住房贷款利息 (1000元/月)</span>
            </label>
            <label className="checkbox-label">
              <input
                type="checkbox"
                name="housingRent"
                checked={inputs.deductions.housingRent}
                onChange={handleDeductionChange}
              />
              <span>住房租金 (1500元/月)</span>
            </label>
            <label className="checkbox-label">
              <input
                type="checkbox"
                name="elderlyCare"
                checked={inputs.deductions.elderlyCare}
                onChange={handleDeductionChange}
              />
              <span>赡养老人 (2000元/月)</span>
            </label>
          </div>
        </div>

        <div className="input-group">
          <h3>公积金设置</h3>
          <div className="input-field">
            <label>公司公积金比例 (%)</label>
            <input
              type="number"
              name="companyHousingFundRate"
              value={inputs.companyHousingFundRate}
              onChange={handleInputChange}
              step="0.1"
              min="0"
              max="12"
            />
          </div>
          <div className="input-field">
            <label>个人公积金比例 (%)</label>
            <input
              type="number"
              name="personalHousingFundRate"
              value={inputs.personalHousingFundRate}
              onChange={handleInputChange}
              step="0.1"
              min="0"
              max="12"
            />
          </div>
        </div>
      </div>

      <div className="calculate-section">
        <button 
          className="calculate-btn"
          onClick={handleCalculate}
          disabled={isLoading}
        >
          {isLoading ? '计算中...' : '计算工资'}
        </button>
        
        {error && (
          <div className="error-message">
            {error}
          </div>
        )}
      </div>

      {apiResult && (
        <div className="api-results">
          <h3>API计算结果</h3>
          <div className="api-summary">
            <div className="summary-item">
              <label>年度净收入：</label>
              <span>{apiResult.netIncomeAnnual.toFixed(2)}</span>
            </div>
            <div className="summary-item">
              <label>年度净收入（含年终奖）：</label>
              <span>{apiResult.netIncomeAnnualWithBonus.toFixed(2)}</span>
            </div>
            <div className="summary-item">
              <label>年度净收入（含公积金）：</label>
              <span>{apiResult.netIncomeAnnualWithHousingFund.toFixed(2)}</span>
            </div>
            <div className="summary-item">
              <label>年度净收入（含年终奖和公积金）：</label>
              <span>{apiResult.netIncomeAnnualWithBonusAndHousingFund.toFixed(2)}</span>
            </div>
          </div>
          
          <div className="table-container">
            <h4>月度明细（API结果）</h4>
            <table>
              <thead>
                <tr>
                  <th>月份</th>
                  <th>税前工资</th>
                  <th>社保</th>
                  <th>公积金</th>
                  <th>个税</th>
                  <th>税后工资</th>
                </tr>
              </thead>
              <tbody>
                {apiResult.monthlySalaries.map(month => (
                  <tr key={month.month}>
                    <td>{month.month}月</td>
                    <td>{month.preTaxSalary.toFixed(2)}</td>
                    <td>{month.insuranceEmployeeTotal.toFixed(2)}</td>
                    <td>{month.housingFund.toFixed(2)}</td>
                    <td>{month.taxAmount.toFixed(2)}</td>
                    <td>{month.afterTaxSalary.toFixed(2)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </div>
  );
};