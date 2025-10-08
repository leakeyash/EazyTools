package com.henry.tools.model;

import lombok.Data;

import java.util.List;

@Data
public class SalaryRequest {
    private double preTaxSalary;
    private double annualBonus;
    private String cityName;
    private double housingFundPercentageEmployer;
    private double housingFundPercentageEmployee;
    private List<Integer> deductionIds;
}
