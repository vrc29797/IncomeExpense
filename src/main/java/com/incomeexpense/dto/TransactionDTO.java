package com.incomeexpense.dto;

import com.incomeexpense.model.TransactionType;
import com.incomeexpense.util.Constants;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionDTO {
    private Long id;
    
    @NotNull(message = "Date is required")
    private LocalDate date;
    
    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    private BigDecimal amount; // NOSONAR - validation annotation handles the constant
    
    @NotNull(message = "Type is required")
    private TransactionType type;
    
    @NotNull(message = "Category is required")
    private Long categoryId;
    
    private Long subCategoryId;
    
    private String description;
    
    private Set<String> tags = new HashSet<>();
}

