package com.example.demo.tableperclass;

import com.example.demo.tableperclass.entity.BankAccount;
import com.example.demo.tableperclass.entity.BillingDetails;
import com.example.demo.tableperclass.entity.User;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.example.demo.tableperclass.EntityData.BANK_ACCOUNT;
import static com.example.demo.tableperclass.EntityData.BILLING_DETAILS;
import static com.example.demo.tableperclass.EntityData.CREDIT_CARD;
import static com.example.demo.tableperclass.EntityData.USER;
import static org.assertj.core.api.Assertions.*;

public class TablePerClassTest {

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
        Hibernate: insert into user_tpc (name,id) values (?,?)
        Hibernate: insert into bank_account_tpc (owner,account,bank_name,swift,id) values (?,?,?,?,?)
        Hibernate: insert into credit_card_tpc (owner,card_number,exp_month,exp_year,id) values (?,?,?,?,?)
         */
    }

    @AfterAll
    public static void shutdown() {
        entityManager.getTransaction().begin();
        entityManager
                .createQuery("delete from BillingDetailsTpc ")
                .executeUpdate();

        entityManager.createQuery("delete from UserTpc ").executeUpdate();

        entityManager.getTransaction().commit();

        if (entityManager != null && entityManager.isOpen()) {
            entityManager.close();
        }
        if (factory != null && factory.isOpen()) {
            factory.close();
        }

        /*
                with id_cte (id) as materialized (
                            select bd1_0.id
                            from (
                                    select
                                    id,
                                    owner,
                                    account,
                                    bank_name,
                                    swift,
                                    cast(null as text) as card_number,
                                    cast(null as text) as exp_month,
                                    cast(null as text) as exp_year,
                                    1 as clazz_
                                    from bank_account_tpc

                                    union all

                                    select
                                    id,
                                    owner,
                                    cast(null as text) as account,
                                    cast(null as text) as bank_name,
                                    cast(null as text) as swift,
                                    card_number,
                                    exp_month,
                                    exp_year,
                                    2 as clazz_
                                    from credit_card_tpc
                                ) bd1_0),
                delete_cte_bank_account_tpc (id) as (
                                    delete from bank_account_tpc bd1_0
                                    where bd1_0.id in (
                                        select id.id from id_cte id
                                        ) returning id
                                    ),
                delete_cte_credit_card_tpc (id) as (
                                    delete from credit_card_tpc bd1_0
                                    where bd1_0.id in (
                                        select id.id from id_cte id
                                        ) returning id
                                    )
        select count(*) from id_cte id
        * */
    }

    @Test
    void getBillingDetails() {
        entityManager.getTransaction().begin();

        List<BillingDetails> billingDetails = entityManager
                .createQuery("select bd from BillingDetailsTpc bd", BillingDetails.class)
                .getResultList();

        assertThat(billingDetails).hasSize(2).contains(BANK_ACCOUNT, CREDIT_CARD);

        entityManager.getTransaction().commit();

        /*
        select
        bd1_0.id,
        bd1_0.clazz_,
        bd1_0.owner,
        bd1_0.account,
        bd1_0.bank_name,
        bd1_0.swift,
        bd1_0.card_number,
        bd1_0.exp_month,
        bd1_0.exp_year
        from (
            select
            id,
            owner,
            account,
            bank_name,
            swift,
            cast(null as text) as card_number,
            cast(null as text) as exp_month,
            cast(null as text) as exp_year,
            1 as clazz_
            from bank_account_tpc

            union all

            select
            id,
            owner,
            cast(null as text) as account,
            cast(null as text) as bank_name,
            cast(null as text) as swift,
            card_number,
            exp_month,
            exp_year,
            2 as clazz_
            from credit_card_tpc
            ) bd1_0
        * */
    }

    @Test
    void getBillingDetailsById() {
        entityManager.getTransaction().begin();

        BillingDetails billingDetails = entityManager
                .createQuery("select bd from BillingDetailsTpc bd where id = 1", BillingDetails.class)
                .getSingleResult();

        assertThat(billingDetails).isEqualTo(BANK_ACCOUNT);

        entityManager.getTransaction().commit();

        /*
        select
        bd1_0.id,
        bd1_0.clazz_,
        bd1_0.owner,
        bd1_0.account,
        bd1_0.bank_name,
        bd1_0.swift,
        bd1_0.card_number,
        bd1_0.exp_month,
        bd1_0.exp_year
        from (
            select
            id,
            owner,
            account,
            bank_name,
            swift,
            cast(null as text) as card_number,
            cast(null as text) as exp_month,
            cast(null as text) as exp_year,
            1 as clazz_
            from bank_account_tpc

            union all

            select
            id,
            owner,
            cast(null as text) as account,
            cast(null as text) as bank_name,
            cast(null as text) as swift,
            card_number,
            exp_month,
            exp_year,
            2 as clazz_
            from credit_card_tpc
            ) bd1_0
       where bd1_0.id=1
        * */
    }

    @Test
    void getBankAccountById() {
        entityManager.getTransaction().begin();

        BillingDetails billingDetails = entityManager
                .createQuery("select ba FROM BankAccountTpc ba where ba.id = 1", BankAccount.class)
                .getSingleResult();

        assertThat(billingDetails).isEqualTo(BANK_ACCOUNT);

        entityManager.getTransaction().commit();

        /*
        select ba1_0.id,ba1_0.owner,ba1_0.account,ba1_0.bank_name,ba1_0.swift from bank_account_tpc ba1_0 where ba1_0.id=1
        * */
    }

    @Test
    void getBillingDetailsBySwift() {
        entityManager.getTransaction().begin();

        BillingDetails billingDetails = entityManager
                .createQuery("select bd from BillingDetailsTpc bd where swift = 'swift 1'", BillingDetails.class)
                .getSingleResult();

        assertThat(billingDetails).isEqualTo(BANK_ACCOUNT);

        entityManager.getTransaction().commit();

        /*
        select
        bd1_0.id,
        bd1_0.clazz_,
        bd1_0.owner,
        bd1_0.account,
        bd1_0.bank_name,
        bd1_0.swift,
        bd1_0.card_number,
        bd1_0.exp_month,
        bd1_0.exp_year
        from (
            select
            id,
            owner,
            account,
            bank_name,
            swift,
            cast(null as text) as card_number,
            cast(null as text) as exp_month,
            cast(null as text) as exp_year,
            1 as clazz_
            from bank_account_tpc

            union all

            select
            id,
            owner,
            cast(null as text) as account,
            cast(null as text) as bank_name,
            cast(null as text) as swift,
            card_number,
            exp_month,
            exp_year,
            2 as clazz_
            from credit_card_tpc
            ) bd1_0
       where bd1_0.swift='swift 1'
        * */
    }

    @Test
    void getBankAccountBySwift() {
        entityManager.getTransaction().begin();

        BillingDetails billingDetails = entityManager
                .createQuery("select ba FROM BankAccountTpc ba where ba.swift = 'swift 1'", BankAccount.class)
                .getSingleResult();

        assertThat(billingDetails).isEqualTo(BANK_ACCOUNT);

        entityManager.getTransaction().commit();

        /*
        select ba1_0.id,ba1_0.owner,ba1_0.account,ba1_0.bank_name,ba1_0.swift from bank_account_tpc ba1_0 where ba1_0.swift='swift 1'
        * */
    }

    @Test
    void getUserWithBillingDetails() {
        entityManager.clear();

        entityManager.getTransaction().begin();

        User user = entityManager
                .createQuery("select u FROM UserTpc u where u.id = 10", User.class)
                .getSingleResult();

        assertThat(user).isNotNull();

        var billingDetails = user.getBillingDetails();

        assertThat(billingDetails).hasSize(2).contains(BANK_ACCOUNT, CREDIT_CARD);

        entityManager.getTransaction().commit();

    /*
    Hibernate: select u1_0.id,u1_0.name from user_tpc u1_0 where u1_0.id=10
    Hibernate: select
    bd1_0.user_id,
    bd1_0.id,
    bd1_0.clazz_,
    bd1_0.owner,
    bd1_0.account,
    bd1_0.bank_name,
    bd1_0.swift,
    bd1_0.card_number,
    bd1_0.exp_month,
    bd1_0.exp_year
    from (
        select id,
        owner,
        user_id,
        account,
        bank_name,
        swift,
        cast(null as text) as card_number,
        cast(null as text) as exp_month,
        cast(null as text) as exp_year,
        1 as clazz_ from bank_account_tpc

        union all

        select id,
        owner,
        user_id,
        cast(null as text) as account,
        cast(null as text) as bank_name,
        cast(null as text) as swift,
        card_number,
        exp_month,
        exp_year,
        2 as clazz_
        from credit_card_tpc
        ) bd1_0
        where bd1_0.user_id=?
    * */
    }

    @Test
    void getBillingDetailsByUser() {
        entityManager.clear();

        entityManager.getTransaction().begin();

        List<BillingDetails> billingDetails = entityManager
                .createQuery("select bd FROM BillingDetailsTpc bd where bd.user = :user", BillingDetails.class)
                .setParameter("user", USER)
                .getResultList();

        assertThat(billingDetails)
                .hasSize(2).contains(BANK_ACCOUNT, CREDIT_CARD);

        var bankAccountDetails = billingDetails.get(0);
        var user = bankAccountDetails.getUser();

        assertThat(user).isNotNull();
        assertThat(user.getName()).isEqualTo("Иванов");

        entityManager.getTransaction().commit();

        /*
        Hibernate: select
        bd1_0.id,
        bd1_0.clazz_,
        bd1_0.owner,
        bd1_0.user_id,
        bd1_0.account,
        bd1_0.bank_name,
        bd1_0.swift,
        bd1_0.card_number,
        bd1_0.exp_month,
        bd1_0.exp_year
        from
            (select
            id,
            owner,
            user_id,
            account,
            bank_name,
            swift,
            cast(null as text) as card_number,
            cast(null as text) as exp_month,
            cast(null as text) as exp_year,
            1 as clazz_
            from bank_account_tpc

            union all
            select
            id,
            owner,
            user_id,
            cast(null as text) as account,
            cast(null as text) as bank_name,
            cast(null as text) as swift,
            card_number,
            exp_month,
            exp_year,
            2 as clazz_
            from credit_card_tpc) bd1_0
            where bd1_0.user_id=?

        Hibernate: select u1_0.id,u1_0.name from user_tpc u1_0 where u1_0.id=?
        * */
    }
}

