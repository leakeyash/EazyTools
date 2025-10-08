package com.henry.tools.model;

import lombok.Data;

import java.util.HashMap;
import java.util.Map;

@Data
public class Salary {
    private Map<Integer,MonthlySalary> monthlySalaryMap = new HashMap<>();
}

