package ru.lakeevda.commcalcapp.infrastructure.persistence.mapper;

import ru.lakeevda.commcalcapp.domain.model.Account;
import ru.lakeevda.commcalcapp.domain.model.AccountAddress;
import ru.lakeevda.commcalcapp.domain.model.AccountNumber;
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
     *
     * @param entity JPA-сущность с данными из БД
     * @return доменный объект Account
     */
    public static Account toDomain(AccountEntity entity) {
        return Account.create(
                AccountNumber.of(entity.getAccountNumber()),
                AccountAddress.of(entity.getAddress()),
                AccountType.fromCode(entity.getType()));
    }
}
