import java.awt.*;

public class Player {
    int x, y;
    int size = 30;
    int speed = 5;

    // visual recoil / glitch
    double shakeX = 0, shakeY = 0;
    double shakeIntensity = 6;
    long shakeStart = 0;
    int shakeDuration = 90;

    // muzzle flash
    boolean showFlash = false;
    long flashStart = 0;
    int flashDuration = 80;

    public Player(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void update(boolean up, boolean down, boolean left, boolean right, int mapW, int mapH) {
        int velX = 0, velY = 0;

        if (up)
            velY -= speed;
        if (down)
            velY += speed;
        if (left)
            velX -= speed;
        if (right)
            velX += speed;

        x += velX;
        y += velY;

        // clamp map
        x = Math.max(size / 2, Math.min(mapW - size / 2, x));
        y = Math.max(size / 2, Math.min(mapH - size / 2, y));

        // handle muzzle flash
        if (showFlash && System.currentTimeMillis() - flashStart > flashDuration) {
            showFlash = false;
        }

        // decay shake
        long elapsed = System.currentTimeMillis() - shakeStart;
        if (elapsed > shakeDuration) {
            shakeX = 0;
            shakeY = 0;
        } else {
            double t = 1 - (elapsed / (double) shakeDuration);
            shakeX *= t;
            shakeY *= t;
        }
    }

    public Bullet shoot(int screenMouseX, int screenMouseY) {

        // center of screen: (400, 300)
        double angle = Math.atan2(screenMouseY - 300, screenMouseX - 400);

        // muzzle point
        int gunLength = 25;
        double bx = x + Math.cos(angle) * gunLength;
        double by = y + Math.sin(angle) * gunLength;

        // visual shake
        shakeX = -Math.cos(angle) * shakeIntensity;
        shakeY = -Math.sin(angle) * shakeIntensity;
        shakeStart = System.currentTimeMillis();

        // muzzle flash
        showFlash = true;
        flashStart = System.currentTimeMillis();

        return new Bullet(bx, by, angle);
    }

    public void draw(Graphics2D g, int camX, int camY, int mouseX, int mouseY) {

        // apply visual offset ONLY when drawing
        int sx = (x - camX) + (int) shakeX;
        int sy = (y - camY) + (int) shakeY;

        // draw body
        g.setColor(Color.CYAN);
        g.fillOval(sx - size / 2, sy - size / 2, size, size);

        // gun angle
        double angle = Math.atan2(mouseY - sy, mouseX - sx);

        int gunLength = 25;
        int gunWidth = 8;

        int gx = (int) (sx + Math.cos(angle) * (gunLength / 2));
        int gy = (int) (sy + Math.sin(angle) * (gunLength / 2));

        g.setColor(Color.GRAY);

        g.translate(gx, gy);
        g.rotate(angle);

        g.fillRect(0, -gunWidth / 2, gunLength, gunWidth);

        if (showFlash) {
            g.setColor(Color.ORANGE);
            int flashSize = 18;
            g.fillOval(gunLength - flashSize / 2, -flashSize / 2, flashSize, flashSize);
        }

        g.rotate(-angle);
        g.translate(-gx, -gy);
    }
}
