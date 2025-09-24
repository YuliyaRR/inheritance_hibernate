package com.example.demo.joined.entity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Setter
@Getter
@SuperBuilder(toBuilder = true)
@AllArgsConstructor
@NoArgsConstructor
@Entity(name = "BillingDetailsJ")
@Table(name = "billing_details_j")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class BillingDetails {

    @Id
    @EqualsAndHashCode.Include
    private Long id;

    @NotNull// игнорируется при генерации схемы
    @Column(nullable = false)//учитывается при генерации  схемы
    @EqualsAndHashCode.Include
    private String owner;

    @ManyToOne(fetch = FetchType.LAZY)
    private User user;
}
