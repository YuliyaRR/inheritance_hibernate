package com.example.demo.tableperclass;

import com.example.demo.tableperclass.entity.BankAccount;
import com.example.demo.tableperclass.entity.BillingDetails;
import com.example.demo.tableperclass.entity.CreditCard;
import com.example.demo.tableperclass.entity.User;

import java.util.List;

public class EntityData {

    public static final User USER = User.builder()
            .id(10L)
            .name("Иванов")
            .build();

    public final static BankAccount BANK_ACCOUNT = BankAccount.builder()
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
