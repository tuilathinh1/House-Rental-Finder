package com.university.houserental.repository;

import com.university.houserental.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {
    Optional<Account> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Account a where lower(a.email) = lower(:email)")
    Optional<Account> findForUpdateByEmail(@Param("email") String email);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Account a where a.id = :id")
    Optional<Account> findForUpdateById(@Param("id") Long id);

    @Query("""
            select a from Account a where
            (:name is null or lower(a.name) like lower(concat('%', :name, '%')))
            and (:email is null or lower(a.email) like lower(concat('%', :email, '%')))
            and (:phone is null or lower(a.phone) like lower(concat('%', :phone, '%')))
            and (:role is null or a.role = :role)
            and (:enabled is null or a.enabled = :enabled)
            """)
    Page<Account> search(@Param("name") String name, @Param("email") String email,
                         @Param("phone") String phone, @Param("role") String role,
                         @Param("enabled") Boolean enabled, Pageable pageable);
}
