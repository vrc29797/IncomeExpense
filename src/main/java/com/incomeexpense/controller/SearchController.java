package com.incomeexpense.controller;

import com.incomeexpense.dto.SearchResponseDTO;
import com.incomeexpense.dto.TransactionDTO;
import com.incomeexpense.model.Transaction;
import com.incomeexpense.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
public class SearchController {

    private final TransactionRepository transactionRepository;

    @GetMapping
    public ResponseEntity<SearchResponseDTO> searchTransactions(
            @RequestParam String query,
            @RequestParam(required = false) String type) {
        
        if (query == null || query.trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        List<Transaction> transactions = transactionRepository.searchTransactions(query.trim());
        
        List<TransactionDTO> transactionDTOs = transactions.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        SearchResponseDTO response = new SearchResponseDTO();
        response.setTransactions(transactionDTOs);
        response.setTotalCount(transactionDTOs.size());

        return ResponseEntity.ok(response);
    }

    private TransactionDTO convertToDTO(Transaction transaction) {
        TransactionDTO dto = new TransactionDTO();
        dto.setId(transaction.getId());
        dto.setDate(transaction.getDate());
        dto.setAmount(transaction.getAmount());
        dto.setType(transaction.getType());
        dto.setCategoryId(transaction.getCategory().getId());
        if (transaction.getSubCategory() != null) {
            dto.setSubCategoryId(transaction.getSubCategory().getId());
        }
        dto.setDescription(transaction.getDescription());
        dto.setTags(transaction.getTags().stream()
                .map(tag -> tag.getName())
                .collect(Collectors.toSet()));
        return dto;
    }
}

