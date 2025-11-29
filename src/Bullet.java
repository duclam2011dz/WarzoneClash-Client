import java.awt.*;

public class Bullet {

    double x, y;
    double dx, dy;
    double speed = 12;

    boolean alive = true;
    int size = 6;

    long spawnTime;

    public Bullet(double x, double y, double angle) {
        this.x = x;
        this.y = y;

        dx = Math.cos(angle) * speed;
        dy = Math.sin(angle) * speed;

        spawnTime = System.currentTimeMillis();
    }

    public void update(int mapW, int mapH) {
        x += dx;
        y += dy;

        // Xoá nếu ra khỏi map
        if (x < 0 || x > mapW || y < 0 || y > mapH) {
            alive = false;
        }

        // Xoá sau 3 giây
        if (System.currentTimeMillis() - spawnTime > 3000) {
            alive = false;
        }
    }

    public void draw(Graphics g, int camX, int camY) {
        g.setColor(Color.YELLOW);
        g.fillOval((int) x - camX - size / 2, (int) y - camY - size / 2, size, size);
    }
}
