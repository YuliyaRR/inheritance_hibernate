package com.example.demo.joined;

import com.example.demo.joined.entity.BankAccount;
import com.example.demo.joined.entity.User;
import com.example.demo.joined.entity.BillingDetails;
import com.example.demo.joined.entity.CreditCard;

import java.util.List;

public class EntityData {

    public static final User USER = User.builder()
            .id(10L)
            .name("Иванов")
            .build();

    public static final BankAccount BANK_ACCOUNT = BankAccount.builder()
            .id(1L)
            .swift("swift 1")
            .account("account 1")
            .bankName("Bank 1")
            .owner("BA")
            .user(USER)
            .build();

    public final static CreditCard CREDIT_CARD = CreditCard.builder()
            .id(2L)
            .expYear("2024")
            .expMonth("oct")
            .cardNumber("number1")
            .owner("CA")
            .user(USER)
            .build();

    public static final List<BillingDetails> BILLING_DETAILS = List.of(BANK_ACCOUNT, CREDIT_CARD);
}
