package com.henry.tools.controller;

import com.henry.tools.model.Salary;
import com.henry.tools.model.SalaryRequest;
import com.henry.tools.service.SalaryService;
import lombok.Data;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/salary")
public class SalaryController {
    private final SalaryService salaryService;

    public SalaryController(SalaryService salaryService) {
        this.salaryService = salaryService;
    }

    @PostMapping("/calculate")
    public Salary calculateSalary(@RequestBody SalaryRequest request) {
        return salaryService.calculateSalary(request);
    }
}
