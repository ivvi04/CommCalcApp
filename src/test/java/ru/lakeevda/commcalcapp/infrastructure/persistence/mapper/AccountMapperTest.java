package ru.lakeevda.commcalcapp.infrastructure.persistence.mapper;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.lakeevda.commcalcapp.domain.model.Account;
import ru.lakeevda.commcalcapp.domain.model.AccountAddress;
import ru.lakeevda.commcalcapp.domain.model.AccountNumber;
import ru.lakeevda.commcalcapp.domain.model.AccountType;
import ru.lakeevda.commcalcapp.infrastructure.persistence.entity.AccountEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AccountMapperTest {

    @Test
    @DisplayName("Маппинг доменной модели в сущность")
    void mapDomainToEntityApartment() {
        Account domain = Account.create(
                AccountNumber.of("123e4567-e89b-12d3-a456-426614174000"),
                AccountAddress.of("ул. Ленина, 1 кв. 5"),
                AccountType.APARTMENT
        );

        AccountEntity entity = AccountMapper.toEntity(domain);

        assertEquals(domain.getNumber().getValue(), entity.getAccountNumber());
        assertEquals(domain.getAddress().getValue(), entity.getAddress());
        assertEquals(domain.getType().getCode(), entity.getType());
    }

    @Test
    @DisplayName("Маппинг сущности в доменную модель")
    void mapEntityToDomain() {
        AccountEntity entity = new AccountEntity();
        entity.setAccountNumber("3f2a9c14-7b8e-4d51-9a2f-6c0e1d8b4a77");
        entity.setAddress("ул. Ленина, 1");
        entity.setType(0);

        Account model = AccountMapper.toDomain(entity);

        assertEquals(entity.getAccountNumber(), model.getNumber().getValue());
        assertEquals(entity.getAddress(), model.getAddress().getValue());
        assertEquals(entity.getType(), model.getType().getCode());
    }
}
