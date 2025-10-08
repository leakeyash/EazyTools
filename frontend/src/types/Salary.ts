export interface Salary {
  annualBonus: number;
  annualBonusAfterTax: number;
  netIncomeAnnual: number;
  netIncomeAnnualWithBonus: number;
  netIncomeAnnualWithHousingFund: number;
  netIncomeAnnualWithBonusAndHousingFund: number;
  monthlySalaries: MonthlySalary[];
}

export interface MonthlySalary {
  month: number;
  preTaxSalary: number;
  insuranceEmployeeTotal: number;
  housingFund: number;
  afterTaxSalary: number;
  taxAmount: number;
}

export interface SalaryRequest {
  preTaxSalary: number;
  annualBonus: number;
  cityName: string;
  housingFundPercentageEmployer: number;
  housingFundPercentageEmployee: number;
  deductionIds: number[];
}