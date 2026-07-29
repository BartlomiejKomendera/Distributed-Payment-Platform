package com.bartlomiejkomendera.account;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

public interface AccountRepository extends JpaRepository<Account, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Account a where a.id = :id")
    Optional<Account> findByIdForUpdate(@Param("id") UUID id);

    Optional<Account> findById(UUID id);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
                update Account a
                   set a.balance = a.balance + :amount
                 where a.id = :id
            """)
    int depositAtomic(UUID id, BigDecimal amount);

// flushAutomatically = true
// Przed wykonaniem UPDATE Hibernate zapisuje wszystkie oczekujące zmiany do bazy (flush).
// clearAutomatically = true
// Po UPDATE czyści Persistence Context, żeby nie zostały w nim encje ze starymi danymi.

}
