package com.github.throyer.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.math.BigDecimal;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.DefaultCellEditor;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;

import org.springframework.stereotype.Component;

import com.github.throyer.modules.transactions.services.TransactionManager;
import com.github.throyer.ui.dialogs.NovaTransacaoDialog;
import com.github.throyer.ui.models.TransacaoTableModel;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class Home extends JFrame {
    
    private final TransactionManager manager;
    
    private JTable transacoesTable;
    private TransacaoTableModel tableModel;
    private JButton incluirButton;
    private JLabel saldoLabel;
    private JLabel entradasLabel;
    private JLabel saidasLabel;
    
    public void initializeUI() {
        initComponents();
        setupLayout();
        setupEvents();
        setupTable();
        atualizarDados();
        
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setTitle("Granas Desktop - Controle Financeiro");
        setSize(800, 600);
        setLocationRelativeTo(null);
        setVisible(true);
    }
    
    private void initComponents() {
        tableModel = new TransacaoTableModel();
        transacoesTable = new JTable(tableModel);
        incluirButton = new JButton("Incluir Nova Transação");
        
        saldoLabel = new JLabel("Saldo: R$ 0,00");
        entradasLabel = new JLabel("Entradas: R$ 0,00");
        saidasLabel = new JLabel("Saídas: R$ 0,00");
        
        // Estilizar labels de resumo
        saldoLabel.setFont(saldoLabel.getFont().deriveFont(Font.BOLD, 16f));
        entradasLabel.setForeground(new Color(0, 128, 0)); // Verde
        saidasLabel.setForeground(new Color(220, 20, 60)); // Vermelho
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        
        // Painel superior com resumo financeiro
        JPanel resumoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        resumoPanel.setBorder(BorderFactory.createTitledBorder("Resumo"));
        resumoPanel.add(saldoLabel);
        resumoPanel.add(Box.createHorizontalStrut(20));
        resumoPanel.add(entradasLabel);
        resumoPanel.add(Box.createHorizontalStrut(20));
        resumoPanel.add(saidasLabel);
        add(resumoPanel, BorderLayout.NORTH);
        
        // Tabela de transações
        JScrollPane scrollPane = new JScrollPane(transacoesTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Transações"));
        add(scrollPane, BorderLayout.CENTER);
        
        // Painel inferior com botão de incluir
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(incluirButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private void setupEvents() {
        incluirButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                abrirDialogoNovaTransacao();
            }
        });
    }
    
    private void setupTable() {
        transacoesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        transacoesTable.setRowHeight(25);
        
        // Configurar larguras das colunas
        transacoesTable.getColumnModel().getColumn(0).setPreferredWidth(80);  // Tipo
        transacoesTable.getColumnModel().getColumn(1).setPreferredWidth(120); // Valor
        transacoesTable.getColumnModel().getColumn(4).setPreferredWidth(250); // Descrição
        transacoesTable.getColumnModel().getColumn(3).setPreferredWidth(120); // Data
        transacoesTable.getColumnModel().getColumn(4).setPreferredWidth(80);  // Ação
        
        // Renderer personalizado para a coluna de ação
        transacoesTable.getColumnModel().getColumn(4).setCellRenderer(new ButtonRenderer());
        transacoesTable.getColumnModel().getColumn(4).setCellEditor(new ButtonEditor());
        
        // Centralizar algumas colunas
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        transacoesTable.getColumnModel().getColumn(0).setCellRenderer(centerRenderer); // Tipo
        transacoesTable.getColumnModel().getColumn(3).setCellRenderer(centerRenderer); // Data
    }
    
    private void abrirDialogoNovaTransacao() {
        NovaTransacaoDialog dialog = new NovaTransacaoDialog(this);
        dialog.setVisible(true);
        
        if (dialog.isConfirmado()) {
            var novaTransacao = dialog.getTransaction();
            manager.create(novaTransacao);
            atualizarDados();
            JOptionPane.showMessageDialog(this, "Transação salva com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void removerTransacao(int row) {
        var transacao = tableModel.getTransacao(row);
        if (transacao != null) {
            int opcao = JOptionPane.showConfirmDialog(
                this,
                "Deseja realmente remover esta transação?",
                "Confirmar Remoção",
                JOptionPane.YES_NO_OPTION
            );
            
            if (opcao == JOptionPane.YES_OPTION) {
                manager.remove(transacao.getId());
                atualizarDados();
                JOptionPane.showMessageDialog(this, "Transação removida com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }
    
    private void atualizarDados() {
        var summary = manager.summary();

        // Atualizar tabela
        tableModel.setTransacoes(summary.getTransactions());
        
        // Atualizar resumo
        BigDecimal saldo = summary.getBalance();
        BigDecimal entradas = summary.getIncoming();
        BigDecimal saidas = summary.getOutcome();
        
        saldoLabel.setText(String.format("Saldo: R$ %.2f", saldo));
        entradasLabel.setText(String.format("Entradas: R$ %.2f", entradas));
        saidasLabel.setText(String.format("Saídas: R$ %.2f", saidas));
        
        // Colorir saldo baseado no valor
        if (saldo.compareTo(BigDecimal.ZERO) >= 0) {
            saldoLabel.setForeground(new Color(0, 128, 0)); // Verde
        } else {
            saldoLabel.setForeground(new Color(220, 20, 60)); // Vermelho
        }
    }
    
    // Renderer para botão na tabela
    private class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
        }
        
        @Override
        public java.awt.Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            setText("Remover");
            return this;
        }
    }
    
    // Editor para botão na tabela
    private class ButtonEditor extends DefaultCellEditor {
        private JButton button;
        private int currentRow;
        
        public ButtonEditor() {
            super(new JCheckBox());
            button = new JButton("Remover");
            button.setOpaque(true);
            button.addActionListener(e -> {
                fireEditingStopped();
                removerTransacao(currentRow);
            });
        }
        
        @Override
        public java.awt.Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            currentRow = row;
            return button;
        }
        
        @Override
        public Object getCellEditorValue() {
            return "Remover";
        }
    }
}