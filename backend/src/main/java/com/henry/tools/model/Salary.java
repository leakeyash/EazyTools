package com.henry.tools.model;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class Salary {
    private double annualBonus;
    private double annualBonusAfterTax;

    public double getNetIncomeAnnual() {
        return monthlySalaries.stream().mapToDouble(MonthlySalary::getAfterTaxSalary).sum();
    }

    public double getNetIncomeAnnualWithHousingFund() {
        return monthlySalaries.stream().mapToDouble(MonthlySalary::getNetSalaryWithHousingFund).sum();
    }

    public double getTotalTaxAnnual() {
        return monthlySalaries.stream().mapToDouble(MonthlySalary::getTaxAmount).sum();
    }

    public double getNetIncomeAnnualWithBonus() {
        return getNetIncomeAnnual() + annualBonusAfterTax;
    }

    public double getNetIncomeAnnualWithBonusAndHousingFund() {
        return getNetIncomeAnnualWithHousingFund() + annualBonusAfterTax;
    }

    private List<MonthlySalary> monthlySalaries = new ArrayList<>();


}

