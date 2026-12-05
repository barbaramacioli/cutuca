package br.edu.proo.cutuca;

import javax.swing.SwingUtilities;

import br.edu.proo.cutuca.view.TelaLogin;

public class App {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TelaLogin().setVisible(true));
    }
}