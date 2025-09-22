package com.github.throyer.modules.transactions.persistence.entitites;

public enum TransactionType {
  INCOME("Entrada"),
  OUTCOME("Saída");

  private final String description;

  private TransactionType(String description) {
    this.description = description;
  }

  public String getDescription() {
    return description;
  }
}