package com.incomeexpense.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardResponseDTO {
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class NetFlowResponse {
        private BigDecimal netFlow;
        private BigDecimal totalIncome;
        private BigDecimal totalExpense;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class IncomeVsExpenseResponse {
        private List<IncomeExpenseData> data;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class IncomeExpenseData {
        private String date;
        private BigDecimal income;
        private BigDecimal expense;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TopCategoriesResponse {
        private List<CategoryData> categories;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CategoryData {
        private String categoryName;
        private BigDecimal amount;
        private BigDecimal percentage;
    }
}

