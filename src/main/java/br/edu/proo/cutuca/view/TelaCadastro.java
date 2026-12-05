package br.edu.proo.cutuca.view;

import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import br.edu.proo.cutuca.bo.UsuarioBO;
import br.edu.proo.cutuca.exception.EmailUtilizadoException;
import br.edu.proo.cutuca.exception.PersistenciaException;
import br.edu.proo.cutuca.exception.ValidacaoException;
import br.edu.proo.cutuca.vo.UsuarioVO;

public class TelaCadastro extends JDialog {

    private final UsuarioBO usuarioBO = new UsuarioBO();
    private final TelaLogin telaLogin;

    private final JTextField campoNome = new JTextField(20);
    private final JTextField campoEmail = new JTextField(20);
    private final JPasswordField campoSenha = new JPasswordField(20);
    private final JPasswordField campoConfirmacao = new JPasswordField(20);

    public TelaCadastro(TelaLogin telaLogin) {
        super(telaLogin, "Cutuca - Criar conta", true);
        this.telaLogin = telaLogin;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setContentPane(montarFormulario());
        pack();
        setLocationRelativeTo(telaLogin);
    }

    private JPanel montarFormulario() {
        JPanel painel = new JPanel(new GridLayout(0, 1, 5, 5));
        painel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JButton botaoCadastrar = new JButton("Criar conta");
        JButton botaoCancelar = new JButton("Cancelar");
        botaoCadastrar.addActionListener(e -> cadastrar());
        botaoCancelar.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(botaoCadastrar);

        painel.add(new JLabel("Nome"));
        painel.add(campoNome);
        painel.add(new JLabel("E-mail"));
        painel.add(campoEmail);
        painel.add(new JLabel("Senha (mínimo 6 caracteres)"));
        painel.add(campoSenha);
        painel.add(new JLabel("Confirme a senha"));
        painel.add(campoConfirmacao);
        painel.add(botaoCadastrar);
        painel.add(botaoCancelar);
        return painel;
    }

    private void cadastrar() {
        String senha = new String(campoSenha.getPassword());
        String confirmacao = new String(campoConfirmacao.getPassword());

        if (!senha.equals(confirmacao)) {
            JOptionPane.showMessageDialog(this, "As senhas não conferem.",
                    "Confira os dados", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            UsuarioVO usuario = usuarioBO.cadastrar(campoNome.getText(), campoEmail.getText(), senha);
            JOptionPane.showMessageDialog(this, "Conta criada! Agora é só entrar.");
            telaLogin.preencherEmail(usuario.getEmail());
            dispose();
        } catch (ValidacaoException | EmailUtilizadoException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Confira os dados", JOptionPane.WARNING_MESSAGE);
        } catch (PersistenciaException e) {
            JOptionPane.showMessageDialog(this, "Erro ao acessar o banco de dados.",
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
}