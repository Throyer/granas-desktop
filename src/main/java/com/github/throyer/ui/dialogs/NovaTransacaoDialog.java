package com.github.throyer.ui.dialogs;

import static java.math.BigDecimal.ZERO;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.util.Currency;
import java.util.Locale;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFormattedTextField;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import com.github.throyer.modules.transactions.dtos.CreateTransactionData;
import com.github.throyer.modules.transactions.persistence.entitites.TransactionType;

public class NovaTransacaoDialog extends JDialog {

  private JComboBox<TransactionType> tipoComboBox;
  private JTextField valorTextField;
  private JTextArea descricaoTextArea;
  private JButton salvarButton;
  private JButton cancelarButton;

  private CreateTransactionData transaction;
  private boolean confirmado = false;

  public NovaTransacaoDialog(Frame parent) {
    super(parent, "Nova Transação", true);
    initComponents();
    setupLayout();
    setupEvents();
    setLocationRelativeTo(parent);
  }

  private void initComponents() {
    tipoComboBox = new JComboBox<>(TransactionType.values());

    var real = Currency.getInstance("BRL");
    var format = NumberFormat.getInstance();
    format.setCurrency(real);

    valorTextField = new JFormattedTextField(format);
    descricaoTextArea = new JTextArea(3, 20);
    descricaoTextArea.setLineWrap(true);
    descricaoTextArea.setWrapStyleWord(true);

    salvarButton = new JButton("Salvar");
    cancelarButton = new JButton("Cancelar");
  }

  private void setupLayout() {
    setLayout(new BorderLayout());

    JPanel mainPanel = new JPanel(new GridBagLayout());
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(5, 5, 5, 5);

    // Tipo
    gbc.gridx = 0;
    gbc.gridy = 0;
    gbc.anchor = GridBagConstraints.WEST;
    mainPanel.add(new JLabel("Tipo:"), gbc);
    gbc.gridx = 1;
    gbc.fill = GridBagConstraints.HORIZONTAL;
    mainPanel.add(tipoComboBox, gbc);

    // Valor
    gbc.gridx = 0;
    gbc.gridy = 1;
    gbc.fill = GridBagConstraints.NONE;
    mainPanel.add(new JLabel("Valor (R$):"), gbc);
    gbc.gridx = 1;
    gbc.fill = GridBagConstraints.HORIZONTAL;
    mainPanel.add(valorTextField, gbc);

    // Descrição
    gbc.gridx = 0;
    gbc.gridy = 2;
    gbc.fill = GridBagConstraints.NONE;
    gbc.anchor = GridBagConstraints.NORTHWEST;
    mainPanel.add(new JLabel("Descrição:"), gbc);
    gbc.gridx = 1;
    gbc.fill = GridBagConstraints.BOTH;
    gbc.weightx = 1.0;
    gbc.weighty = 1.0;
    mainPanel.add(new JScrollPane(descricaoTextArea), gbc);

    add(mainPanel, BorderLayout.CENTER);

    // Botões
    JPanel buttonPanel = new JPanel(new FlowLayout());
    buttonPanel.add(salvarButton);
    buttonPanel.add(cancelarButton);
    add(buttonPanel, BorderLayout.SOUTH);

    setSize(400, 300);
    setDefaultCloseOperation(DISPOSE_ON_CLOSE);
  }

  private void setupEvents() {
    salvarButton.addActionListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent event) {
        if (validarCampos()) {
          criarTransacao();
          confirmado = true;
          dispose();
        }
      }
    });

    cancelarButton.addActionListener(event -> dispose());
  }

  private boolean validarCampos() {
    if (valorTextField.getText().trim().isEmpty()) {
      JOptionPane.showMessageDialog(this, "O valor é obrigatório!", "Erro", JOptionPane.ERROR_MESSAGE);
      valorTextField.requestFocus();
      return false;
    }

    try {
      BigDecimal valor = new BigDecimal(valorTextField.getText().replace(",", "."));
      if (valor.compareTo(BigDecimal.ZERO) <= 0) {
        JOptionPane.showMessageDialog(this, "O valor deve ser maior que zero!", "Erro", JOptionPane.ERROR_MESSAGE);
        valorTextField.requestFocus();
        return false;
      }
    } catch (NumberFormatException ex) {
      JOptionPane.showMessageDialog(this, "Valor inválido! Use apenas números.", "Erro", JOptionPane.ERROR_MESSAGE);
      valorTextField.requestFocus();
      return false;
    }

    return true;
  }

  private BigDecimal getAmount() {
    try {
      var format = new DecimalFormat("#,##0.00", new DecimalFormatSymbols(new Locale("pt", "BR")));
      var number = format.parse(valorTextField.getText());
      return new BigDecimal(number.toString());
    } catch (Exception exception) {
      return ZERO;
    }
  }

  private void criarTransacao() {
    var type = (TransactionType) tipoComboBox.getSelectedItem();
    var description = descricaoTextArea.getText().trim();
    var amount = getAmount();
    var at = LocalDateTime.now();

    transaction = new CreateTransactionData(
      type.name(),
      description,
      amount,
      at
    );
  }

  public CreateTransactionData getTransaction() {
    return transaction;
  }

  public boolean isConfirmado() {
    return confirmado;
  }
}