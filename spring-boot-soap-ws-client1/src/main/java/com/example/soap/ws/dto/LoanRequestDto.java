package com.example.soap.ws.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class LoanRequestDto {
    @NotBlank
    private String customerName;
    @NotNull @Min(0) @Max(120)
    private Integer age;
    @NotNull @Min(0)
    private Long yearlyIncome;
    @NotNull @Min(0) @Max(900)
    private Integer cibilScore;
    @NotBlank
    private String employmentMode;
    private Long requestedAmount;
    private Integer tenureMonths;

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }
    public Long getYearlyIncome() { return yearlyIncome; }
    public void setYearlyIncome(Long yearlyIncome) { this.yearlyIncome = yearlyIncome; }
    public Integer getCibilScore() { return cibilScore; }
    public void setCibilScore(Integer cibilScore) { this.cibilScore = cibilScore; }
    public String getEmploymentMode() { return employmentMode; }
    public void setEmploymentMode(String employmentMode) { this.employmentMode = employmentMode; }
    public Long getRequestedAmount() { return requestedAmount; }
    public void setRequestedAmount(Long requestedAmount) { this.requestedAmount = requestedAmount; }
    public Integer getTenureMonths() { return tenureMonths; }
    public void setTenureMonths(Integer tenureMonths) { this.tenureMonths = tenureMonths; }
}
