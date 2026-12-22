package ru.lakeevda.commcalcapp.infrastructure.persistence.mapper;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.lakeevda.commcalcapp.domain.model.Account;
import ru.lakeevda.commcalcapp.domain.model.AccountType;
import ru.lakeevda.commcalcapp.infrastructure.persistence.entity.AccountEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AccountMapperTest {

    @Test
    @DisplayName("Маппинг домена в сущность — квартира")
    void mapDomainToEntityApartment() {
        Account account = new Account(
                "123e4567-e89b-12d3-a456-426614174000",
                "ул. Ленина, 1 кв. 5",
                AccountType.APARTMENT
        );

        AccountEntity entity = new AccountEntity();
        entity.setAccountNumber(account.getAccountNumber());
        entity.setAddress(account.getAddress());
        entity.setType(AccountType.APARTMENT.getCode());

        assertEquals("123e4567-e89b-12d3-a456-426614174000", entity.getAccountNumber());
        assertEquals("ул. Ленина, 1 кв. 5", entity.getAddress());
        assertEquals(1, entity.getType());
    }

    @Test
    @DisplayName("Маппинг домена в сущность — дом")
    void mapDomainToEntityBuilding() {
        Account account = new Account(
                "3f2a9c14-7b8e-4d51-9a2f-6c0e1d8b4a77",
                "ул. Ленина, 1",
                AccountType.BUILDING
        );

        AccountEntity entity = new AccountEntity();
        entity.setAccountNumber(account.getAccountNumber());
        entity.setAddress(account.getAddress());
        entity.setType(AccountType.BUILDING.getCode());

        assertEquals("3f2a9c14-7b8e-4d51-9a2f-6c0e1d8b4a77", entity.getAccountNumber());
        assertEquals("ул. Ленина, 1", entity.getAddress());
        assertEquals(0, entity.getType());
    }
}
