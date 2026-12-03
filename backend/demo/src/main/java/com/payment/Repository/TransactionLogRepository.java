package com.payment.Repository;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.payment.Entity.Status;
import com.payment.Entity.TransactionLog;

@Repository 
public interface TransactionLogRepository extends JpaRepository<TransactionLog, Long>{
    @Query("""
    SELECT COUNT(t) 
    FROM TransactionLog t 
    WHERE t.transactionId = :transactionId
    """)
    public int checkExistingTransaction(@Param("transactionId") String transactionId);

    @Modifying
    @Query("""
        UPDATE TransactionLog t set t.status = :status where t.transactionId = :transactionId
        """)
    public int UpdateExistingTransaction(@Param("status") Status status, @Param("transactionId") String transactionId);
}
