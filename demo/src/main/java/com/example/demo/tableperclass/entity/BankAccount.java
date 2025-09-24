package com.example.demo.tableperclass.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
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
@Entity(name = "BankAccountTpc")
@Table(name = "bank_account_tpc")
public class BankAccount extends BillingDetails {

    @NotNull
    @Column(name = "bank_name")
    private String bankName;

    @NotNull
    private String account;

    @NotNull
    private String swift;
}
