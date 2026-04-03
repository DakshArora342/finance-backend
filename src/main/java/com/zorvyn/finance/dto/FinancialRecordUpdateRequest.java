package com.zorvyn.finance.dto;

import com.zorvyn.finance.enums.Category;
import com.zorvyn.finance.enums.TransactionType;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class FinancialRecordUpdateRequest {
    
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    @Digits(integer = 13, fraction = 2, message = "Amount must have at most 13 integer digits and 2 decimal places")
    private BigDecimal amount;
    
    private TransactionType type;
    
    private Category category;
    
    @PastOrPresent(message = "Date cannot be in the future")
    private LocalDate date;
    
    @Size(max = 500, message = "Description cannot exceed 500 characters")
    private String description;
    
    @Size(max = 1000, message = "Notes cannot exceed 1000 characters")
    private String notes;
}
