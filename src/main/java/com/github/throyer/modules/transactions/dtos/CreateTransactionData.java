package com.github.throyer.modules.transactions.dtos;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class CreateTransactionData {
  private String type;
  private String description;
  private BigDecimal amount;
  private LocalDateTime at;
}
