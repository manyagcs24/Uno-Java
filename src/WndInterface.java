import java.awt.*;

public abstract class WndInterface {
    private boolean isEnabled;     
    protected final Rectangle bounds; 

    public WndInterface(Rectangle bounds) {
        isEnabled = true;
        this.bounds = bounds;
    }

    public abstract void update(int deltaTime);

    public abstract void paint(Graphics g);

    public void handleMousePress(Position mousePosition, boolean isLeft) {}

    public void handleMouseMove(Position mousePosition) {}

    public void setEnabled(boolean enabled) {
        this.isEnabled = enabled;
    }

    public boolean isEnabled() {
        return isEnabled;
    }

    public void handleInput(int keyCode) {}
}
