package br.edu.proo.cutuca.view;

import java.awt.BorderLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

import br.edu.proo.cutuca.bo.RecadoBO;
import br.edu.proo.cutuca.exception.AmigoEmDiaDeDescansoException;
import br.edu.proo.cutuca.exception.AmigoJaFezCheckInException;
import br.edu.proo.cutuca.exception.CutucaException;
import br.edu.proo.cutuca.exception.JaCutucouHojeException;
import br.edu.proo.cutuca.exception.PersistenciaException;
import br.edu.proo.cutuca.exception.SemConexaoException;
import br.edu.proo.cutuca.exception.ValidacaoException;
import br.edu.proo.cutuca.vo.PublicacaoVO;
import br.edu.proo.cutuca.vo.RecadoVO;
import br.edu.proo.cutuca.vo.UsuarioVO;

public class TelaMural extends JDialog {

    private static final DateTimeFormatter FORMATO_DIA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final RecadoBO recadoBO = new RecadoBO();
    private final UsuarioVO leitor;
    private final UsuarioVO donoDoMural;

    private final JTextArea areaMural = new JTextArea(15, 50);
    private final JTextArea campoRecado = new JTextArea(3, 50);
    private final JButton botaoCutucar = new JButton("Cutucar!");
    private final JLabel rotuloAviso = new JLabel(" ");

    public TelaMural(JFrame dono, UsuarioVO leitor, UsuarioVO donoDoMural) {
        super(dono, "Cutuca - Mural de " + donoDoMural.getNome(), true);
        this.leitor = leitor;
        this.donoDoMural = donoDoMural;

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        add(montarMural(), BorderLayout.CENTER);
        if (!ehMeuMural()) {
            add(montarEscrita(), BorderLayout.SOUTH);
        }

        atualizar();
        pack();
        setLocationRelativeTo(dono);
    }

    private boolean ehMeuMural() {
        return leitor.equals(donoDoMural);
    }

    private JScrollPane montarMural() {
        areaMural.setEditable(false);
        areaMural.setLineWrap(true);
        areaMural.setWrapStyleWord(true);

        JScrollPane rolagem = new JScrollPane(areaMural);
        String titulo = ehMeuMural() ? "Meu mural" : "Recados para " + donoDoMural.getNome();
        rolagem.setBorder(BorderFactory.createTitledBorder(titulo));
        return rolagem;
    }

    private JPanel montarEscrita() {
        JPanel painel = new JPanel(new BorderLayout(8, 8));
        painel.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));

        campoRecado.setLineWrap(true);
        campoRecado.setWrapStyleWord(true);
        botaoCutucar.addActionListener(e -> enviar());

        painel.add(rotuloAviso, BorderLayout.NORTH);
        painel.add(new JScrollPane(campoRecado), BorderLayout.CENTER);
        painel.add(botaoCutucar, BorderLayout.EAST);
        return painel;
    }

    private void atualizar() {
        try {
            List<RecadoVO> recados = recadoBO.listarMural(donoDoMural);
            areaMural.setText(montarTexto(recados));
            areaMural.setCaretPosition(0);

            if (!ehMeuMural()) {
                Optional<String> motivo = recadoBO.motivoParaNaoCutucar(leitor, donoDoMural);
                boolean podeCutucar = motivo.isEmpty();
                campoRecado.setEnabled(podeCutucar);
                botaoCutucar.setEnabled(podeCutucar);
                rotuloAviso.setText(motivo.orElse(
                        donoDoMural.getNome() + " ainda não treinou hoje. Hora da cutucada!"));
            }
        } catch (ValidacaoException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Mural", JOptionPane.WARNING_MESSAGE);
        } catch (PersistenciaException e) {
            mostrarErroBanco();
        }
    }

    private void enviar() {
        try {
            recadoBO.escreverRecado(leitor, donoDoMural, campoRecado.getText());
            campoRecado.setText("");
            JOptionPane.showMessageDialog(this, "Cutucada enviada!");
        } catch (SemConexaoException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Vocês não são amigos",
                    JOptionPane.WARNING_MESSAGE);
        } catch (AmigoJaFezCheckInException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Já treinou hoje",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (AmigoEmDiaDeDescansoException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Dia de descanso",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (JaCutucouHojeException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Cutucada já enviada",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (ValidacaoException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Recado inválido",
                    JOptionPane.WARNING_MESSAGE);
        } catch (PersistenciaException e) {
            mostrarErroBanco();
        } catch (CutucaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Não foi possível cutucar",
                    JOptionPane.WARNING_MESSAGE);
        }
        atualizar();
    }

    static String montarTexto(List<? extends PublicacaoVO> publicacoes) {
        if (publicacoes.isEmpty()) {
            return "Nenhum recado por aqui ainda.";
        }
        StringBuilder texto = new StringBuilder();
        LocalDate diaAtual = null;
        for (PublicacaoVO publicacao : publicacoes) {
            LocalDate dia = publicacao.getDataHora().toLocalDate();
            if (!dia.equals(diaAtual)) {
                if (diaAtual != null) {
                    texto.append("\n");
                }
                texto.append("--- ").append(dia.format(FORMATO_DIA)).append(" ---\n");
                diaAtual = dia;
            }
            texto.append(publicacao.formatar()).append("\n");
        }
        return texto.toString();
    }

    private void mostrarErroBanco() {
        JOptionPane.showMessageDialog(this, "Erro ao acessar o banco de dados.",
                "Erro", JOptionPane.ERROR_MESSAGE);
    }
}
