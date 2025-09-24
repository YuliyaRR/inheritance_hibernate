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
@Entity(name = "CreditCardMsc")
@AttributeOverride(name = "owner", column = @Column(name = "CC_OWNER", nullable = false))
@Table(name = "credit_card_msc")
public class CreditCard extends BillingDetails {

    @Id
    private Long id;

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
