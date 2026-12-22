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

    @Query("SELECT b FROM AccountEntity b WHERE b.id = "
            + "(SELECT a.buildingId FROM AccountEntity a WHERE a.accountNumber = :accountNumber)")
    Optional<AccountEntity> findBuildingByApartmentAccountNumber(
            @Param("accountNumber") String accountNumber);

    @Query("SELECT COUNT(a) FROM AccountEntity a WHERE a.type = :type AND a.buildingId = "
            + "(SELECT b.id FROM AccountEntity b WHERE b.accountNumber = :buildingAccountNumber)")
    long countByBuildingAccountNumberAndType(
            @Param("buildingAccountNumber") String buildingAccountNumber,
            @Param("type") Integer type);
}
