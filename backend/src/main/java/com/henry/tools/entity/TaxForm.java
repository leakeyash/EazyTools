package com.henry.tools.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "tax_form")
@Getter
@Setter
public class TaxForm {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private double salary;
    private double deductions;
    private double taxAmount;
}
