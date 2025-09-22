package com.github.throyer.modules.transactions.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.github.throyer.modules.transactions.persistence.entitites.Transaction;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class TransactionSummary {
  private final LocalDateTime start;
  private final LocalDateTime end;
  private final List<Transaction> transactions;
  private final BigDecimal incoming;
  private final BigDecimal outcome;
  private final BigDecimal balance;
}
