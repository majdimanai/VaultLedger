package org.example.bankproject.repositories;

import org.example.bankproject.entities.Ledger_transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


import java.util.List;

public interface Ledger_transactionRespository extends JpaRepository<Ledger_transaction,Long> {
    @Query("select t from Ledger_transaction  t where t.sourceWallet.id= :WalletId OR t.targetWallet.id = :WalletId ORDER BY t.createdAt desc ")
    Page<Ledger_transaction> findAllBySourceWalletAndTargetWallet(@Param("WalletId") long walletId, Pageable pageable);

}
