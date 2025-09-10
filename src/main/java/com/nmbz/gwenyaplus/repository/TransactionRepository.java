package com.nmbz.gwenyaplus.repository;


import com.nmbz.gwenyaplus.model.Transaction;
import feign.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction,Long> {
//    @Query(value = "FROM Transaction t where t.transactionStatus='SUCCESS' and t.credited=false and t.transferStatus='PENDING' ")
//List<Transaction> findNonCreditedTransactions();

    @Query(value = "FROM Transaction t " +
            "WHERE t.transactionStatus = 'SUCCESS' " +
            "AND t.suspenseCredited = false " +
            "AND t.merchantCredited = false " +
            "AND t.transferStatus = 'PENDING' " +
            "AND (t.idcTransactionPostDate IS NULL OR t.idcTransactionPostDate <= :dateTimeThreshold)")
    List<Transaction> findNonCreditedTransactionsWithTimeLimit(@Param("dateTimeThreshold") LocalDateTime dateTimeThreshold);

    @Query(value = "FROM Transaction t " +
            "WHERE t.transactionStatus = 'SUCCESS' " +
            "AND t.suspenseCredited = true " +
            "AND t.merchantCredited = false " +
            "AND t.transferStatus = 'SUCCESS' " +
            "AND (t.idcTransactionPostDate IS NULL OR t.idcTransactionPostDate <= :dateTimeThreshold)")
    List<Transaction> findMerchantNonCreditedTransactionsWithTimeLimit(@Param("dateTimeThreshold") LocalDateTime dateTimeThreshold);


    @Query(value = "FROM Transaction t " +
            "WHERE t.transactionStatus = 'SUCCESS' " +
            "AND t.suspenseCredited = true " +
            "AND t.merchantCredited = true " +
            "AND t.profitAndLossCredited = false " +
            "AND t.transferStatus = 'SUCCESS' " +
            "AND (t.idcTransactionPostDate IS NULL OR t.idcTransactionPostDate <= :dateTimeThreshold)")
    List<Transaction> findProfitAndLossNonCreditedTransactionsWithTimeLimit(@Param("dateTimeThreshold") LocalDateTime dateTimeThreshold);

}
