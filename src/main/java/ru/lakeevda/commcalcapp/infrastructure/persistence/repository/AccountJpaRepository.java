package ru.lakeevda.commcalcapp.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.lakeevda.commcalcapp.infrastructure.persistence.entity.AccountEntity;

import java.util.Optional;

/**
 * Репозиторий для сущности "Лицевые Счета".
 *
 * @author lakeev-da
 * @since 2026-12-22
 */
public interface AccountJpaRepository extends JpaRepository<AccountEntity, Long> {

    Optional<AccountEntity> findByAccountNumber(String accountNumber);

    @Query("SELECT b FROM AccountEntity b JOIN AccountEntity a ON a.buildingId = b.id "
            + "WHERE a.accountNumber = :accountNumber AND a.type = 1 AND b.type = 0")
    Optional<AccountEntity> findBuildingByApartmentAccountNumber(
            @Param("accountNumber") String accountNumber);

    @Query("SELECT COUNT(a) FROM AccountEntity a JOIN AccountEntity b ON a.buildingId = b.id "
            + "WHERE b.accountNumber = :buildingAccountNumber AND a.type = :type AND b.type = 0")
    long countByBuildingAccountNumberAndType(
            @Param("buildingAccountNumber") String buildingAccountNumber,
            @Param("type") Integer type);
}
