package com.zorvyn.finance.controller;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.zorvyn.finance.dto.FinancialRecordCreateRequest;
import com.zorvyn.finance.dto.FinancialRecordDTO;
import com.zorvyn.finance.dto.FinancialRecordUpdateRequest;
import com.zorvyn.finance.dto.PagedResponse;
import com.zorvyn.finance.enums.Category;
import com.zorvyn.finance.enums.TransactionType;
import com.zorvyn.finance.service.FinancialRecordService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/records")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Financial Records", description = "Financial record management endpoints")
@RequiredArgsConstructor
public class FinancialRecordController {

    private final FinancialRecordService recordService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create financial record", description = "Create a new financial record (Admin only)")
    public ResponseEntity<FinancialRecordDTO> createRecord(@Valid @RequestBody FinancialRecordCreateRequest request) {
        FinancialRecordDTO record = recordService.createRecord(request);
        return new ResponseEntity<>(record, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST', 'VIEWER')")
    @Operation(summary = "Get record by ID", description = "Retrieve financial record by ID")
    public ResponseEntity<FinancialRecordDTO> getRecordById(@PathVariable Long id) {
        return ResponseEntity.ok(recordService.getRecordById(id));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST', 'VIEWER')")
    @Operation(summary = "Get all records", description = "Retrieve all financial records with pagination")
    public ResponseEntity<PagedResponse<FinancialRecordDTO>> getAllRecords(
            @Parameter(description = "Page number (0-indexed)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(recordService.getAllRecords(page, size));
    }

    @GetMapping("/filter")
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST', 'VIEWER')")
    @Operation(summary = "Filter records", description = "Filter financial records by type, category, or date range")
    public ResponseEntity<PagedResponse<FinancialRecordDTO>> filterRecords(
            @Parameter(description = "Transaction type") @RequestParam(required = false) TransactionType type,
            @Parameter(description = "Transaction category") @RequestParam(required = false) Category category,
            @Parameter(description = "Start date") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "End date") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @Parameter(description = "Page number") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(recordService.filterRecords(type, category, startDate, endDate, page, size));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update record", description = "Update financial record (Admin only)")
    public ResponseEntity<FinancialRecordDTO> updateRecord(
            @PathVariable Long id,
            @Valid @RequestBody FinancialRecordUpdateRequest request) {
        return ResponseEntity.ok(recordService.updateRecord(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete record", description = "Soft delete financial record (Admin only)")
    public ResponseEntity<Void> deleteRecord(@PathVariable Long id) {
        recordService.deleteRecord(id);
        return ResponseEntity.noContent().build();
    }
}
