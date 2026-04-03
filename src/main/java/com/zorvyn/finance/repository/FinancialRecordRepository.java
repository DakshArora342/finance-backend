package com.zorvyn.finance.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.zorvyn.finance.entity.FinancialRecord;
import com.zorvyn.finance.enums.Category;
import com.zorvyn.finance.enums.TransactionType;

@Repository
public interface FinancialRecordRepository extends JpaRepository<FinancialRecord, Long>, JpaSpecificationExecutor<FinancialRecord> {

    Page<FinancialRecord> findByDeletedFalse(Pageable pageable);

    List<FinancialRecord> findByDeletedFalseOrderByDateDesc();

    Page<FinancialRecord> findByTypeAndDeletedFalse(TransactionType type, Pageable pageable);

    Page<FinancialRecord> findByCategoryAndDeletedFalse(Category category, Pageable pageable);

    Page<FinancialRecord> findByDateBetweenAndDeletedFalse(LocalDate startDate, LocalDate endDate, Pageable pageable);

    List<FinancialRecord> findTop10ByDeletedFalseOrderByDateDescCreatedAtDesc();

    @Query("SELECT SUM(fr.amount) FROM FinancialRecord fr WHERE fr.type = :type AND fr.deleted = false")
    BigDecimal sumByType(@Param("type") TransactionType type);

    @Query("SELECT fr.category, SUM(fr.amount) FROM FinancialRecord fr WHERE fr.deleted = false GROUP BY fr.category")
    List<Object[]> sumByCategory();

    @Query("SELECT FUNCTION('YEAR', fr.date), FUNCTION('MONTH', fr.date), SUM(fr.amount) " +
           "FROM FinancialRecord fr WHERE fr.type = :type AND fr.deleted = false " +
           "GROUP BY FUNCTION('YEAR', fr.date), FUNCTION('MONTH', fr.date) " +
           "ORDER BY FUNCTION('YEAR', fr.date) DESC, FUNCTION('MONTH', fr.date) DESC")
    List<Object[]> getMonthlyTrends(@Param("type") TransactionType type);

    long countByDeletedFalse();
}
