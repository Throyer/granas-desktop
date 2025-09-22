package com.github.throyer.modules.transactions.persistence.repositories;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.github.throyer.modules.transactions.persistence.entitites.Transaction;
import com.github.throyer.modules.transactions.persistence.entitites.TransactionType;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
  List<Transaction> findByAtBetweenOrderByAtDesc(LocalDateTime start, LocalDateTime end);
  List<Transaction> findByTypeOrderByAtDesc(TransactionType type);

  // language=SQL
  @Query("SELECT SUM(t.amount) FROM transaction t WHERE t.type = ?1")
  BigDecimal sum(TransactionType type);
}