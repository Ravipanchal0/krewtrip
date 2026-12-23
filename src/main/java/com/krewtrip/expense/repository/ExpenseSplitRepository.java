package com.krewtrip.expense.repository;

import com.krewtrip.expense.entity.ExpenseSplit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExpenseSplitRepository extends JpaRepository<ExpenseSplit,Long> {
    List<ExpenseSplitRepository> findByExpenseId(Long expenseId);
    List<ExpenseSplitRepository> findByUserId(Long userId);
    List<ExpenseSplitRepository> findByExpenseTripIdAndUserId(Long tripId, Long userId);
}
