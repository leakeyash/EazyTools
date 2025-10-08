package com.henry.tools.model;

import lombok.Data;

@Data
public class MonthlySalary {
    private int month;
    private double housingFundEmployer;
    private double housingFundEmployee;
    private double preTaxSalary;
    private double afterTaxSalary;
    private double insuranceEmployerTotal;
    private double insuranceEmployeeTotal;
    private double netSalaryWithHousingFund;
    private double taxAmount;
    private Insurance insuranceEmployer;
    private Insurance insuranceEmployee;

    public double getInsuranceEmployerTotal() {
        return insuranceEmployer.getTotal();
    }

    public double getInsuranceEmployeeTotal() {
        return insuranceEmployee.getTotal();
    }
    public double getHousingFund() {
        return housingFundEmployer + housingFundEmployee;
    }

    public double getNetSalaryWithHousingFund() {
        return afterTaxSalary + housingFundEmployer + housingFundEmployee;
    }
}
