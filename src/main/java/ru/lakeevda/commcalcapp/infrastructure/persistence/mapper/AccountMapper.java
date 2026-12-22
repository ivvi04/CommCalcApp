package ru.lakeevda.commcalcapp.infrastructure.persistence.mapper;

import ru.lakeevda.commcalcapp.domain.model.Account;
import ru.lakeevda.commcalcapp.domain.model.AccountType;
import ru.lakeevda.commcalcapp.infrastructure.persistence.entity.AccountEntity;

/**
 * Маппер для преобразования JPA-сущности в доменную модель.
 * Преобразует AccountEntity (из таблицы "Лицевые Счета") в доменный объект Account.
 *
 * @author lakeev-da
 * @since 2026-12-22
 */
public final class AccountMapper {

    private AccountMapper() {
    }

    /**
     * Преобразует JPA-сущность в доменную модель.
     * Код типа ("Тип Лицевого") переводится через fromCode в доменный тип (AccountType).
     *
     * @param entity JPA-сущность с данными из БД
     * @return доменный объект Account
     */
    public static Account toDomain(AccountEntity entity) {
        return new Account(
                entity.getAccountNumber(),
                entity.getAddress(),
                AccountType.fromCode(entity.getType())
        );
    }
}
