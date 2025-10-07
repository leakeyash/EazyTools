import React, { useState, useMemo } from 'react';
import './SalaryCalculator.css';

interface SalaryInputs {
  monthlyGross: number;
  insuranceBase: number;
  pensionRate: number;
  medicalRate: number;
  unemploymentRate: number;
  housingFundRate: number;
  deductions: number;
  yearEndBonus: number;
}

interface MonthlyCalculation {
  month: number;
  grossSalary: number;
  socialInsurance: number;
  housingFund: number;
  taxableIncome: number;
  tax: number;
  netSalary: number;
}

const DEFAULT_RATES = {
  pensionRate: 8,
  medicalRate: 2,
  unemploymentRate: 0.5,
  housingFundRate: 12,
};

const calculateMonthlyTax = (taxableIncome: number): number => {
  const annualTaxableIncome = taxableIncome * 12;
  let tax = 0;

  if (annualTaxableIncome <= 36000) {
    tax = annualTaxableIncome * 0.03;
  } else if (annualTaxableIncome <= 144000) {
    tax = annualTaxableIncome * 0.1 - 2520;
  } else if (annualTaxableIncome <= 300000) {
    tax = annualTaxableIncome * 0.2 - 16920;
  } else if (annualTaxableIncome <= 420000) {
    tax = annualTaxableIncome * 0.25 - 31920;
  } else if (annualTaxableIncome <= 660000) {
    tax = annualTaxableIncome * 0.3 - 52920;
  } else if (annualTaxableIncome <= 960000) {
    tax = annualTaxableIncome * 0.35 - 85920;
  } else {
    tax = annualTaxableIncome * 0.45 - 181920;
  }

  return tax / 12;
};

const calculateBonusTax = (bonus: number): number => {
  if (bonus <= 3000) {
    return bonus * 0.03;
  } else if (bonus <= 12000) {
    return bonus * 0.1 - 210;
  } else if (bonus <= 25000) {
    return bonus * 0.2 - 1410;
  } else if (bonus <= 35000) {
    return bonus * 0.25 - 2660;
  } else if (bonus <= 55000) {
    return bonus * 0.3 - 4410;
  } else if (bonus <= 80000) {
    return bonus * 0.35 - 7160;
  } else {
    return bonus * 0.45 - 15160;
  }
};

export const SalaryCalculator: React.FC = () => {
  const [inputs, setInputs] = useState<SalaryInputs>({
    monthlyGross: 20000,
    insuranceBase: 20000,
    ...DEFAULT_RATES,
    deductions: 1000,
    yearEndBonus: 20000,
  });

  const handleInputChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const { name, value } = e.target;
    setInputs(prev => ({
      ...prev,
      [name]: parseFloat(value) || 0
    }));
  };

  const calculations = useMemo(() => {
    const months: MonthlyCalculation[] = [];
    let annualNetSalary = 0;

    // Calculate monthly amounts
    for (let month = 1; month <= 12; month++) {
      const socialInsurance = inputs.insuranceBase * 
        (inputs.pensionRate + inputs.medicalRate + inputs.unemploymentRate) / 100;
      
      const housingFund = inputs.insuranceBase * inputs.housingFundRate / 100;
      
      const taxableIncome = inputs.monthlyGross - socialInsurance - housingFund - inputs.deductions;
      const tax = calculateMonthlyTax(taxableIncome);
      const netSalary = taxableIncome - tax;

      months.push({
        month,
        grossSalary: inputs.monthlyGross,
        socialInsurance,
        housingFund,
        taxableIncome,
        tax,
        netSalary,
      });

      annualNetSalary += netSalary;
    }

    // Add year-end bonus
    if (inputs.yearEndBonus > 0) {
      const bonusTax = calculateBonusTax(inputs.yearEndBonus);
      annualNetSalary += inputs.yearEndBonus - bonusTax;
    }

    return {
      months,
      annualNetSalary,
      yearEndBonusAfterTax: inputs.yearEndBonus - calculateBonusTax(inputs.yearEndBonus),
    };
  }, [inputs]);

  return (
    <div className="salary-calculator">
      <h2>工资计算器</h2>
      
      <div className="calculator-inputs">
        <div className="input-group">
          <h3>基本信息</h3>
          <div className="input-field">
            <label>月工资总额</label>
            <input
              type="number"
              name="monthlyGross"
              value={inputs.monthlyGross}
              onChange={handleInputChange}
            />
          </div>
          <div className="input-field">
            <label>五险一金基数</label>
            <input
              type="number"
              name="insuranceBase"
              value={inputs.insuranceBase}
              onChange={handleInputChange}
            />
          </div>
          <div className="input-field">
            <label>专项附加扣除</label>
            <input
              type="number"
              name="deductions"
              value={inputs.deductions}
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
        </div>

        <div className="input-group">
          <h3>费率设置</h3>
          <div className="input-field">
            <label>养老保险费率 (%)</label>
            <input
              type="number"
              name="pensionRate"
              value={inputs.pensionRate}
              onChange={handleInputChange}
              step="0.1"
            />
          </div>
          <div className="input-field">
            <label>医疗保险费率 (%)</label>
            <input
              type="number"
              name="medicalRate"
              value={inputs.medicalRate}
              onChange={handleInputChange}
              step="0.1"
            />
          </div>
          <div className="input-field">
            <label>失业保险费率 (%)</label>
            <input
              type="number"
              name="unemploymentRate"
              value={inputs.unemploymentRate}
              onChange={handleInputChange}
              step="0.1"
            />
          </div>
          <div className="input-field">
            <label>公积金费率 (%)</label>
            <input
              type="number"
              name="housingFundRate"
              value={inputs.housingFundRate}
              onChange={handleInputChange}
              step="0.1"
            />
          </div>
        </div>
      </div>

      <div className="calculation-results">
        <h3>月度明细</h3>
        <div className="table-container">
          <table>
            <thead>
              <tr>
                <th>月份</th>
                <th>税前工资</th>
                <th>五险</th>
                <th>公积金</th>
                <th>应纳税所得额</th>
                <th>个人所得税</th>
                <th>实发工资</th>
              </tr>
            </thead>
            <tbody>
              {calculations.months.map(month => (
                <tr key={month.month}>
                  <td>{month.month}月</td>
                  <td>{month.grossSalary.toFixed(2)}</td>
                  <td>{month.socialInsurance.toFixed(2)}</td>
                  <td>{month.housingFund.toFixed(2)}</td>
                  <td>{month.taxableIncome.toFixed(2)}</td>
                  <td>{month.tax.toFixed(2)}</td>
                  <td>{month.netSalary.toFixed(2)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>

        <div className="annual-summary">
          <h3>年度总结</h3>
          <div className="summary-item">
            <label>年终奖税后：</label>
            <span>{calculations.yearEndBonusAfterTax.toFixed(2)}</span>
          </div>
          <div className="summary-item">
            <label>年度总收入(税后)：</label>
            <span>{calculations.annualNetSalary.toFixed(2)}</span>
          </div>
        </div>
      </div>
    </div>
  );
};