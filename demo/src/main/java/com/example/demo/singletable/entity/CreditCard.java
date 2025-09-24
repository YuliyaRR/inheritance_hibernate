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
@Entity(name = "CreditCardSt")
@DiscriminatorValue("CC")
public class CreditCard extends BillingDetails {

    @NotNull
    @Column(name = "exp_month")
    private String expMonth;

    @NotNull
    @Column(name = "exp_year")
    private String expYear;

    @NotNull
    @Column(name = "card_number")
    private String cardNumber;
}
