package ru.lakeevda.commcalcapp.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AccountTest {

    @Test
    @DisplayName("Создание доменной сущности")
    void createApartmentDomain() {
        Account account = Account.create(
                AccountNumber.of("123e4567-e89b-12d3-a456-426614174000"),
                AccountAddress.of("ул. Ленина, 1 кв. 5"),
                AccountType.APARTMENT
        );

        assertEquals("123e4567-e89b-12d3-a456-426614174000", account.getNumber().getValue());
        assertEquals("ул. Ленина, 1 кв. 5", account.getAddress().getValue());
        assertEquals(AccountType.APARTMENT, account.getType());
        assertTrue(account.isApartment());
    }

    @Test
    @DisplayName("Проверка типа: квартира")
    void apartmentIsApartmentCheck() {
        Account account = Account.create(
                AccountNumber.of("apartment-uuid"),
                AccountAddress.of("адрес квартиры"),
                AccountType.APARTMENT
        );

        assertTrue(account.isApartment());
    }

    @Test
    @DisplayName("Проверка типа: дом")
    void buildingIsNotApartmentCheck() {
        Account account = Account.create(
                AccountNumber.of("building-uuid"),
                AccountAddress.of("адрес дома"),
                AccountType.BUILDING
        );

        assertFalse(account.isApartment());
    }

    @Test
    @DisplayName("Обязательные поля не могут быть null")
    void createWithNullFields() {
        AccountNumber number = AccountNumber.of("uuid");
        AccountAddress address = AccountAddress.of("адрес");

        assertThrows(IllegalArgumentException.class,
                () -> Account.create(null, address, AccountType.APARTMENT));
        assertThrows(IllegalArgumentException.class,
                () -> Account.create(number, null, AccountType.APARTMENT));
        assertThrows(IllegalArgumentException.class,
                () -> Account.create(number, address, null));
    }
}
