package com.example.demo.joined;

import com.example.demo.joined.entity.BankAccount;
import com.example.demo.joined.entity.BillingDetails;
import com.example.demo.joined.entity.User;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.example.demo.joined.EntityData.BANK_ACCOUNT;
import static com.example.demo.joined.EntityData.BILLING_DETAILS;
import static com.example.demo.joined.EntityData.CREDIT_CARD;
import static com.example.demo.joined.EntityData.USER;
import static org.assertj.core.api.Assertions.assertThat;

public class JoinedTest {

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
        Hibernate: insert into user_j (name,id) values (?,?)
        Hibernate: insert into billing_details_j (owner,user_id,id) values (?,?,?)
        Hibernate: insert into bank_account_j (account,bank_name,swift,id) values (?,?,?,?)
        Hibernate: insert into billing_details_j (owner,user_id,id) values (?,?,?)
        Hibernate: insert into credit_card_j (card_number,exp_month,exp_year,CREDIT_CARD_ID) values (?,?,?,?)
         */
    }

    @AfterAll
    public static void shutdown() {
        entityManager.getTransaction().begin();

        entityManager
                .createQuery("delete from BillingDetailsJ ")
                .executeUpdate();
        entityManager.createQuery("delete from UserJ ").executeUpdate();

        entityManager.getTransaction().commit();

        if (entityManager != null && entityManager.isOpen()) {
            entityManager.close();
        }
        if (factory != null && factory.isOpen()) {
            factory.close();
        }

        /*
        Hibernate: with id_cte (id) as materialized (
                select bd1_0.id
                from billing_details_j bd1_0
                left join credit_card_j bd1_1 on bd1_0.id=bd1_1.CREDIT_CARD_ID
                left join bank_account_j bd1_2 on bd1_0.id=bd1_2.id),
            delete_cte_credit_card_j (id) as (
                delete from credit_card_j bd1_1
                where bd1_1.CREDIT_CARD_ID in (select id.id from id_cte id)
                returning CREDIT_CARD_ID),
             delete_cte_bank_account_j (id) as (
                delete from bank_account_j bd1_2
                where bd1_2.id in (select id.id from id_cte id)
                returning id),
             delete_cte_billing_details_j (id) as (
                delete from billing_details_j bd1_0
                where bd1_0.id in (select id.id from id_cte id)
                returning id)
        select count(*) from id_cte id

        Hibernate: delete from user_j u1_0
         */
    }

    @Test
    void getBillingDetails() {
        entityManager.getTransaction().begin();

        List<BillingDetails> billingDetails = entityManager
                .createQuery("select bd from BillingDetailsJ bd", BillingDetails.class)
                .getResultList();

        assertThat(billingDetails).hasSize(2).contains(BANK_ACCOUNT, CREDIT_CARD);

        entityManager.getTransaction().commit();

        /**
         Hibernate:
         select
             bd1_0.id,
             case
                when bd1_1.id is not null then 1
                when bd1_2.CREDIT_CARD_ID is not null then 2
             end,
             bd1_0.owner,
             bd1_0.user_id,
             bd1_1.account,
             bd1_1.bank_name,
             bd1_1.swift,
             bd1_2.card_number,
             bd1_2.exp_month,
             bd1_2.exp_year
         from billing_details_j bd1_0
         left join bank_account_j bd1_1 on bd1_0.id=bd1_1.id
         left join credit_card_j bd1_2 on bd1_0.id=bd1_2.CREDIT_CARD_ID
         */

    }

    @Test
    void getBillingDetailsById() {
        entityManager.getTransaction().begin();

        BillingDetails billingDetails = entityManager
                .createQuery("select bd from BillingDetailsJ bd where id = 1", BillingDetails.class)
                .getSingleResult();

        assertThat(billingDetails).isEqualTo(BANK_ACCOUNT);

        entityManager.getTransaction().commit();

        /*
        select
            bd1_0.id,
            case
                when bd1_1.id is not null then 1
                when bd1_2.CREDIT_CARD_ID is not null then 2
            end,
            bd1_0.owner,
            bd1_0.user_id,
            bd1_1.account,
            bd1_1.bank_name,
            bd1_1.swift,
            bd1_2.card_number,
            bd1_2.exp_month,
            bd1_2.exp_year
        from billing_details_j bd1_0
        left join bank_account_j bd1_1 on bd1_0.id=bd1_1.id
        left join credit_card_j bd1_2 on bd1_0.id=bd1_2.CREDIT_CARD_ID
        where bd1_0.id=1
        * */
    }

    @Test
    void getBankAccountById() {
        entityManager.getTransaction().begin();

        BillingDetails billingDetails = entityManager
                .createQuery("SELECT ba FROM BankAccountJ ba", BankAccount.class)
                .getSingleResult();

        assertThat(billingDetails).isExactlyInstanceOf(BankAccount.class);

        entityManager.getTransaction().commit();

        /*
        select
            ba1_0.id,
            ba1_1.owner,
            ba1_1.user_id,
            ba1_0.account,
            ba1_0.bank_name,
            ba1_0.swift
         from bank_account_j ba1_0
         join billing_details_j ba1_1 on ba1_0.id=ba1_1.id
        * */
    }

    @Test
    void getBillingDetailsBySwift() {
        entityManager.getTransaction().begin();

        BillingDetails billingDetails = entityManager
                .createQuery("select bd from BillingDetailsJ bd where swift = 'swift 1'", BillingDetails.class)
                .getSingleResult();

        assertThat(billingDetails).isEqualTo(BANK_ACCOUNT);

        entityManager.getTransaction().commit();

        /*
        select
            bd1_0.id,
            case
                when bd1_1.id is not null then 1
                when bd1_2.CREDIT_CARD_ID is not null then 2
            end,
            bd1_0.owner,
            bd1_0.user_id,
            bd1_1.account,
            bd1_1.bank_name,
            bd1_1.swift,
            bd1_2.card_number,
            bd1_2.exp_month,
            bd1_2.exp_year
         from billing_details_j bd1_0
         left join bank_account_j bd1_1 on bd1_0.id=bd1_1.id
         left join credit_card_j bd1_2 on bd1_0.id=bd1_2.CREDIT_CARD_ID
         where bd1_1.swift='swift 1'
        * */
    }

    @Test
    void getBankAccountBySwift() {
        entityManager.getTransaction().begin();

        BillingDetails billingDetails = entityManager
                .createQuery(
                        "SELECT bd FROM BillingDetailsJ bd WHERE bd.swift = 'swift 1'",
                        BankAccount.class
                )
                .getSingleResult();

        assertThat(billingDetails).isExactlyInstanceOf(BankAccount.class);

        entityManager.getTransaction().commit();

        /*
        select
            bd1_0.id,
            case
                when bd1_1.id is not null then 1
                when bd1_2.CREDIT_CARD_ID is not null then 2
            end,
            bd1_0.owner,
            bd1_0.user_id,
            bd1_1.account,
            bd1_1.bank_name,
            bd1_1.swift,
            bd1_2.card_number,
            bd1_2.exp_month,
            bd1_2.exp_year
        from billing_details_j bd1_0
        left join bank_account_j bd1_1 on bd1_0.id=bd1_1.id
        left join credit_card_j bd1_2 on bd1_0.id=bd1_2.CREDIT_CARD_ID
        where bd1_1.swift='swift 1'
        * */
    }

    @Test
    void getUserWithBillingDetails() {
        entityManager.clear();

        entityManager.getTransaction().begin();

        User user = entityManager
                .createQuery("select u FROM UserJ u where u.id = 10", User.class)
                .getSingleResult();

        assertThat(user).isNotNull();

        var billingDetails = user.getBillingDetails();

        assertThat(billingDetails).hasSize(2).contains(BANK_ACCOUNT, CREDIT_CARD);

        entityManager.getTransaction().commit();

        /*
        Hibernate: select u1_0.id,u1_0.name from user_j u1_0 where u1_0.id=10
        Hibernate: select
                        bd1_0.user_id,
                        bd1_0.id,
                        case
                            when bd1_1.id is not null then 1
                            when bd1_2.CREDIT_CARD_ID is not null then 2
                        end,
                        bd1_0.owner,
                        bd1_1.account,
                        bd1_1.bank_name,
                        bd1_1.swift,
                        bd1_2.card_number,
                        bd1_2.exp_month,
                        bd1_2.exp_year
                    from billing_details_j bd1_0
                    left join bank_account_j bd1_1 on bd1_0.id=bd1_1.id
                    left join credit_card_j bd1_2 on bd1_0.id=bd1_2.CREDIT_CARD_ID
                    where bd1_0.user_id=?
        * */
    }

    @Test
    void getBillingDetailsByUser() {
        entityManager.clear();

        entityManager.getTransaction().begin();

        List<BillingDetails> billingDetails = entityManager
                .createQuery("select bd FROM BillingDetailsJ bd where bd.user = :user", BillingDetails.class)
                .setParameter("user", USER)
                .getResultList();

        assertThat(billingDetails).hasSize(2).contains(BANK_ACCOUNT, CREDIT_CARD);

        var bankAccountDetails = billingDetails.get(0);
        var user = bankAccountDetails.getUser();

        assertThat(user).isNotNull();
        assertThat(user.getName()).isEqualTo("Иванов");

        entityManager.getTransaction().commit();

        /*
        Hibernate: select
                        bd1_0.id,
                        case
                            when bd1_1.id is not null then 1
                            when bd1_2.CREDIT_CARD_ID is not null then 2
                        end,
                        bd1_0.owner,
                        bd1_0.user_id,
                        bd1_1.account,
                        bd1_1.bank_name,
                        bd1_1.swift,
                        bd1_2.card_number,
                        bd1_2.exp_month,
                        bd1_2.exp_year
                    from billing_details_j bd1_0 left
                    join bank_account_j bd1_1 on bd1_0.id=bd1_1.id
                    left join credit_card_j bd1_2 on bd1_0.id=bd1_2.CREDIT_CARD_ID
                    where bd1_0.user_id=?

        Hibernate: select u1_0.id,u1_0.name from user_j u1_0 where u1_0.id=?
        * */
    }
}
