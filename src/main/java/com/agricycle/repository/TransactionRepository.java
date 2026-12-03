package com.agricycle.repository;

import com.agricycle.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByPayerIdOrderByCreatedAtDesc(Long payerId);
    List<Transaction> findByPayeeIdOrderByCreatedAtDesc(Long payeeId);
    List<Transaction> findByPayerIdOrPayeeIdOrderByCreatedAtDesc(Long payerId, Long payeeId);
    List<Transaction> findByOrderId(Long orderId);
    Optional<Transaction> findByTransactionRef(String transactionRef);

    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t")
    BigDecimal sumTotalAmount();
}
