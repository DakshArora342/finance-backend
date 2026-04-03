package com.zorvyn.finance.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.zorvyn.finance.dto.DashboardSummaryDTO;
import com.zorvyn.finance.dto.FinancialRecordCreateRequest;
import com.zorvyn.finance.dto.FinancialRecordDTO;
import com.zorvyn.finance.dto.FinancialRecordUpdateRequest;
import com.zorvyn.finance.dto.PagedResponse;
import com.zorvyn.finance.entity.FinancialRecord;
import com.zorvyn.finance.entity.User;
import com.zorvyn.finance.enums.Category;
import com.zorvyn.finance.enums.TransactionType;
import com.zorvyn.finance.exception.BadRequestException;
import com.zorvyn.finance.exception.ResourceNotFoundException;
import com.zorvyn.finance.repository.FinancialRecordRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FinancialRecordService {

    private final FinancialRecordRepository recordRepository;

    private static final String ENTITY_NAME = "Financial Record";

    @Transactional
    public FinancialRecordDTO createRecord(FinancialRecordCreateRequest request) {
        User currentUser = getCurrentUser();
        validateAmount(request.getAmount());

        FinancialRecord financialRecord = FinancialRecord.builder().amount(request.getAmount()).type(request.getType())
                .category(request.getCategory()).date(request.getDate()).description(request.getDescription())
                .notes(request.getNotes()).createdBy(currentUser).build();

        financialRecord = recordRepository.save(financialRecord);
        return convertToDTO(financialRecord);
    }

    @Transactional(readOnly = true)
    public FinancialRecordDTO getRecordById(Long id) {
        FinancialRecord financialRecord = recordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ENTITY_NAME, "id", id));

        if (Boolean.TRUE.equals(financialRecord.getDeleted())) {
            throw new ResourceNotFoundException(ENTITY_NAME, "id", id);
        }

        return convertToDTO(financialRecord);
    }

    @Transactional(readOnly = true)
    public PagedResponse<FinancialRecordDTO> getAllRecords(int page, int size) {

        // Cap maximum page size to prevent OutOfMemory attacks
        int cappedSize = Math.min(size, 100);

        Pageable pageable = PageRequest.of(page, cappedSize,
                Sort.by("date").descending().and(Sort.by("createdAt").descending()));
        Page<FinancialRecord> recordPage = recordRepository.findByDeletedFalse(pageable);

        return createPagedResponse(recordPage);
    }

    @Transactional(readOnly = true)
    public PagedResponse<FinancialRecordDTO> filterRecords(TransactionType type, Category category, LocalDate startDate,
            LocalDate endDate, int page, int size) {

        int cappedSize = Math.min(size, 100);
        Pageable pageable = PageRequest.of(page, cappedSize, Sort.by("date").descending());
        // Use Criteria API (Specifications) to chain filters together dynamically
        Specification<FinancialRecord> spec = Specification.where((root, query, cb) -> cb.isFalse(root.get("deleted")));

        if (type != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("type"), type));
        }
        if (category != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("category"), category));
        }
        if (startDate != null && endDate != null) {
            spec = spec.and((root, query, cb) -> cb.between(root.get("date"), startDate, endDate));
        } else if (startDate != null) {
            spec = spec.and((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("date"), startDate));
        } else if (endDate != null) {
            spec = spec.and((root, query, cb) -> cb.lessThanOrEqualTo(root.get("date"), endDate));
        }

        Page<FinancialRecord> recordPage = recordRepository.findAll(spec, pageable);

        return createPagedResponse(recordPage);
    }

    @Transactional
    public FinancialRecordDTO updateRecord(Long id, FinancialRecordUpdateRequest request) {
        FinancialRecord financialRecord = recordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ENTITY_NAME, "id", id));

        if (Boolean.TRUE.equals(financialRecord.getDeleted())) {
            throw new ResourceNotFoundException(ENTITY_NAME, "id", id);
        }

        if (request.getAmount() != null) {
            validateAmount(request.getAmount());
            financialRecord.setAmount(request.getAmount());
        }
        if (request.getType() != null) {
            financialRecord.setType(request.getType());
        }
        if (request.getCategory() != null) {
            financialRecord.setCategory(request.getCategory());
        }
        if (request.getDate() != null) {
            financialRecord.setDate(request.getDate());
        }
        if (request.getDescription() != null) {
            financialRecord.setDescription(request.getDescription());
        }
        if (request.getNotes() != null) {
            financialRecord.setNotes(request.getNotes());
        }

        financialRecord = recordRepository.save(financialRecord);
        return convertToDTO(financialRecord);
    }

    @Transactional
    public void deleteRecord(Long id) {
        FinancialRecord financialRecord = recordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ENTITY_NAME, "id", id));

        // Soft delete
        financialRecord.setDeleted(true);
        recordRepository.save(financialRecord);
    }

    @Transactional(readOnly = true)
    public DashboardSummaryDTO getDashboardSummary() {
        BigDecimal totalIncome = recordRepository.sumByType(TransactionType.INCOME);
        BigDecimal totalExpenses = recordRepository.sumByType(TransactionType.EXPENSE);

        if (totalIncome == null)
            totalIncome = BigDecimal.ZERO;
        if (totalExpenses == null)
            totalExpenses = BigDecimal.ZERO;

        BigDecimal netBalance = totalIncome.subtract(totalExpenses);

        Map<String, BigDecimal> categoryTotals = new HashMap<>();
        List<Object[]> categoryData = recordRepository.sumByCategory();
        for (Object[] row : categoryData) {
            categoryTotals.put(((Category) row[0]).name(), (BigDecimal) row[1]);
        }

        List<FinancialRecordDTO> recentActivity = recordRepository.findTop10ByDeletedFalseOrderByDateDescCreatedAtDesc()
                .stream().map(this::convertToDTO).toList();

        Map<String, BigDecimal> monthlyTrends = new HashMap<>();

        List<Object[]> incomeTrendData = recordRepository.getMonthlyTrends(TransactionType.INCOME);
        for (Object[] row : incomeTrendData) {
            String key = row[0] + "-" + String.format("%02d", row[1]) + "-INCOME";
            monthlyTrends.put(key, (BigDecimal) row[2]);
        }

        List<Object[]> expenseTrendData = recordRepository.getMonthlyTrends(TransactionType.EXPENSE);
        for (Object[] row : expenseTrendData) {
            String key = row[0] + "-" + String.format("%02d", row[1]) + "-EXPENSE";
            monthlyTrends.put(key, (BigDecimal) row[2]);
        }

        long totalCount = recordRepository.countByDeletedFalse();

        return DashboardSummaryDTO.builder().totalIncome(totalIncome).totalExpenses(totalExpenses)
                .netBalance(netBalance).categoryWiseTotals(categoryTotals).recentActivity(recentActivity)
                .monthlyTrends(monthlyTrends).totalTransactions((int) totalCount).build();
    }

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return (User) authentication.getPrincipal();
    }

    private FinancialRecordDTO convertToDTO(FinancialRecord financialRecord) {
        return FinancialRecordDTO.builder().id(financialRecord.getId()).amount(financialRecord.getAmount()).type(financialRecord.getType())
                .category(financialRecord.getCategory()).date(financialRecord.getDate()).description(financialRecord.getDescription())
                .notes(financialRecord.getNotes()).createdByUserId(financialRecord.getCreatedBy().getId())
                .createdByUserName(financialRecord.getCreatedBy().getFullName()).createdAt(financialRecord.getCreatedAt())
                .updatedAt(financialRecord.getUpdatedAt()).build();
    }

    private PagedResponse<FinancialRecordDTO> createPagedResponse(Page<FinancialRecord> recordPage) {
        List<FinancialRecordDTO> records = recordPage.getContent().stream().map(this::convertToDTO).toList();

        return PagedResponse.<FinancialRecordDTO>builder().content(records).pageNumber(recordPage.getNumber())
                .pageSize(recordPage.getSize()).totalElements(recordPage.getTotalElements())
                .totalPages(recordPage.getTotalPages()).last(recordPage.isLast()).build();
    }

    // Developer Note: Always enforce absolute positive values at the service layer.
    private void validateAmount(BigDecimal amount) {
        if (amount != null && amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException(
                    "Transaction amount must be strictly greater than zero. Use TransactionType to indicate flow.");
        }
    }
}
