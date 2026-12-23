package ru.lakeevda.commcalcapp.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * Сущность "Лицевые Счета".
 *
 * @author lakeev-da
 * @since 2026-12-22
 */
@Entity
@Table(name = "\"Лицевые Счета\"", schema = "testrsch")
@Getter
@Setter
public class AccountEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "\"Ид Лицевого\"")
    private Long id;

    @Column(name = "\"Номер Лицевого\"", nullable = false, unique = true)
    private String accountNumber;

    @Column(name = "\"Адрес\"")
    private String address;

    @Column(name = "\"Тип Лицевого\"", nullable = false)
    private Integer type;

    @Column(name = "\"Ид Лицевого Дома\"")
    private Long buildingId;

    @Column(name = "\"Ид Тарифа\"", nullable = false)
    private Integer tariffId;
}
