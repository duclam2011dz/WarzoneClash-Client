import java.awt.*;

public class Player {
    int x, y;
    int size = 30;
    int speed = 5;

    // recoil
    double recoilPower = 6;
    double recoilDX = 0, recoilDY = 0;

    // muzzle flash
    boolean showFlash = false;
    long flashStart = 0;
    int flashDuration = 80; // ms

    public Player(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void update(boolean up, boolean down, boolean left, boolean right, int mapW, int mapH) {
        // move by keys
        int velX = 0, velY = 0;
        if (up)
            velY -= speed;
        if (down)
            velY += speed;
        if (left)
            velX -= speed;
        if (right)
            velX += speed;

        x += velX + recoilDX;
        y += velY + recoilDY;

        // decay recoil
        recoilDX *= 0.85;
        recoilDY *= 0.85;

        // limit map
        x = Math.max(size / 2, Math.min(mapW - size / 2, x));
        y = Math.max(size / 2, Math.min(mapH - size / 2, y));

        // hide muzzle flash
        if (showFlash && System.currentTimeMillis() - flashStart > flashDuration) {
            showFlash = false;
        }
    }

    public Bullet shoot(int screenMouseX, int screenMouseY) {

        double angle = Math.atan2(screenMouseY - 300, screenMouseX - 400);

        // Đầu nòng súng
        int gunLength = 25;
        double bx = x + Math.cos(angle) * gunLength;
        double by = y + Math.sin(angle) * gunLength;

        // recoil
        recoilDX -= Math.cos(angle) * recoilPower;
        recoilDY -= Math.sin(angle) * recoilPower;

        // muzzle flash
        showFlash = true;
        flashStart = System.currentTimeMillis();

        return new Bullet(bx, by, angle);
    }

    public void draw(Graphics2D g, int camX, int camY, int mouseX, int mouseY) {

        int sx = x - camX;
        int sy = y - camY;

        // Vẽ player
        g.setColor(Color.CYAN);
        g.fillOval(sx - size / 2, sy - size / 2, size, size);

        // Tính góc súng
        double angle = Math.atan2(mouseY - sy, mouseX - sx);

        // Vẽ súng
        int gunLength = 25;
        int gunWidth = 8;

        int gx = (int) (sx + Math.cos(angle) * (gunLength / 2));
        int gy = (int) (sy + Math.sin(angle) * (gunLength / 2));

        g.setColor(Color.GRAY);
        g.translate(gx, gy);
        g.rotate(angle);
        g.fillRect(0, -gunWidth / 2, gunLength, gunWidth);

        // muzzle flash
        if (showFlash) {
            g.setColor(Color.ORANGE);
            int flashSize = 18;
            g.fillOval(gunLength - flashSize / 2, -flashSize / 2, flashSize, flashSize);
        }

        g.rotate(-angle);
        g.translate(-gx, -gy);
    }
}
