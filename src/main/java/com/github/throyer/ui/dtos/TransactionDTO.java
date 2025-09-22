package com.github.throyer.ui.dtos;

import static com.github.throyer.modules.transactions.persistence.entitites.TransactionType.INCOME;
import static com.github.throyer.modules.transactions.persistence.entitites.TransactionType.OUTCOME;
import static java.time.format.DateTimeFormatter.ofPattern;

import java.text.MessageFormat;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Map;

import com.github.throyer.modules.transactions.persistence.entitites.Transaction;
import com.github.throyer.modules.transactions.persistence.entitites.TransactionType;

import lombok.Getter;

@Getter
public class TransactionDTO {
  private static final Map<TransactionType, String> TYPES = Map.of(
    INCOME, "Entrada",
    OUTCOME, "Saída"
  );

  private String type;
  private String amount;
  private String description;
  private String at;

  public TransactionDTO(Transaction transaction) {
    this.type = TYPES.get(transaction.getType());

    var amount = NumberFormat
    .getCurrencyInstance(new Locale("pt", "BR"))
    .format(transaction.getAmount());

    this.amount = switch (transaction.getType()) {
      case INCOME -> MessageFormat.format("+ {0}", amount);
      case OUTCOME -> MessageFormat.format("- {0}", amount);
    };

    this.description = transaction.getDescription();
    this.at = transaction.getAt().format(ofPattern("dd/MM/yyyy HH:mm"));
  }
}
