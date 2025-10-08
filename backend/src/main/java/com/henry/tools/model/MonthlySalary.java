package com.henry.tools.model;

import lombok.Data;

@Data
public class MonthlySalary {
    private double housingFundEmployer;
    private double housingFundEmployee;
    private double preTaxSalary;
    private double afterTaxSalary;
    private double insuranceEmployerTotal;
    private double insuranceEmployeeTotal;
    private double netTotalSalary;
    private double taxTotalAmount;
    private Insurance insuranceEmployer;
    private Insurance insuranceEmployee;

    public double getInsuranceEmployerTotal() {
        return insuranceEmployer.getTotal();
    }

    public double getInsuranceEmployeeTotal() {
        return insuranceEmployee.getTotal();
    }

    public double getNetTotalSalary() {
        return afterTaxSalary + housingFundEmployer + housingFundEmployee;
    }
}
