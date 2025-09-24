package com.example.demo.mappedsuperclass;

import com.example.demo.mappedsuperclass.entity.BankAccount;
import com.example.demo.mappedsuperclass.entity.BillingDetails;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.example.demo.mappedsuperclass.EntityData.BANK_ACCOUNT;
import static com.example.demo.mappedsuperclass.EntityData.BILLING_DETAILS;
import static com.example.demo.mappedsuperclass.EntityData.CREDIT_CARD;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class MappedSuperClassTest {

    private static EntityManagerFactory factory;
    private static EntityManager entityManager;

    @BeforeAll
    public static void init() {
        factory = Persistence.createEntityManagerFactory("inheritance");
        entityManager = factory.createEntityManager();

        entityManager.getTransaction().begin();

        for (BillingDetails item : BILLING_DETAILS) {
            entityManager.persist(item);
        }

        entityManager.getTransaction().commit();

        /*
        Hibernate: insert into bank_account_msc (account,bank_name,BA_OWNER,swift) values (?,?,?,?) returning id
        Hibernate: insert into credit_card_msc (card_number,exp_month,exp_year,CC_OWNER) values (?,?,?,?) returning id
        * */
    }

    @AfterAll
    public static void shutdown() {
        entityManager.getTransaction().begin();
        entityManager
                .createQuery("DELETE FROM com.example.demo.mappedsuperclass.entity.BillingDetails")
                .executeUpdate();
        entityManager.getTransaction().commit();

        if (entityManager != null && entityManager.isOpen()) {
            entityManager.close();
        }
        if (factory != null && factory.isOpen()) {
            factory.close();
        }

        /*
        Hibernate: delete from bank_account_msc ba1_0
        Hibernate: delete from credit_card_msc cc1_0
        * */
    }

    @Test
    void getBillingDetails() {
        entityManager.getTransaction().begin();

        List<BillingDetails> billingDetails = entityManager
                .createQuery("FROM com.example.demo.mappedsuperclass.entity.BillingDetails", BillingDetails.class)
                .getResultList();

        assertThat(billingDetails)
                .hasSize(2)
                .contains(BANK_ACCOUNT, CREDIT_CARD);

        entityManager.getTransaction().commit();

        /*
        Hibernate: select ba1_0.id,ba1_0.account,ba1_0.bank_name,ba1_0.BA_OWNER,ba1_0.swift from bank_account_msc ba1_0
        Hibernate: select cc1_0.id,cc1_0.card_number,cc1_0.exp_month,cc1_0.exp_year,cc1_0.CC_OWNER from credit_card_msc cc1_0
        * */
    }

    @Test
    void getBillingDetailsById() {
        entityManager.getTransaction().begin();

        BillingDetails billingDetails = entityManager
                .createQuery(
                        "FROM com.example.demo.mappedsuperclass.entity.BillingDetails where id = 1",
                        BillingDetails.class
                )
                .getSingleResult();

        assertThat(billingDetails).isEqualTo(BANK_ACCOUNT);

        entityManager.getTransaction().commit();

        /*
        Hibernate: select ba1_0.id,ba1_0.account,ba1_0.bank_name,ba1_0.BA_OWNER,ba1_0.swift from bank_account_msc ba1_0 where ba1_0.id=1
        Hibernate: select cc1_0.id,cc1_0.card_number,cc1_0.exp_month,cc1_0.exp_year,cc1_0.CC_OWNER from credit_card_msc cc1_0 where cc1_0.id=1
        * */
    }

    @Test
    void getBankAccountById() {
        entityManager.getTransaction().begin();

        BillingDetails billingDetails = entityManager
                .createQuery("select ba FROM BankAccountMsc ba where ba.id = 1", BankAccount.class)
                .getSingleResult();

        assertThat(billingDetails).isEqualTo(BANK_ACCOUNT);

        entityManager.getTransaction().commit();

        /*
        Hibernate: select ba1_0.id,ba1_0.account,ba1_0.bank_name,ba1_0.BA_OWNER,ba1_0.swift from bank_account_msc ba1_0 where ba1_0.id=1
        * */
    }

    @Test
    void getBillingDetailsBySwift() {
        entityManager.getTransaction().begin();

        assertThatThrownBy(() -> entityManager.createQuery(
                "FROM com.example.demo.mappedsuperclass.entity.BillingDetails WHERE swift = 'swift 1'",
                BillingDetails.class
        ).getSingleResult())
                .isInstanceOf(IllegalArgumentException.class);

        entityManager.getTransaction().commit();

        //т.к select выполняется на каждую таблицу отдельный и содержит поля конкретной сущности,
        //то при попытке выполнить второй запрос на поиск по полю, которого нет в таблице, появляется ошибка
    }

    @Test
    void getBankAccountBySwift() {
        entityManager.getTransaction().begin();

        BillingDetails billingDetails = entityManager
                .createQuery("select ba FROM BankAccountMsc ba where ba.swift = 'swift 1'", BankAccount.class)
                .getSingleResult();

        assertThat(billingDetails).isEqualTo(BANK_ACCOUNT);

        entityManager.getTransaction().commit();

        /*
        Hibernate: select ba1_0.id,ba1_0.account,ba1_0.bank_name,ba1_0.BA_OWNER,ba1_0.swift from bank_account_msc ba1_0 where ba1_0.swift='swift 1'
        * */
    }

}
