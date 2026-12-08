package br.edu.proo.cutuca.view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;

import br.edu.proo.cutuca.bo.AmizadeBO;
import br.edu.proo.cutuca.bo.GrupoBO;
import br.edu.proo.cutuca.exception.MembroDuplicadoException;
import br.edu.proo.cutuca.exception.PersistenciaException;
import br.edu.proo.cutuca.exception.SemConexaoException;
import br.edu.proo.cutuca.exception.ValidacaoException;
import br.edu.proo.cutuca.vo.GrupoVO;
import br.edu.proo.cutuca.vo.UsuarioVO;

public class TelaGrupos extends JDialog {

    private static final DateTimeFormatter FORMATO_MES
            = DateTimeFormatter.ofPattern("MMMM 'de' yyyy", Locale.of("pt", "BR"));

    private final GrupoBO grupoBO = new GrupoBO();
    private final UsuarioVO usuario;
    private final AmizadeBO amizadeBO = new AmizadeBO();

    private final DefaultListModel<String> modeloGrupos = new DefaultListModel<>();
    private final JList<String> listaGrupos = new JList<>(modeloGrupos);
    private final List<GrupoVO> grupos = new ArrayList<>();
    private final DefaultListModel<String> modeloMembros = new DefaultListModel<>();
    private final JList<String> listaMembros = new JList<>(modeloMembros);
    private final List<UsuarioVO> membros = new ArrayList<>();
    private final Set<UsuarioVO> meusAmigos = new HashSet<>();
    private final JButton botaoAmizade = new JButton("Adicionar amigo");

    private final JLabel rotuloGrupo = new JLabel();
    private final JTextArea areaRanking = criarArea(7);
    private final JTextArea areaMural = criarArea(12);
    private final JTextField campoPost = new JTextField();
    private final JButton botaoPublicar = new JButton("Publicar");
    private final JButton botaoEntrar = new JButton("Entrar no grupo");
    private final JButton botaoSair = new JButton("Sair do grupo");

    public TelaGrupos(JFrame dono, UsuarioVO usuario) {
        super(dono, "Cutuca - Grupos", true);
        this.usuario = usuario;

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        add(montarListaDeGrupos(), BorderLayout.WEST);
        add(montarDetalhes(), BorderLayout.CENTER);
        add(montarMembros(), BorderLayout.EAST);

        atualizarGrupos(null);
        mostrarGrupo();
        pack();
        setLocationRelativeTo(dono);
    }

