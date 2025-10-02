package com.globalpay.accounting.repository;

import com.globalpay.accounting.model.AccountingEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AccountingEntryRepository extends JpaRepository<AccountingEntry, Long> {
    List<AccountingEntry> findByTransactionId(String transactionId);
    List<AccountingEntry> findByMerchantId(String merchantId);
}

