package br.edu.proo.cutuca.view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import br.edu.proo.cutuca.bo.CheckInBO;
import br.edu.proo.cutuca.exception.CheckInDuplicadoException;
import br.edu.proo.cutuca.exception.PersistenciaException;
import br.edu.proo.cutuca.exception.ValidacaoException;
import br.edu.proo.cutuca.util.Sessao;
import br.edu.proo.cutuca.vo.CheckInVO;
import br.edu.proo.cutuca.vo.UsuarioVO;

public class TelaPrincipal extends JFrame {

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");

    private final CheckInBO checkInBO = new CheckInBO();
    private final UsuarioVO usuario;

    private final JLabel rotuloStatus = new JLabel();
    private final JLabel rotuloTotalMes = new JLabel();
    private final JButton botaoCheckIn = new JButton("Fazer check-in");
    private final DefaultListModel<String> modeloHistorico = new DefaultListModel<>();

    public TelaPrincipal(UsuarioVO usuario) {
        super("Cutuca");
        this.usuario = usuario;

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        add(montarTopo(), BorderLayout.NORTH);
        add(montarCheckIn(), BorderLayout.CENTER);
        add(montarHistorico(), BorderLayout.SOUTH);

        atualizarTela();
        pack();
        setLocationRelativeTo(null);
    }

    private JPanel montarTopo() {
        JPanel painel = new JPanel(new BorderLayout());
        painel.setBorder(BorderFactory.createEmptyBorder(10, 15, 0, 15));

        JLabel saudacao = new JLabel("Olá, " + usuario.getNome() + "!");
        saudacao.setFont(saudacao.getFont().deriveFont(Font.BOLD, 18f));

        JButton botaoDescanso = new JButton("Dias de descanso");
        botaoDescanso.addActionListener(e -> new TelaDiasDescanso(this, usuario).setVisible(true));

        JButton botaoSair = new JButton("Sair");
        botaoSair.addActionListener(e -> sair());

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botoes.add(botaoDescanso);
        botoes.add(botaoSair);

        painel.add(saudacao, BorderLayout.WEST);
        painel.add(botaoSair, BorderLayout.EAST);
        return painel;
    }

    private JPanel montarCheckIn() {
        JPanel painel = new JPanel();
        painel.setLayout(new BoxLayout(painel, BoxLayout.Y_AXIS));
        painel.setBorder(BorderFactory.createTitledBorder("Check-in do dia"));

        rotuloStatus.setAlignmentX(Component.CENTER_ALIGNMENT);
        botaoCheckIn.setAlignmentX(Component.CENTER_ALIGNMENT);
        rotuloTotalMes.setAlignmentX(Component.CENTER_ALIGNMENT);
        botaoCheckIn.addActionListener(e -> fazerCheckIn());

        painel.add(rotuloStatus);
        painel.add(botaoCheckIn);
        painel.add(rotuloTotalMes);
        return painel;
    }

    private JScrollPane montarHistorico() {
        JList<String> lista = new JList<>(modeloHistorico);
        JScrollPane rolagem = new JScrollPane(lista);
        rolagem.setBorder(BorderFactory.createTitledBorder("Meus check-ins"));
        rolagem.setPreferredSize(new Dimension(350, 200));
        return rolagem;
    }

    private void fazerCheckIn() {
        try {
            CheckInVO checkIn = checkInBO.fazerCheckIn(usuario);
            JOptionPane.showMessageDialog(this,
                    "Check-in feito às " + checkIn.getHora().format(FORMATO_HORA) + ". Bora!");
            atualizarTela();
        } catch (CheckInDuplicadoException | ValidacaoException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Check-in", JOptionPane.WARNING_MESSAGE);
        } catch (PersistenciaException e) {
            mostrarErroBanco();
        }
    }

    private void atualizarTela() {
        try {
            boolean feitoHoje = checkInBO.fezCheckInHoje(usuario);
            rotuloStatus.setText(feitoHoje
                    ? "Check-in de hoje feito!"
                    : "Você ainda não fez check-in hoje.");
            botaoCheckIn.setEnabled(!feitoHoje);

            rotuloTotalMes.setText("Check-ins este mês: " + checkInBO.totalNoMesAtual(usuario));

            List<CheckInVO> historico = checkInBO.historico(usuario);
            modeloHistorico.clear();
            for (CheckInVO checkIn : historico) {
                modeloHistorico.addElement(checkIn.getData().format(FORMATO_DATA)
                        + " às " + checkIn.getHora().format(FORMATO_HORA));
            }
        } catch (ValidacaoException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Sessão", JOptionPane.WARNING_MESSAGE);
        } catch (PersistenciaException e) {
            mostrarErroBanco();
        }
    }

    private void sair() {
        Sessao.encerrar();
        dispose();
        new TelaLogin().setVisible(true);
    }

    private void mostrarErroBanco() {
        JOptionPane.showMessageDialog(this, "Erro ao acessar o banco de dados.",
                "Erro", JOptionPane.ERROR_MESSAGE);
    }
}
