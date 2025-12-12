import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.text.Segment;

public class GamePanel extends JPanel implements ActionListener, KeyListener {
    List<Segmento> corpoCobra = new ArrayList<>();
    final int tamanhoQuadrado = 25;
    final int unidadesJogo = 24;
    private Timer timer;
    private int movX = 1;
    private int movY = 0;
    private int macaX = 0;
    private int macaY = 0;
    private final int atrasoInicial = 75;
    private Image imgCabeca;
    private Image imgCorpo;
    private Image imgCauda;

    private void carregarImagens() {
        try {
            imgCabeca = ImageIO.read(getClass().getResource("/imgs/cabeca.png"));
            imgCorpo = ImageIO.read(getClass().getResource("/imgs/corpo.png"));
            imgCauda = ImageIO.read(getClass().getResource("/imgs/cauda.png"));
        } catch (Exception e) {
            System.err.println("Erro ao carregar imagens: " + e.getMessage());
        }
    }

    private void gameOver() {
        JOptionPane.showMessageDialog(GamePanel.this, "GAME OVER!");
    }

    private void colocarMaca() {
        boolean colisao;
        do {
            macaX = (int) (Math.random() * unidadesJogo);
            macaY = (int) (Math.random() * unidadesJogo);
            colisao = false;
            for (Segmento seg : corpoCobra) {
                if (macaX == seg.x && macaY == seg.y) {
                    colisao = true;
                    break;
                }
            }
        } while (colisao);
    }

    public GamePanel() {
        super();
        corpoCobra.add(new Segmento(4, 4));
        corpoCobra.add(new Segmento(3, 4));
        this.setPreferredSize(new Dimension(unidadesJogo * tamanhoQuadrado, unidadesJogo * tamanhoQuadrado));
        this.setBackground(Color.BLACK);
        int delay = 100;
        timer = new Timer(delay, this);
        timer.start();
        this.setFocusable(true);
        this.addKeyListener(this);
        colocarMaca();
        carregarImagens();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Segmento cabecaAtual = corpoCobra.get(0);
        int novoX = cabecaAtual.x + movX;
        int novoY = cabecaAtual.y + movY;
        if (novoX >= unidadesJogo) {
            novoX = 0;
        } else if (novoX < 0) {
            novoX = unidadesJogo - 1;
        }
        if (novoY >= unidadesJogo) {
            novoY = 0;
        } else if (novoY < 0) {
            novoY = unidadesJogo - 1;
        }
        corpoCobra.add(0, new Segmento(novoX, novoY));
        for (int i = 1; i < corpoCobra.size(); i++) {
            Segmento seg = corpoCobra.get(i);
            if (novoX == seg.x && novoY == seg.y) {
                timer.stop();
                gameOver();
                SwingUtilities.getWindowAncestor(GamePanel.this).dispose();
                return;
            }
        }
        if (novoX == macaX && novoY == macaY) {
            colocarMaca();
        } else {
            corpoCobra.remove(corpoCobra.size() - 1);
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        g.setColor(Color.RED);
        int xPixelMaca = macaX * tamanhoQuadrado;
        int yPixelMaca = macaY * tamanhoQuadrado;
        g.fillRect(xPixelMaca, yPixelMaca, tamanhoQuadrado, tamanhoQuadrado);

        Graphics2D g2d = (Graphics2D) g.create();
        for (int i = 0; i < corpoCobra.size(); i++) {
            Segmento seg = corpoCobra.get(i);
            int yPixel = seg.y * tamanhoQuadrado;
            int xPixel = seg.x * tamanhoQuadrado;

            Image imagem = (i == 0) ? imgCabeca :
                    (i == corpoCobra.size() - 1) ? imgCauda : imgCorpo;
            if (imagem != null) {

                if (i == 0) {
                    double anguloRotacao = 0;
                    if (movX == 1 && movY == 0) {
                        anguloRotacao = Math.PI / 2;
                    } else if (movX == -1 && movY == 0) {
                        anguloRotacao = -Math.PI / 2;
                    } else if (movX == 0 && movY == 1) {
                        anguloRotacao = Math.PI;
                    }
                    int centro = tamanhoQuadrado / 2;

                    g2d.translate(xPixel + centro, yPixel + centro);
                    g2d.rotate(Math.toRadians(anguloRotacao));
                    g2d.drawImage(imagem, -centro, -centro, tamanhoQuadrado, tamanhoQuadrado, this);
                    g2d.rotate(Math.toRadians(-anguloRotacao));
                    g2d.translate(-xPixel + centro, -yPixel + centro);
                } else {
                    g2d.drawImage(imagem, xPixel, yPixel, tamanhoQuadrado, tamanhoQuadrado, this);
                }
            } else {
                g.setColor(Color.GREEN);
                g.fillRect(xPixel, yPixel, tamanhoQuadrado, tamanhoQuadrado);
            }
        }
        g2d.dispose();
    }

    @Override
    public void keyTyped(java.awt.event.KeyEvent e) {

    }

    @Override
    public void keyReleased(java.awt.event.KeyEvent e) {
    }

    @Override
    public void keyPressed(java.awt.event.KeyEvent e) {
        int key = e.getKeyCode();

        switch (key) {
            case KeyEvent.VK_W:
                if (movY != 1) {
                    movX = 0;
                    movY = -1; //-1 vai para a cima >
                }
                break;
            case KeyEvent.VK_S:
                if (movY != -1) {
                    movX = 0;
                    movY = 1;
                }
                break;
            case KeyEvent.VK_A:
                if (movX != 1) {
                    movX = -1;
                    movY = 0;
                }
                break;
            case KeyEvent.VK_D:
                if (movX != -1) {
                    movX = 1;
                    movY = 0;
                }
                break;
        }
    }
}