import java.awt.*;

public class PlayerFlashOverlay extends WndInterface implements GeneralOverlayInterface {

    protected double displayTimer;
    protected String message;
    private final Color colour;
    protected final int fontSize;

    public PlayerFlashOverlay(Position position, String message, Color colour, int fontSize) {
        super(new Rectangle(position, 40,40));
        setEnabled(false);
        this.message = message;
        this.colour = colour;
        this.fontSize = fontSize;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    @Override
    public void showOverlay() {
        setEnabled(true);
        displayTimer = 2000;
    }

    @Override
    public void update(int deltaTime) {
        displayTimer -= deltaTime;
        if(displayTimer <= 0) {
            setEnabled(false);
        }
    }

    @Override
    public void paint(Graphics g) {
        if(displayTimer % 200 < 150) {
            g.setColor(Theme.TEXT);
            g.setFont(new Font("Arial", Font.BOLD, fontSize));
            int strWidth = g.getFontMetrics().stringWidth(message);
            g.drawString(message, bounds.position.x - strWidth / 2 - 2, bounds.position.y - 2);
            g.setColor(colour);
            g.drawString(message, bounds.position.x - strWidth / 2, bounds.position.y);
        }
    }
}