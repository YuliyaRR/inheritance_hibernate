package com.example.demo.singletable;

import com.example.demo.singletable.entity.BankAccount;
import com.example.demo.singletable.entity.BillingDetails;
import com.example.demo.singletable.entity.User;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.example.demo.singletable.EntityData.BANK_ACCOUNT;
import static com.example.demo.singletable.EntityData.BILLING_DETAILS;
import static com.example.demo.singletable.EntityData.CREDIT_CARD;
import static com.example.demo.singletable.EntityData.USER;
import static org.assertj.core.api.Assertions.assertThat;

public class SingleTableTest {

    private static EntityManagerFactory factory;
    private static EntityManager entityManager;

    @BeforeAll
    public static void init() {
        factory = Persistence.createEntityManagerFactory("inheritance");
        entityManager = factory.createEntityManager();

        entityManager.getTransaction().begin();

        entityManager.persist(USER);

        for (BillingDetails item : BILLING_DETAILS) {
            entityManager.persist(item);
        }

        entityManager.getTransaction().commit();

        /*
        Hibernate: insert into user_st (name,id) values (?,?)
        Hibernate: insert into billing_details_st (owner,account,bank_name,swift,BD_TYPE,id) values (?,?,?,?,'BA',?)
        Hibernate: insert into billing_details_st (owner,card_number,exp_month,exp_year,BD_TYPE,id) values (?,?,?,?,'CC',?)
         */
    }

    @AfterAll
    public static void shutdown() {
        entityManager.getTransaction().begin();

        entityManager
                .createQuery("delete from BillingDetailsSt ")
                .executeUpdate();
        entityManager.createQuery("delete from UserSt ").executeUpdate();

        entityManager.getTransaction().commit();

        if (entityManager != null && entityManager.isOpen()) {
            entityManager.close();
        }
        if (factory != null && factory.isOpen()) {
            factory.close();
        }

        /*
        Hibernate: delete from user_st u1_0
        Hibernate: delete from billing_details_st bd1_0
         */
    }

    @Test
    void getBillingDetails() {
        entityManager.getTransaction().begin();

        List<BillingDetails> billingDetails = entityManager
                .createQuery("select bd from BillingDetailsSt bd", BillingDetails.class)
                .getResultList();

        assertThat(billingDetails).hasSize(2).contains(BANK_ACCOUNT, CREDIT_CARD);

        entityManager.getTransaction().commit();

        /**
         * select
         * bd1_0.id,
         * bd1_0.BD_TYPE,
         * bd1_0.owner,
         * bd1_0.user_id,
         * bd1_0.account,
         * bd1_0.bank_name,
         * bd1_0.swift,
         * bd1_0.card_number,
         * bd1_0.exp_month,
         * bd1_0.exp_year
         * from billing_details_st bd1_0
         */

    }

    @Test
    void getBillingDetailsById() {
        entityManager.getTransaction().begin();

       BillingDetails billingDetails = entityManager
                .createQuery("select bd from BillingDetailsSt bd where id = 1", BillingDetails.class)
                .getSingleResult();

        assertThat(billingDetails).isEqualTo(BANK_ACCOUNT);

        entityManager.getTransaction().commit();

        /*
        select
        bd1_0.id,
        bd1_0.BD_TYPE,
        bd1_0.owner,
        bd1_0.user_id,
        bd1_0.account,
        bd1_0.bank_name,
        bd1_0.swift,
        bd1_0.card_number,
        bd1_0.exp_month,
        bd1_0.exp_year
        from billing_details_st bd1_0
        where bd1_0.id=1
        * */
    }

    @Test
    void getBankAccountById() {
        entityManager.getTransaction().begin();

        BillingDetails billingDetails = entityManager
                .createQuery("SELECT b FROM BankAccountSt b where id = 1", BankAccount.class)
                .getSingleResult();

        assertThat(billingDetails).isExactlyInstanceOf(BankAccount.class);

        entityManager.getTransaction().commit();

        /*
        select
        ba1_0.id,
        ba1_0.owner,
        ba1_0.user_id,
        ba1_0.account,
        ba1_0.bank_name,
        ba1_0.swift
        from billing_details_st ba1_0
        where ba1_0.id=1
        and ba1_0.BD_TYPE='BA'
        * */
    }