    private JPanel montarListaDeGrupos() {
        listaGrupos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaGrupos.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                mostrarGrupo();
            }
        });
        JScrollPane rolagem = new JScrollPane(listaGrupos);
        rolagem.setPreferredSize(new Dimension(260, 400));

        JButton botaoCriar = new JButton("Criar grupo");
        botaoCriar.addActionListener(e -> criar());
        botaoEntrar.addActionListener(e -> entrar());
        botaoSair.addActionListener(e -> sair());

        JPanel botoes = new JPanel(new GridLayout(0, 1, 5, 5));
        botoes.add(botaoCriar);
        botoes.add(botaoEntrar);
        botoes.add(botaoSair);

        JPanel painel = new JPanel(new BorderLayout(5, 5));
        painel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(10, 10, 10, 0),
                BorderFactory.createTitledBorder("Grupos")));
        painel.add(rolagem, BorderLayout.CENTER);
        painel.add(botoes, BorderLayout.SOUTH);
        return painel;
    }

    private JPanel montarDetalhes() {
        rotuloGrupo.setFont(rotuloGrupo.getFont().deriveFont(Font.BOLD, 16f));

        JPanel centro = new JPanel(new BorderLayout(5, 5));
        centro.add(comTitulo("Ranking de " + YearMonth.now().format(FORMATO_MES), areaRanking), BorderLayout.NORTH);
        centro.add(comTitulo("Mural do grupo", areaMural), BorderLayout.CENTER);

        botaoPublicar.addActionListener(e -> publicar());
        campoPost.addActionListener(e -> publicar());
        JPanel escrever = new JPanel(new BorderLayout(5, 5));
        escrever.add(campoPost, BorderLayout.CENTER);
        escrever.add(botaoPublicar, BorderLayout.EAST);

        JPanel painel = new JPanel(new BorderLayout(5, 5));
        painel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 10));
        painel.add(rotuloGrupo, BorderLayout.NORTH);
        painel.add(centro, BorderLayout.CENTER);
        painel.add(escrever, BorderLayout.SOUTH);
        return painel;
    }

    private JPanel montarMembros() {
        listaMembros.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaMembros.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                atualizarBotaoAmizade();
            }
        });
        JScrollPane rolagem = new JScrollPane(listaMembros);
        rolagem.setPreferredSize(new Dimension(220, 400));

        botaoAmizade.setEnabled(false);
        botaoAmizade.addActionListener(e -> alternarAmizade());

        JPanel painel = new JPanel(new BorderLayout(5, 5));
        painel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(10, 0, 10, 10),
                BorderFactory.createTitledBorder("Membros")));
        painel.add(rolagem, BorderLayout.CENTER);
        painel.add(botaoAmizade, BorderLayout.SOUTH);
        return painel;
    }

    private static JTextArea criarArea(int linhas) {
        JTextArea area = new JTextArea(linhas, 40);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        return area;
    }

    private static JScrollPane comTitulo(String titulo, JTextArea area) {
        JScrollPane rolagem = new JScrollPane(area);
        rolagem.setBorder(BorderFactory.createTitledBorder(titulo));
        return rolagem;
    }

    private void atualizarGrupos(GrupoVO manterSelecionado) {
        try {
            List<GrupoVO> todos = grupoBO.listarTodos();
            Set<GrupoVO> meus = new HashSet<>(grupoBO.listarMeusGrupos(usuario));

            modeloGrupos.clear();
            grupos.clear();
            for (GrupoVO grupo : todos) {
                String marca = meus.contains(grupo) ? "  (você participa)" : "";
                modeloGrupos.addElement(grupo.getNome() + " · " + grupo.getMembros().size() + " membro(s)" + marca);
                grupos.add(grupo);
            }
            if (grupos.isEmpty()) {
                modeloGrupos.addElement("Nenhum grupo ainda. Crie o primeiro!");
            }

            int posicao = grupos.indexOf(manterSelecionado);
            if (posicao >= 0) {
                listaGrupos.setSelectedIndex(posicao);
            }
        } catch (ValidacaoException e) {
            avisar(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarErroBanco();
        }
    }

    private void mostrarGrupo() {
        GrupoVO grupo = selecionado();
        if (grupo == null) {
            rotuloGrupo.setText("Escolha um grupo na lista.");
            areaRanking.setText("");
            areaMural.setText("");
            habilitarAcoes(false, false);
            modeloMembros.clear();
            membros.clear();
            atualizarBotaoAmizade();
            return;
        }
        try {
            boolean participa = grupoBO.ehMembro(usuario, grupo);
            String descricao = grupo.getDescricao().isEmpty() ? "" : " - " + grupo.getDescricao();
            rotuloGrupo.setText(grupo.getNome() + descricao);

            areaRanking.setText(montarRanking(grupoBO.rankingDoMesAtual(grupo)));
            areaRanking.setCaretPosition(0);
            areaMural.setText(TelaMural.montarTexto(grupoBO.listarMural(grupo)));
            areaMural.setCaretPosition(0);
            mostrarMembros(grupo);

            habilitarAcoes(true, participa);
        } catch (ValidacaoException e) {
            avisar(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarErroBanco();
        }
    }

    private void habilitarAcoes(boolean temGrupo, boolean participa) {
        botaoEntrar.setEnabled(temGrupo && !participa);
        botaoSair.setEnabled(temGrupo && participa);
        botaoPublicar.setEnabled(participa);
        campoPost.setEnabled(participa);
    }

    private String montarRanking(Map<UsuarioVO, Integer> ranking) {
        StringBuilder texto = new StringBuilder();
        int posicao = 1;
        for (Map.Entry<UsuarioVO, Integer> linha : ranking.entrySet()) {
            int total = linha.getValue();
            texto.append(posicao).append("º  ")
                    .append(linha.getKey().getNome()).append("  ·  ")
                    .append(total).append(total == 1 ? " check-in" : " check-ins");
            if (linha.getKey().equals(usuario)) {
                texto.append("   <- você");
            }
            texto.append('\n');
            posicao++;
        }
        return texto.toString();
    }

    private void mostrarMembros(GrupoVO grupo) throws ValidacaoException, PersistenciaException {
        meusAmigos.clear();
        meusAmigos.addAll(amizadeBO.listarAmigos(usuario));

        modeloMembros.clear();
        membros.clear();
        for (UsuarioVO membro : grupo.getMembros()) {
            String marca = "";
            if (membro.equals(usuario)) {
                marca = "  (você)";
            } else if (meusAmigos.contains(membro)) {
                marca = "  (seu amigo)";
            }
            modeloMembros.addElement(membro.getNome() + marca);
            membros.add(membro);
        }
        atualizarBotaoAmizade();
    }

    private void atualizarBotaoAmizade() {
        UsuarioVO membro = membroSelecionado();
        if (membro == null || membro.equals(usuario)) {
            botaoAmizade.setText("Adicionar amigo");
            botaoAmizade.setEnabled(false);
            return;
        }
        botaoAmizade.setEnabled(true);
        botaoAmizade.setText(meusAmigos.contains(membro) ? "Remover amigo" : "Adicionar amigo");
    }

    private void criar() {
        JTextField campoNome = new JTextField(20);
        JTextField campoDescricao = new JTextField(20);
        JPanel formulario = new JPanel(new GridLayout(0, 1, 5, 5));
        formulario.add(new JLabel("Nome do grupo:"));
        formulario.add(campoNome);
        formulario.add(new JLabel("Descrição (opcional):"));
        formulario.add(campoDescricao);

        int resposta = JOptionPane.showConfirmDialog(this, formulario, "Criar grupo",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (resposta != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            GrupoVO novo = grupoBO.criar(usuario, campoNome.getText(), campoDescricao.getText());
            atualizarGrupos(novo);
        } catch (ValidacaoException e) {
            avisar(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarErroBanco();
        }
    }

    private void entrar() {
        GrupoVO grupo = selecionado();
        if (grupo == null) {
            avisar("Escolha um grupo na lista.");
            return;
        }
        try {
            grupoBO.entrar(usuario, grupo);
            atualizarGrupos(grupo);
        } catch (ValidacaoException | MembroDuplicadoException e) {
            avisar(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarErroBanco();
        }
    }

    private void sair() {
        GrupoVO grupo = selecionado();
        if (grupo == null) {
            avisar("Escolha um grupo na lista.");
            return;
        }
        int resposta = JOptionPane.showConfirmDialog(this,
                "Sair do grupo " + grupo.getNome() + "?\n(Se você for o último membro, o grupo será apagado.)",
                "Sair do grupo", JOptionPane.YES_NO_OPTION);
        if (resposta != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            grupoBO.sair(usuario, grupo);
            atualizarGrupos(grupo);
            mostrarGrupo();
        } catch (ValidacaoException e) {
            avisar(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarErroBanco();
        }
    }

    private void publicar() {
        GrupoVO grupo = selecionado();
        if (grupo == null) {
            return;
        }
        try {
            grupoBO.publicar(usuario, grupo, campoPost.getText());
            campoPost.setText("");
            mostrarGrupo();
        } catch (ValidacaoException e) {
            avisar(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarErroBanco();
        }
    }

    private void alternarAmizade() {
        UsuarioVO membro = membroSelecionado();
        GrupoVO grupo = selecionado();
        if (membro == null || grupo == null || membro.equals(usuario)) {
            return;
        }
        try {
            if (meusAmigos.contains(membro)) {
                int resposta = JOptionPane.showConfirmDialog(this,
                        "Remover " + membro.getNome() + " dos seus amigos?",
                        "Remover amigo", JOptionPane.YES_NO_OPTION);
                if (resposta != JOptionPane.YES_OPTION) {
                    return;
                }
                amizadeBO.remover(usuario, membro);
            } else {
                amizadeBO.adicionar(usuario, membro);
                JOptionPane.showMessageDialog(this, membro.getNome() + " agora é seu amigo!");
            }
            int posicao = listaMembros.getSelectedIndex();
            mostrarMembros(grupo);
            listaMembros.setSelectedIndex(posicao); // mantém o mesmo membro selecionado
        } catch (ValidacaoException | SemConexaoException e) {
            avisar(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarErroBanco();
        }
    }

    private GrupoVO selecionado() {
        int posicao = listaGrupos.getSelectedIndex();
        if (posicao < 0 || posicao >= grupos.size()) {
            return null;
        }
        return grupos.get(posicao);
    }

    private UsuarioVO membroSelecionado() {
        int posicao = listaMembros.getSelectedIndex();
        if (posicao < 0 || posicao >= membros.size()) {
            return null;
        }
        return membros.get(posicao);
    }

    private void avisar(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Grupos", JOptionPane.WARNING_MESSAGE);
    }

    private void mostrarErroBanco() {
        JOptionPane.showMessageDialog(this, "Erro ao acessar o banco de dados.",
                "Erro", JOptionPane.ERROR_MESSAGE);
    }
}
