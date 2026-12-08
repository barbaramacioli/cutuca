package br.edu.proo.cutuca.view;

import java.awt.GridLayout;
import java.time.DayOfWeek;
import java.time.format.TextStyle;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import br.edu.proo.cutuca.bo.UsuarioBO;
import br.edu.proo.cutuca.exception.PersistenciaException;
import br.edu.proo.cutuca.exception.ValidacaoException;
import br.edu.proo.cutuca.vo.UsuarioVO;

public class TelaDiasDescanso extends JDialog {

    private static final Locale PORTUGUES = Locale.of("pt", "BR");

    private final UsuarioBO usuarioBO = new UsuarioBO();
    private final UsuarioVO usuario;
    private final Map<DayOfWeek, JCheckBox> caixas = new EnumMap<>(DayOfWeek.class);

    public TelaDiasDescanso(JFrame dono, UsuarioVO usuario) {
        super(dono, "Cutuca - Dias de descanso", true);
        this.usuario = usuario;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setContentPane(montarFormulario());
        pack();
        setLocationRelativeTo(dono);
    }

    private JPanel montarFormulario() {
        JPanel painel = new JPanel(new GridLayout(0, 1, 5, 5));
        painel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        painel.add(new JLabel("Nesses dias, ninguém pode te cobrar:"));

        for (DayOfWeek dia : DayOfWeek.values()) {
            JCheckBox caixa = new JCheckBox(nomeDoDia(dia));
            caixa.setSelected(usuario.getDiasDescanso().contains(dia));
            caixas.put(dia, caixa);
            painel.add(caixa);
        }

        JButton botaoSalvar = new JButton("Salvar");
        botaoSalvar.addActionListener(e -> salvar());
        getRootPane().setDefaultButton(botaoSalvar);
        painel.add(botaoSalvar);
        return painel;
    }

    private void salvar() {
        Set<DayOfWeek> escolhidos = EnumSet.noneOf(DayOfWeek.class);
        for (Map.Entry<DayOfWeek, JCheckBox> item : caixas.entrySet()) {
            if (item.getValue().isSelected()) {
                escolhidos.add(item.getKey());
            }
        }

        try {
            usuarioBO.definirDiasDescanso(usuario, escolhidos);
            JOptionPane.showMessageDialog(this, "Dias de descanso salvos.");
            dispose();
        } catch (ValidacaoException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Dias de descanso", JOptionPane.WARNING_MESSAGE);
        } catch (PersistenciaException e) {
            JOptionPane.showMessageDialog(this, "Erro ao acessar o banco de dados.",
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String nomeDoDia(DayOfWeek dia) {
        String nome = dia.getDisplayName(TextStyle.FULL, PORTUGUES);
        return nome.substring(0, 1).toUpperCase(PORTUGUES) + nome.substring(1);
    }
}