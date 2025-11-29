import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

public class GamePanel extends JPanel implements ActionListener {

    final int SCREEN_W = 800;
    final int SCREEN_H = 600;

    // MAP lớn hơn màn hình
    final int MAP_W = 2000;
    final int MAP_H = 2000;

    Timer timer;

    Player player;
    ArrayList<Bullet> bullets = new ArrayList<>();

    boolean up, down, left, right;

    int mouseX, mouseY;

    public GamePanel() {
        this.setPreferredSize(new Dimension(SCREEN_W, SCREEN_H));
        this.setBackground(Color.BLACK);
        this.setFocusable(true);
        this.addKeyListener(new MyKeyAdapter());
        this.addMouseListener(new MyMouseAdapter());
        this.addMouseMotionListener(new MyMouseAdapter());

        player = new Player(MAP_W / 2, MAP_H / 2);

        timer = new Timer(16, this);
        timer.start();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        updateGame();
        repaint();
    }

    private void updateGame() {
        player.update(up, down, left, right, MAP_W, MAP_H);

        // Update bullets
        for (int i = 0; i < bullets.size(); i++) {
            Bullet b = bullets.get(i);
            b.update(MAP_W, MAP_H);

            if (!b.alive) {
                bullets.remove(i);
                i--;
            }
        }
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Camera offset
        int camX = player.x - SCREEN_W / 2;
        int camY = player.y - SCREEN_H / 2;

        Graphics2D g2 = (Graphics2D) g;

        // Vẽ grid
        g.setColor(new Color(60, 60, 60));
        for (int i = 0; i < MAP_W; i += 50) {
            g.drawLine(i - camX, 0 - camY, i - camX, MAP_H - camY);
        }
        for (int i = 0; i < MAP_H; i += 50) {
            g.drawLine(0 - camX, i - camY, MAP_W - camX, i - camY);
        }

        // Vẽ player
        player.draw(g2, camX, camY, mouseX, mouseY);

        // Vẽ bullets
        for (Bullet b : bullets) {
            b.draw(g2, camX, camY);
        }

        // DEBUG border map
        g.setColor(Color.RED);
        g.drawRect(-camX, -camY, MAP_W, MAP_H);
    }

    private class MyKeyAdapter extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) {
            switch (e.getKeyCode()) {
                case KeyEvent.VK_W:
                    up = true;
                    break;
                case KeyEvent.VK_S:
                    down = true;
                    break;
                case KeyEvent.VK_A:
                    left = true;
                    break;
                case KeyEvent.VK_D:
                    right = true;
                    break;
            }
        }

        @Override
        public void keyReleased(KeyEvent e) {
            switch (e.getKeyCode()) {
                case KeyEvent.VK_W:
                    up = false;
                    break;
                case KeyEvent.VK_S:
                    down = false;
                    break;
                case KeyEvent.VK_A:
                    left = false;
                    break;
                case KeyEvent.VK_D:
                    right = false;
                    break;
            }
        }
    }

    private class MyMouseAdapter extends MouseAdapter {
        @Override
        public void mousePressed(MouseEvent e) {
            if (SwingUtilities.isLeftMouseButton(e)) {
                bullets.add(player.shoot(e.getX(), e.getY()));
            }
        }

        @Override
        public void mouseMoved(MouseEvent e) {
            mouseX = e.getX();
            mouseY = e.getY();
        }

        @Override
        public void mouseDragged(MouseEvent e) {
            mouseMoved(e);
        }
    }
}
