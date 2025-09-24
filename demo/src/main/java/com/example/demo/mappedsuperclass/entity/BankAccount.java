package com.example.demo.mappedsuperclass.entity;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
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
@Entity(name = "BankAccountMsc")
@AttributeOverride(name = "owner", column = @Column(name = "BA_OWNER", nullable = false))
@Table(name = "bank_account_msc")
public class BankAccount extends BillingDetails {

    @Id
    private Long id;

    @NotNull
    @Column(name = "bank_name")
    private String bankName;

    @NotNull
    private String account;

    @NotNull
    private String swift;
}
