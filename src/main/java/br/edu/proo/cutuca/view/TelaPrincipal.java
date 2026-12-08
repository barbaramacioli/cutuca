package br.edu.proo.cutuca.view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;

import br.edu.proo.cutuca.bo.AmizadeBO;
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
    private final AmizadeBO amizadeBO = new AmizadeBO();
    private final UsuarioVO usuario;

    private final JLabel rotuloStatus = new JLabel();
    private final JLabel rotuloTotalMes = new JLabel();
    private final JButton botaoCheckIn = new JButton("Fazer check-in");
    private final DefaultListModel<String> modeloHistorico = new DefaultListModel<>();
    private final DefaultListModel<String> modeloAmigos = new DefaultListModel<>();
    private final JList<String> listaAmigos = new JList<>(modeloAmigos);
    private final List<UsuarioVO> amigosExibidos = new ArrayList<>();

    public TelaPrincipal(UsuarioVO usuario) {
        super("Cutuca");
        this.usuario = usuario;

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        add(montarTopo(), BorderLayout.NORTH);

        JPanel secoes = new JPanel(new GridLayout(2, 1, 0, 10));
        secoes.setBorder(BorderFactory.createEmptyBorder(0, 15, 15, 15));
        secoes.add(montarCheckIns());
        secoes.add(montarAmigos());
        add(secoes, BorderLayout.CENTER);

        atualizarTela();
        pack();
        setLocationRelativeTo(null);
    }

    private JPanel montarTopo() {
        JPanel painel = new JPanel(new BorderLayout());
        painel.setBorder(BorderFactory.createEmptyBorder(10, 15, 0, 15));

        JLabel saudacao = new JLabel("Olá, " + usuario.getNome() + "!");
        saudacao.setFont(saudacao.getFont().deriveFont(Font.BOLD, 18f));

        JButton botaoGrupos = new JButton("Grupos");
        botaoGrupos.addActionListener(e -> {
            new TelaGrupos(this, usuario).setVisible(true);
            atualizarTela(); // amizades podem ter mudado na tela de grupos
        });

        JButton botaoDescanso = new JButton("Dias de descanso");
        botaoDescanso.addActionListener(e -> new TelaDiasDescanso(this, usuario).setVisible(true));

        JButton botaoSair = new JButton("Sair");
        botaoSair.addActionListener(e -> sair());

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botoes.add(botaoGrupos);
        botoes.add(botaoDescanso);
        botoes.add(botaoSair);

        painel.add(saudacao, BorderLayout.WEST);
        painel.add(botoes, BorderLayout.EAST);
        return painel;
    }

    private JPanel montarCheckIns() {
        rotuloStatus.setFont(rotuloStatus.getFont().deriveFont(Font.BOLD, 14f));
        botaoCheckIn.addActionListener(e -> fazerCheckIn());

        JPanel textos = new JPanel(new GridLayout(0, 1, 0, 4));
        textos.add(rotuloStatus);
        textos.add(rotuloTotalMes);

        JPanel resumo = new JPanel(new BorderLayout(10, 0));
        resumo.setBorder(BorderFactory.createEmptyBorder(5, 5, 10, 5));
        resumo.add(textos, BorderLayout.CENTER);
        resumo.add(botaoCheckIn, BorderLayout.EAST);

        JList<String> lista = new JList<>(modeloHistorico);
        JScrollPane rolagem = new JScrollPane(lista);
        rolagem.setPreferredSize(new Dimension(580, 150));

        JPanel painel = new JPanel(new BorderLayout(5, 5));
        painel.setBorder(BorderFactory.createTitledBorder("Meus check-ins"));
        painel.add(resumo, BorderLayout.NORTH);
        painel.add(rolagem, BorderLayout.CENTER);
        return painel;
    }

    private JPanel montarAmigos() {
        listaAmigos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane rolagem = new JScrollPane(listaAmigos);
        rolagem.setPreferredSize(new Dimension(580, 150));

        JButton botaoGerenciar = new JButton("Adicionar ou remover amigos");
        botaoGerenciar.addActionListener(e -> {
            new TelaAmigos(this, usuario).setVisible(true);
            atualizarTela();
        });

        JButton botaoMuralAmigo = new JButton("Abrir mural do amigo");
        botaoMuralAmigo.addActionListener(e -> abrirMuralDoAmigo());

        JButton botaoMeuMural = new JButton("Meu mural");
        botaoMeuMural.addActionListener(e -> new TelaMural(this, usuario, usuario).setVisible(true));

        JPanel botoes = new JPanel(new GridLayout(1, 0, 8, 0));
        botoes.add(botaoGerenciar);
        botoes.add(botaoMuralAmigo);
        botoes.add(botaoMeuMural);

        JPanel painel = new JPanel(new BorderLayout(5, 5));
        painel.setBorder(BorderFactory.createTitledBorder("Meus amigos"));
        painel.add(rolagem, BorderLayout.CENTER);
        painel.add(botoes, BorderLayout.SOUTH);
        return painel;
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

    private void abrirMuralDoAmigo() {
        int posicao = listaAmigos.getSelectedIndex();
        if (posicao < 0 || posicao >= amigosExibidos.size()) {
            JOptionPane.showMessageDialog(this, "Escolha um amigo na lista.",
                    "Mural", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        new TelaMural(this, usuario, amigosExibidos.get(posicao)).setVisible(true);
    }

    private void atualizarTela() {
        try {
            boolean feitoHoje = checkInBO.fezCheckInHoje(usuario);
            boolean descansoHoje = usuario.estaDeDescanso(LocalDate.now());
            if (feitoHoje) {
                rotuloStatus.setText(descansoHoje
                        ? "Treinou no dia de descanso. Ponto extra no ranking!"
                        : "Check-in de hoje feito. Bom treino!");
            } else {
                rotuloStatus.setText(descansoHoje
                        ? "Hoje é seu dia de descanso. Se treinar, o check-in conta."
                        : "Você ainda não fez check-in hoje.");
            }
            botaoCheckIn.setEnabled(!feitoHoje);
            botaoCheckIn.setText(feitoHoje ? "Feito hoje" : "Fazer check-in");

            int totalMes = checkInBO.totalNoMesAtual(usuario);
            rotuloTotalMes.setText("Neste mês: " + totalMes + (totalMes == 1 ? " check-in" : " check-ins"));

            List<CheckInVO> historico = checkInBO.historico(usuario);
            LocalDate hoje = LocalDate.now();
            modeloHistorico.clear();
            for (CheckInVO checkIn : historico) {
                String dia = checkIn.ehDoDia(hoje) ? "Hoje" : checkIn.getData().format(FORMATO_DATA);
                modeloHistorico.addElement(dia + "  ·  " + checkIn.getHora().format(FORMATO_HORA));
            }
            if (historico.isEmpty()) {
                modeloHistorico.addElement("Nenhum check-in ainda. Que tal começar hoje?");
            }

            atualizarAmigos();
        } catch (ValidacaoException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Sessão", JOptionPane.WARNING_MESSAGE);
        } catch (PersistenciaException e) {
            mostrarErroBanco();
        }
    }

    private void atualizarAmigos() throws ValidacaoException, PersistenciaException {
        modeloAmigos.clear();
        amigosExibidos.clear();
        for (UsuarioVO amigo : amizadeBO.listarAmigos(usuario)) {
            boolean treinou = checkInBO.fezCheckInHoje(amigo);
            modeloAmigos.addElement(amigo.getNome()
                    + (treinou ? "  ·  já treinou hoje" : "  ·  ainda não treinou (cutuque!)"));
            amigosExibidos.add(amigo);
        }
        if (amigosExibidos.isEmpty()) {
            modeloAmigos.addElement("Você ainda não tem amigos no Cutuca.");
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
