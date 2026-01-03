import java.awt.*;

public class ChallengeSuccessOverlay extends WndInterface implements GeneralOverlayInterface {
    private double displayTimer; 
    private final int[] polyXCoords; 
    private final int[] polyYCoords; 

    public ChallengeSuccessOverlay(Rectangle bounds) {
        super(bounds);
        setEnabled(false);

        int widthDiv6 = bounds.width / 6;
        int x = bounds.position.x;
        int y = bounds.position.y;
        int heightDiv6 = bounds.height / 6;

        polyXCoords = new int[] { x, x+widthDiv6, x+widthDiv6*2,
                x+widthDiv6*5, x+bounds.width, x+widthDiv6*2};
        polyYCoords = new int[] { y+heightDiv6*4, y+heightDiv6*3, y+heightDiv6*4,
                y+heightDiv6*2, y+heightDiv6*3, y+bounds.height};
    }

    @Override
    public void showOverlay() {
        setEnabled(true);
        displayTimer = 2000;
    }

    @Override
    public void update(int deltaTime) {
        displayTimer -= deltaTime;
        if(displayTimer <= 0) setEnabled(false);
    }

    @Override
    public void paint(Graphics g) {
        if(displayTimer % 200 < 150) {
            g.setColor(Theme.SUCCESS);
            g.fillPolygon(polyXCoords, polyYCoords, polyXCoords.length);
            g.setColor(Theme.TEXT);
            g.drawPolygon(polyXCoords, polyYCoords, polyXCoords.length);
        }
    }
}
