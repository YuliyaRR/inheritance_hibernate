package com.example.demo.singletable.entity;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;


@SuperBuilder(toBuilder = true)
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity(name = "BankAccountSt")
@DiscriminatorValue("BA")
public class BankAccount extends BillingDetails {

    @NotNull
    @Column(name = "bank_name")
    private String bankName;

    @NotNull// игнорируется при генерации схемы
    private String account;

    @NotNull
    private String swift;
}
