package com.example.demo.mappedsuperclass;


import com.example.demo.mappedsuperclass.entity.BankAccount;
import com.example.demo.mappedsuperclass.entity.BillingDetails;
import com.example.demo.mappedsuperclass.entity.CreditCard;

import java.util.List;

public class EntityData {

    public final static BankAccount BANK_ACCOUNT = BankAccount.builder()
            .id(1L)
            .swift("swift 1")
            .account("account 1")
            .bankName("Bank 1")
            .owner("BA")
            .build();

    public final static CreditCard CREDIT_CARD = CreditCard.builder()
            .id(2L)
            .expYear("2024")
            .expMonth("oct")
            .cardNumber("number1")
            .owner("CA")
            .build();

    public static final List<BillingDetails> BILLING_DETAILS = List.of(BANK_ACCOUNT, CREDIT_CARD);
}
