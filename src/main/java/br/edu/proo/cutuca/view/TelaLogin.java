package br.edu.proo.cutuca.view;

import br.edu.proo.cutuca.bo.UsuarioBO;
import br.edu.proo.cutuca.exception.CredenciaisInvalidasException;
import br.edu.proo.cutuca.exception.PersistenciaException;
import br.edu.proo.cutuca.util.Sessao;
import br.edu.proo.cutuca.vo.UsuarioVO;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.GridLayout;

public class TelaLogin extends JFrame {

    private final UsuarioBO usuarioBO = new UsuarioBO();

    private final JTextField campoEmail = new JTextField(20);
    private final JPasswordField campoSenha = new JPasswordField(20);

    public TelaLogin() {
        super("Cutuca - Entrar");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setContentPane(montarFormulario());
        pack();
        setLocationRelativeTo(null);
    }

    private JPanel montarFormulario() {
        JPanel painel = new JPanel(new GridLayout(0, 1, 5, 5));
        painel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JButton botaoEntrar = new JButton("Entrar");
        JButton botaoCriarConta = new JButton("Criar conta");
        botaoEntrar.addActionListener(e -> entrar());
        botaoCriarConta.addActionListener(e -> abrirCadastro());
        getRootPane().setDefaultButton(botaoEntrar);

        painel.add(new JLabel("E-mail"));
        painel.add(campoEmail);
        painel.add(new JLabel("Senha"));
        painel.add(campoSenha);
        painel.add(botaoEntrar);
        painel.add(botaoCriarConta);
        return painel;
    }

    private void entrar() {
        String email = campoEmail.getText();
        String senha = new String(campoSenha.getPassword());

        try {
            UsuarioVO usuario = usuarioBO.autenticar(email, senha);
            Sessao.iniciar(usuario);
            JOptionPane.showMessageDialog(this, "Bem-vindo(a), " + usuario.getNome() + "!");
        } catch (CredenciaisInvalidasException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Não foi possível entrar", JOptionPane.WARNING_MESSAGE);
            campoSenha.setText("");
        } catch (PersistenciaException e) {
            JOptionPane.showMessageDialog(this, "Erro ao acessar o banco de dados.",
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void abrirCadastro() {
        new TelaCadastro(this).setVisible(true);
    }

    public void preencherEmail(String email) {
        campoEmail.setText(email);
        campoSenha.requestFocusInWindow();
    }
}
