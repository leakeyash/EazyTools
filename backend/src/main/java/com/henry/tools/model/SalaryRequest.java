package com.henry.tools.model;

import lombok.Data;

import java.util.List;

@Data
public class SalaryRequest {
    private double preTaxSalary;
    private double annualBonus;
    private String cityName;
    private List<Integer> deductionIds;
}