    @Test
    void getBillingDetailsBySwift() {
        entityManager.getTransaction().begin();

        BillingDetails billingDetails = entityManager
                .createQuery("select bd from BillingDetailsSt bd where swift = 'swift 1'", BillingDetails.class)
                .getSingleResult();

        assertThat(billingDetails).isEqualTo(BANK_ACCOUNT);

        entityManager.getTransaction().commit();

        /*
        select
        bd1_0.id,
        bd1_0.BD_TYPE,
        bd1_0.owner,
        bd1_0.user_id,
        bd1_0.account,
        bd1_0.bank_name,
        bd1_0.swift,
        bd1_0.card_number,
        bd1_0.exp_month,
        bd1_0.exp_year
        from billing_details_st bd1_0
        where bd1_0.swift='swift 1'
        * */
    }

    @Test
    void getBankAccountBySwift() {
        entityManager.getTransaction().begin();

        BillingDetails billingDetails = entityManager
                .createQuery(
                        "SELECT b FROM BankAccountSt b where b.swift = 'swift 1'",
                        BankAccount.class
                )
                .getSingleResult();

        assertThat(billingDetails).isExactlyInstanceOf(BankAccount.class);

        entityManager.getTransaction().commit();

        /*
        select
        bd1_0.id,
        bd1_0.BD_TYPE,
        bd1_0.owner,
        bd1_0.user_id,
        bd1_0.account,
        bd1_0.bank_name,
        bd1_0.swift,
        bd1_0.card_number,
        bd1_0.exp_month,
        bd1_0.exp_year
        from billing_details_st bd1_0
        where bd1_0.swift='swift 1'
        and ba1_0.BD_TYPE='BA'
        * */
    }

    @Test
    void getUserWithBillingDetails() {
        entityManager.clear();

        entityManager.getTransaction().begin();

        User user = entityManager
                .createQuery("select u FROM UserSt u where u.id = 10", User.class)
                .getSingleResult();

        assertThat(user).isNotNull();

        var billingDetails = user.getBillingDetails();

        assertThat(billingDetails).hasSize(2).contains(BANK_ACCOUNT, CREDIT_CARD);

        entityManager.getTransaction().commit();

        /*
        Hibernate: select u1_0.id,u1_0.name from user_st u1_0 where u1_0.id=10
        Hibernate: select bd1_0.user_id,
                    bd1_0.id,
                    bd1_0.BD_TYPE,
                    bd1_0.owner,
                    bd1_0.account,
                    bd1_0.bank_name,
                    bd1_0.swift,
                    bd1_0.card_number,
                    bd1_0.exp_month,
                    bd1_0.exp_year
                    from billing_details_st bd1_0
                    where bd1_0.user_id=?
        * */
    }

    @Test
    void getBillingDetailsByUser() {
        entityManager.clear();

        entityManager.getTransaction().begin();

        List<BillingDetails> billingDetails = entityManager
                .createQuery("select bd FROM BillingDetailsSt bd where bd.user = :user", BillingDetails.class)
                .setParameter("user", USER)
                .getResultList();

        assertThat(billingDetails)
                .hasSize(2);

        var bankAccountDetails = billingDetails.get(0);
        var user = bankAccountDetails.getUser();

        assertThat(user).isNotNull();
        assertThat(user.getName()).isEqualTo("Иванов");

        entityManager.getTransaction().commit();

        /*
         select
         bd1_0.id,
         bd1_0.BD_TYPE,
         bd1_0.owner,
         bd1_0.user_id,
         bd1_0.account,
         bd1_0.bank_name,
         bd1_0.swift,
         bd1_0.card_number,
         bd1_0.exp_month,
         bd1_0.exp_year
         from billing_details_st bd1_0
         where bd1_0.user_id=10

         select u1_0.id,u1_0.name from user_st u1_0 where u1_0.id=?
        * */
    }

}

