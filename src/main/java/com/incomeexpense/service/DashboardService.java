package com.incomeexpense.service;

import com.incomeexpense.dto.DashboardResponseDTO;
import com.incomeexpense.model.TransactionType;
import com.incomeexpense.repository.TransactionRepository;
import com.incomeexpense.util.Constants;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final TransactionRepository transactionRepository;

    public DashboardResponseDTO.NetFlowResponse getNetFlow(LocalDate startDate, LocalDate endDate) {
        LocalDate start = getStartDateOrDefault(startDate);
        LocalDate end = getEndDateOrDefault(endDate);

        BigDecimal totalIncome = transactionRepository.sumByTypeAndDateRange(
                TransactionType.INCOME, start, end);
        BigDecimal totalExpense = transactionRepository.sumByTypeAndDateRange(
                TransactionType.EXPENSE, start, end);

        BigDecimal income = totalIncome != null ? totalIncome : BigDecimal.ZERO;
        BigDecimal expense = totalExpense != null ? totalExpense : BigDecimal.ZERO;

        BigDecimal netFlow = income.subtract(expense);

        return new DashboardResponseDTO.NetFlowResponse(netFlow, income, expense);
    }

    public DashboardResponseDTO.IncomeVsExpenseResponse getIncomeVsExpense(
            LocalDate startDate, LocalDate endDate) {
        LocalDate start = getStartDateOrDefault(startDate);
        LocalDate end = getEndDateOrDefault(endDate);

        List<Object[]> results = transactionRepository.getIncomeVsExpenseByDate(start, end);
        
        List<DashboardResponseDTO.IncomeExpenseData> data = results.stream()
                .map(row -> {
                    LocalDate date = (LocalDate) row[Constants.DATE_INDEX];
                    BigDecimal income = (BigDecimal) row[Constants.INCOME_INDEX];
                    BigDecimal expense = (BigDecimal) row[Constants.EXPENSE_INDEX];
                    BigDecimal incomeValue = income != null ? income : BigDecimal.ZERO;
                    BigDecimal expenseValue = expense != null ? expense : BigDecimal.ZERO;
                    
                    return new DashboardResponseDTO.IncomeExpenseData(
                            date.toString(),
                            incomeValue,
                            expenseValue
                    );
                })
                .collect(Collectors.toList());

        return new DashboardResponseDTO.IncomeVsExpenseResponse(data);
    }

    public DashboardResponseDTO.TopCategoriesResponse getTopCategories(
            LocalDate startDate, LocalDate endDate, int limit) {
        LocalDate start = getStartDateOrDefault(startDate);
        LocalDate end = getEndDateOrDefault(endDate);
        int validLimit = limit < Constants.MIN_TOP_CATEGORIES_LIMIT 
                ? Constants.DEFAULT_TOP_CATEGORIES_LIMIT 
                : limit;

        List<Object[]> results = transactionRepository.getTopExpenseCategories(
                start, end, PageRequest.of(0, validLimit));

        BigDecimal totalExpense = transactionRepository.sumByTypeAndDateRange(
                TransactionType.EXPENSE, start, end);
        BigDecimal divisor = (totalExpense == null || totalExpense.compareTo(BigDecimal.ZERO) == 0)
                ? BigDecimal.ONE
                : totalExpense;

        final BigDecimal finalTotalExpense = divisor;
        List<DashboardResponseDTO.CategoryData> categories = results.stream()
                .map(row -> {
                    String categoryName = (String) row[Constants.CATEGORY_NAME_INDEX];
                    BigDecimal amount = (BigDecimal) row[Constants.CATEGORY_AMOUNT_INDEX];
                    BigDecimal amountValue = amount != null ? amount : BigDecimal.ZERO;
                    
                    BigDecimal percentage = amountValue.divide(
                            finalTotalExpense, 
                            Constants.PERCENTAGE_SCALE, 
                            RoundingMode.HALF_UP)
                            .multiply(BigDecimal.valueOf(Constants.PERCENTAGE_MULTIPLIER));
                    
                    return new DashboardResponseDTO.CategoryData(categoryName, amountValue, percentage);
                })
                .collect(Collectors.toList());

        return new DashboardResponseDTO.TopCategoriesResponse(categories);
    }

    private LocalDate getStartDateOrDefault(LocalDate startDate) {
        return startDate != null ? startDate : LocalDate.now().withDayOfMonth(1);
    }

    private LocalDate getEndDateOrDefault(LocalDate endDate) {
        return endDate != null ? endDate : LocalDate.now();
    }
}

