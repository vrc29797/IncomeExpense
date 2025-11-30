package com.incomeexpense.service;

import com.incomeexpense.dto.TransactionDTO;
import com.incomeexpense.model.Category;
import com.incomeexpense.model.SubCategory;
import com.incomeexpense.model.Transaction;
import com.incomeexpense.model.TransactionType;
import com.incomeexpense.repository.CategoryRepository;
import com.incomeexpense.repository.SubCategoryRepository;
import com.incomeexpense.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final CategoryRepository categoryRepository;
    private final SubCategoryRepository subCategoryRepository;
    private final TagService tagService;

    public Page<TransactionDTO> getAllTransactions(Pageable pageable) {
        return transactionRepository.findAll(pageable)
                .map(this::convertToDTO);
    }

    public TransactionDTO getTransactionById(Long id) {
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Transaction not found with id: " + id));
        return convertToDTO(transaction);
    }

    @Transactional
    public TransactionDTO createTransaction(TransactionDTO transactionDTO) {
        validateTransaction(transactionDTO);
        
        Transaction transaction = new Transaction();
        transaction.setDate(transactionDTO.getDate());
        transaction.setAmount(transactionDTO.getAmount());
        transaction.setType(transactionDTO.getType());
        
        Category category = categoryRepository.findById(transactionDTO.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("Category not found with id: " + transactionDTO.getCategoryId()));
        transaction.setCategory(category);
        
        if (transactionDTO.getSubCategoryId() != null) {
            SubCategory subCategory = subCategoryRepository.findById(transactionDTO.getSubCategoryId())
                    .orElseThrow(() -> new IllegalArgumentException("SubCategory not found with id: " + transactionDTO.getSubCategoryId()));
            if (!subCategory.getCategory().getId().equals(category.getId())) {
                throw new IllegalArgumentException("SubCategory does not belong to the selected category");
            }
            transaction.setSubCategory(subCategory);
        }
        
        transaction.setDescription(transactionDTO.getDescription());
        
        if (transactionDTO.getTags() != null && !transactionDTO.getTags().isEmpty()) {
            transaction.setTags(tagService.findOrCreateTags(transactionDTO.getTags()));
        }
        
        transaction = transactionRepository.save(transaction);
        return convertToDTO(transaction);
    }

    @Transactional
    public TransactionDTO updateTransaction(Long id, TransactionDTO transactionDTO) {
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Transaction not found with id: " + id));
        
        validateTransaction(transactionDTO);
        
        transaction.setDate(transactionDTO.getDate());
        transaction.setAmount(transactionDTO.getAmount());
        transaction.setType(transactionDTO.getType());
        
        Category category = categoryRepository.findById(transactionDTO.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("Category not found with id: " + transactionDTO.getCategoryId()));
        transaction.setCategory(category);
        
        if (transactionDTO.getSubCategoryId() != null) {
            SubCategory subCategory = subCategoryRepository.findById(transactionDTO.getSubCategoryId())
                    .orElseThrow(() -> new IllegalArgumentException("SubCategory not found with id: " + transactionDTO.getSubCategoryId()));
            if (!subCategory.getCategory().getId().equals(category.getId())) {
                throw new IllegalArgumentException("SubCategory does not belong to the selected category");
            }
            transaction.setSubCategory(subCategory);
        } else {
            transaction.setSubCategory(null);
        }
        
        transaction.setDescription(transactionDTO.getDescription());
        
        if (transactionDTO.getTags() != null) {
            transaction.setTags(tagService.findOrCreateTags(transactionDTO.getTags()));
        } else {
            transaction.getTags().clear();
        }
        
        transaction = transactionRepository.save(transaction);
        return convertToDTO(transaction);
    }

    @Transactional
    public void deleteTransaction(Long id) {
        if (!transactionRepository.existsById(id)) {
            throw new IllegalArgumentException("Transaction not found with id: " + id);
        }
        transactionRepository.deleteById(id);
    }

    private void validateTransaction(TransactionDTO transactionDTO) {
        if (transactionDTO.getDate() == null) {
            throw new IllegalArgumentException("Transaction date is required");
        }
        
        if (transactionDTO.getDate().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Transaction date cannot be in the future");
        }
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

