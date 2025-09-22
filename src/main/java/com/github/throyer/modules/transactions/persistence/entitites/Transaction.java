package com.github.throyer.modules.transactions.persistence.entitites;

import static com.github.throyer.modules.transactions.persistence.entitites.TransactionType.OUTCOME;
import static jakarta.persistence.GenerationType.IDENTITY;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import org.hibernate.annotations.CreationTimestamp;

import com.github.throyer.modules.transactions.dtos.CreateTransactionData;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Entity(name = "transaction")
@Table(name = "transaction")
@NoArgsConstructor
@AllArgsConstructor
public class Transaction {
  @Id
  @GeneratedValue(strategy = IDENTITY)
  private Long id;

  @Column(name = "description", nullable = true)
  private String description;

  @Column(name = "amount", precision = 10, scale = 2, nullable = true)
  private BigDecimal amount;

  @Column(name = "at", nullable = true)
  private LocalDateTime at;

  @Enumerated(EnumType.STRING)
  @Column(name = "type")
  private TransactionType type;

  @CreationTimestamp
  @Column(name = "created_at", nullable = true)
  private LocalDateTime createdAt;

  public Transaction(CreateTransactionData data) {
    this.id = null;
    this.description = data.getDescription();
    this.amount = data.getAmount();
    this.at = data.getAt();

    this.type = Optional.of(data)
      .map(CreateTransactionData::getType)
      .map(TransactionType::valueOf)
      .orElse(OUTCOME);

    this.createdAt = LocalDateTime.now();
  }  
}
