package ru.lakeevda.commcalcapp.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AccountTest {

    @Test
    @DisplayName("Создание доменной сущности — квартира")
    void createApartmentDomain() {
        Account account = new Account(
                "123e4567-e89b-12d3-a456-426614174000",
                "ул. Ленина, 1 кв. 5",
                AccountType.APARTMENT
        );

        assertEquals("123e4567-e89b-12d3-a456-426614174000", account.getAccountNumber());
        assertEquals("ул. Ленина, 1 кв. 5", account.getAddress());
        assertTrue(account.isApartment());
    }

    @Test
    @DisplayName("Создание доменной сущности — дом")
    void createBuildingDomain() {
        Account account = new Account(
                "3f2a9c14-7b8e-4d51-9a2f-6c0e1d8b4a77",
                "ул. Ленина, 1",
                AccountType.BUILDING
        );

        assertEquals("3f2a9c14-7b8e-4d51-9a2f-6c0e1d8b4a77", account.getAccountNumber());
        assertEquals("ул. Ленина, 1", account.getAddress());
        assertFalse(account.isApartment());
    }

    @Test
    @DisplayName("Проверка типа: квартира — isApartment() возвращает true")
    void apartmentIsApartmentCheck() {
        Account account = new Account(
                "apartment-uuid",
                "адрес квартиры",
                AccountType.APARTMENT
        );

        assertTrue(account.isApartment());
    }

    @Test
    @DisplayName("Проверка типа: дом — isApartment() возвращает false")
    void buildingIsNotApartmentCheck() {
        Account account = new Account(
                "building-uuid",
                "адрес дома",
                AccountType.BUILDING
        );

        assertFalse(account.isApartment());
    }
}
