package com.github.throyer.modules.transactions.services;

import static com.github.throyer.modules.transactions.persistence.entitites.TransactionType.INCOME;
import static com.github.throyer.modules.transactions.persistence.entitites.TransactionType.OUTCOME;
import static java.math.BigDecimal.ZERO;
import static java.time.temporal.TemporalAdjusters.firstDayOfMonth;
import static java.time.temporal.TemporalAdjusters.lastDayOfMonth;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.function.Predicate;

import org.springframework.stereotype.Service;

import com.github.throyer.modules.transactions.dtos.CreateTransactionData;
import com.github.throyer.modules.transactions.models.TransactionSummary;
import com.github.throyer.modules.transactions.persistence.entitites.Transaction;
import com.github.throyer.modules.transactions.persistence.repositories.TransactionRepository;

import lombok.AllArgsConstructor;

@Service("manager")
@AllArgsConstructor
public class TransactionManager {
  private static final Predicate<Transaction> IS_INCOME = transaction -> transaction.getType().equals(INCOME);
  private static final Predicate<Transaction> IS_OUTCOME = transaction -> transaction.getType().equals(OUTCOME);

  private final TransactionRepository repository;

  public Transaction create(CreateTransactionData transaction) {
    return repository.save(new Transaction(transaction));
  }

  public void remove(Long id) {
    Optional.of(id)
      .filter(repository::existsById)
      .ifPresent(repository::deleteById);
  }

  public TransactionSummary summary() {
    var now = LocalDateTime.now();
    var start = now.with(firstDayOfMonth());
    var end = now.with(lastDayOfMonth());

    var transactions = repository.findByAtBetweenOrderByAtDesc(start, end);

    var income = transactions
    .stream()
    .filter(IS_INCOME)
    .map(Transaction::getAmount)
    .reduce(ZERO, BigDecimal::add);
    
    var outcome = transactions
    .stream()
    .filter(IS_OUTCOME)
    .map(Transaction::getAmount)
    .reduce(ZERO, BigDecimal::add);

    var balance = income.subtract(outcome);

    return new TransactionSummary(
      start,
      end,
      transactions,
      income,
      outcome,
      balance
    );
  }
}
