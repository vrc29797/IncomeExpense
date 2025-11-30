package com.incomeexpense.controller;

import com.incomeexpense.dto.DashboardResponseDTO;
import com.incomeexpense.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/net-flow")
    public ResponseEntity<DashboardResponseDTO.NetFlowResponse> getNetFlow(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        DashboardResponseDTO.NetFlowResponse response = dashboardService.getNetFlow(startDate, endDate);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/income-vs-expense")
    public ResponseEntity<DashboardResponseDTO.IncomeVsExpenseResponse> getIncomeVsExpense(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        DashboardResponseDTO.IncomeVsExpenseResponse response = 
                dashboardService.getIncomeVsExpense(startDate, endDate);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/top-categories")
    public ResponseEntity<DashboardResponseDTO.TopCategoriesResponse> getTopCategories(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "5") int limit) { // NOSONAR - default value constant
        DashboardResponseDTO.TopCategoriesResponse response = 
                dashboardService.getTopCategories(startDate, endDate, limit);
        return ResponseEntity.ok(response);
    }
}

