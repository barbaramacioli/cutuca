package br.edu.proo.cutuca.view;

import br.edu.proo.cutuca.bo.AmizadeBO;
import br.edu.proo.cutuca.bo.UsuarioBO;
import br.edu.proo.cutuca.exception.SemConexaoException;
import br.edu.proo.cutuca.exception.PersistenciaException;
import br.edu.proo.cutuca.exception.ValidacaoException;
import br.edu.proo.cutuca.vo.UsuarioVO;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class TelaAmigos extends JDialog {

    private final UsuarioBO usuarioBO = new UsuarioBO();
    private final AmizadeBO amizadeBO = new AmizadeBO();
    private final UsuarioVO usuario;

    private final JTextField campoBusca = new JTextField(20);

    private final DefaultListModel<String> modeloResultados = new DefaultListModel<>();
    private final JList<String> listaResultados = new JList<>(modeloResultados);
    private final List<UsuarioVO> resultados = new ArrayList<>();

    private final DefaultListModel<String> modeloAmigos = new DefaultListModel<>();
    private final JList<String> listaAmigos = new JList<>(modeloAmigos);
    private final List<UsuarioVO> amigos = new ArrayList<>();

    public TelaAmigos(JFrame dono, UsuarioVO usuario) {
        super(dono, "Cutuca - Amigos", true);
        this.usuario = usuario;

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        add(montarBusca(), BorderLayout.NORTH);
        add(montarListas(), BorderLayout.CENTER);

        atualizarAmigos();
        pack();
        setLocationRelativeTo(dono);
    }

    private JPanel montarBusca() {
        JPanel painel = new JPanel(new BorderLayout(8, 8));
        painel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));

        JButton botaoBuscar = new JButton("Buscar");
        botaoBuscar.addActionListener(e -> buscar());
        getRootPane().setDefaultButton(botaoBuscar);

        painel.add(campoBusca, BorderLayout.CENTER);
        painel.add(botaoBuscar, BorderLayout.EAST);
        return painel;
    }

    private JPanel montarListas() {
        JPanel painel = new JPanel(new GridLayout(1, 2, 10, 10));
        painel.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));

        JButton botaoAdicionar = new JButton("Adicionar amigo");
        botaoAdicionar.addActionListener(e -> adicionar());
        painel.add(montarColuna("Resultados da busca", listaResultados, botaoAdicionar));

        JButton botaoRemover = new JButton("Remover amigo");
        botaoRemover.addActionListener(e -> remover());
        painel.add(montarColuna("Meus amigos", listaAmigos, botaoRemover));
        return painel;
    }

    private JPanel montarColuna(String titulo, JList<String> lista, JButton botao) {
        lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane rolagem = new JScrollPane(lista);
        rolagem.setPreferredSize(new Dimension(300, 250));

        JPanel coluna = new JPanel(new BorderLayout(5, 5));
        coluna.setBorder(BorderFactory.createTitledBorder(titulo));
        coluna.add(rolagem, BorderLayout.CENTER);
        coluna.add(botao, BorderLayout.SOUTH);
        return coluna;
    }

    private void buscar() {
        try {
            List<UsuarioVO> encontrados = usuarioBO.buscarUsuarios(campoBusca.getText(), usuario);
            Set<UsuarioVO> jaSaoAmigos = amizadeBO.listarAmigos(usuario);

            modeloResultados.clear();
            resultados.clear();
            for (UsuarioVO encontrado : encontrados) {
                String marca = jaSaoAmigos.contains(encontrado) ? "  (já é seu amigo)" : "";
                modeloResultados.addElement(encontrado.getNome() + " · " + encontrado.getEmail() + marca);
                resultados.add(encontrado);
            }
            if (resultados.isEmpty()) {
                modeloResultados.addElement("Ninguém encontrado.");
            }
        } catch (ValidacaoException e) {
            avisar(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarErroBanco();
        }
    }

    private void adicionar() {
        UsuarioVO escolhido = selecionado(listaResultados, resultados);
        if (escolhido == null) {
            avisar("Escolha alguém nos resultados da busca.");
            return;
        }
        try {
            amizadeBO.adicionar(usuario, escolhido);
            JOptionPane.showMessageDialog(this, escolhido.getNome() + " agora é seu amigo!");
            atualizarAmigos();
            buscar();
        } catch (ValidacaoException e) {
            avisar(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarErroBanco();
        }
    }

    private void remover() {
        UsuarioVO escolhido = selecionado(listaAmigos, amigos);
        if (escolhido == null) {
            avisar("Escolha um amigo na lista.");
            return;
        }
        int resposta = JOptionPane.showConfirmDialog(this,
                "Remover " + escolhido.getNome() + " dos seus amigos?",
                "Remover amigo", JOptionPane.YES_NO_OPTION);
        if (resposta != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            amizadeBO.remover(usuario, escolhido);
            atualizarAmigos();
        } catch (ValidacaoException | SemConexaoException e) {
            avisar(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarErroBanco();
        }
    }

    private void atualizarAmigos() {
        try {
            modeloAmigos.clear();
            amigos.clear();
            for (UsuarioVO amigo : amizadeBO.listarAmigos(usuario)) {
                modeloAmigos.addElement(amigo.getNome() + " · " + amigo.getEmail());
                amigos.add(amigo);
            }
        } catch (ValidacaoException e) {
            avisar(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarErroBanco();
        }
    }

    private UsuarioVO selecionado(JList<String> lista, List<UsuarioVO> usuarios) {
        int posicao = lista.getSelectedIndex();
        if (posicao < 0 || posicao >= usuarios.size()) {
            return null;
        }
        return usuarios.get(posicao);
    }

    private void avisar(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Amigos", JOptionPane.WARNING_MESSAGE);
    }

    private void mostrarErroBanco() {
        JOptionPane.showMessageDialog(this, "Erro ao acessar o banco de dados.",
                "Erro", JOptionPane.ERROR_MESSAGE);
    }
}