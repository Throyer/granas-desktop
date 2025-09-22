package com.github.throyer.ui.models;

import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import com.github.throyer.modules.transactions.persistence.entitites.Transaction;
import com.github.throyer.ui.dtos.TransactionDTO;

public class TransacaoTableModel extends AbstractTableModel {

  private final String[] colunas = { "Tipo", "Valor (R$)", "Descrição", "Data", "Ação" };
  private List<Transaction> transacoes = new ArrayList<>();

  @Override
  public int getRowCount() {
    return transacoes.size();
  }

  @Override
  public int getColumnCount() {
    return colunas.length;
  }

  @Override
  public String getColumnName(int column) {
    return colunas[column];
  }

  @Override
  public Object getValueAt(int rowIndex, int columnIndex) {
    var transaction = transacoes.get(rowIndex);
    var dto = new TransactionDTO(transaction);

    return switch (columnIndex) {
      case 0 -> dto.getType();
      case 1 -> dto.getAmount();
      case 2 -> dto.getDescription();
      case 3 -> dto.getAt();
      case 4 -> "Remover";
      default -> "";
    };
  }

  @Override
  public Class<?> getColumnClass(int columnIndex) {
    return switch (columnIndex) {
      case 0 -> Long.class;
      case 1, 2, 3, 4 -> String.class;
      default -> Object.class;
    };
  }

  @Override
  public boolean isCellEditable(int rowIndex, int columnIndex) {
    return columnIndex == 4; // Apenas a coluna de ação é editável
  }

  public void setTransacoes(List<Transaction> transacoes) {
    this.transacoes = new ArrayList<>(transacoes);
    fireTableDataChanged();
  }

  public Transaction getTransacao(int rowIndex) {
    if (rowIndex >= 0 && rowIndex < transacoes.size()) {
      return transacoes.get(rowIndex);
    }
    return null;
  }

  public void removeTransacao(int rowIndex) {
    if (rowIndex >= 0 && rowIndex < transacoes.size()) {
      transacoes.remove(rowIndex);
      fireTableRowsDeleted(rowIndex, rowIndex);
    }
  }
}