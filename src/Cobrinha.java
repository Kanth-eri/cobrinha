import javax.swing.*;

public class Cobrinha {
    public static void main (String[] args){
        JFrame janela = new JFrame("Cobrinha");
        GamePanel gamePanel = new GamePanel();
        janela.add(gamePanel);
        janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        janela.setResizable(false);
        janela.pack();
        janela.setVisible(true);
        }
    }