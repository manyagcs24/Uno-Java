import java.awt.*;

public class ChallengeFailedOverlay extends WndInterface implements GeneralOverlayInterface {
    private double displayTimer; 
    private final int[] polyXCoords; 
    private final int[] polyYCoords;

    public ChallengeFailedOverlay(Rectangle bounds) {
        super(bounds);
        setEnabled(false);

        int x = bounds.position.x;
        int y = bounds.position.y;
        int sValX = bounds.width / 8;
        int sValY = bounds.height / 8;

        polyXCoords = new int[] {x+sValX,x+2*sValX,x+4*sValX,x+6*sValX,x+7*sValX,
                x+5*sValX,x+7*sValX,x+6*sValX,x+4*sValX,x+2*sValX,x+sValX,x+3*sValX};
        polyYCoords = new int[] {y+2*sValY,y+sValY,y+3*sValY,y+sValY,y+2*sValY,y+4*sValY,
                y+6*sValY,y+7*sValY,y+5*sValY,y+7*sValY,y+6*sValY,y+4*sValY};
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
            g.setColor(Theme.FAILURE);
            g.fillPolygon(polyXCoords, polyYCoords, polyXCoords.length);
            g.setColor(Theme.TEXT);
            g.drawPolygon(polyXCoords, polyYCoords, polyXCoords.length);
        }
    }
}
