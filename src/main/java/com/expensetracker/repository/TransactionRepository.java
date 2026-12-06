package com.expensetracker.repository;
import com.expensetracker.model.Transaction;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
public interface TransactionRepository extends JpaRepository<Transaction,Long>{
 List<Transaction> findAllByUser_IdOrderByTransactionDateDesc(Long userId);
 Optional<Transaction> findByIdAndUser_Id(Long id,Long userId);
 long deleteByIdAndUser_Id(Long id,Long userId);
 @Query(value="SELECT COALESCE(SUM(CASE WHEN type='INCOME' THEN amount ELSE 0 END),0) AS totalIncome, COALESCE(SUM(CASE WHEN type='EXPENSE' THEN amount ELSE 0 END),0) AS totalExpense FROM transactions WHERE user_id=:userId",nativeQuery=true)
 TransactionTotalsProjection findTotalsByUserId(@Param("userId") Long userId);
 interface TransactionTotalsProjection { BigDecimal getTotalIncome(); BigDecimal getTotalExpense(); }
}