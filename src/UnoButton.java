import java.awt.*;

public class UnoButton extends WndInterface implements GeneralOverlayInterface {
    public static final int WIDTH = 80;  
    public static final int HEIGHT = 60; 

    private boolean isHovered;            
    protected final Player bottomPlayer; 
    protected boolean isActive;          

    public UnoButton(Position position) {
        super(new Rectangle(position, WIDTH, HEIGHT));
        isHovered = false;
        setEnabled(true);
        bottomPlayer = CurrentGameInterface.getCurrentGame().getBottomPlayer();
        isActive = false;
    }

   
    @Override
    public void showOverlay() {
        setEnabled(true);
    }


    @Override
    public void update(int deltaTime) {
        isActive = bottomPlayer.getUnoState() == Player.UNOState.NotSafe
                || (bottomPlayer.getUnoState() == Player.UNOState.Safe
                        && CurrentGameInterface.getCurrentGame().getCurrentPlayer() == bottomPlayer
                        && bottomPlayer.getHand().size() == 2);
    }

    
    @Override
    public void paint(Graphics g) {
        if(!isActive) return;

        drawButtonBackground(g);
        g.setColor(Theme.TEXT);
        g.setFont(new Font("Arial", Font.BOLD, 30));
        int strWidth = g.getFontMetrics().stringWidth("UNO");
        g.drawString("UNO", bounds.position.x+bounds.width/2-strWidth/2-2, bounds.position.y+bounds.height/2+12);
        g.setColor(Theme.ACCENT);
        g.drawString("UNO", bounds.position.x+bounds.width/2-strWidth/2, bounds.position.y+bounds.height/2+10);
    }

    
    protected void drawButtonBackground(Graphics g) {
        g.setColor(Theme.ACCENT_DARK);
        int expandAmount = isHovered ? 20 : 0;
        g.fillOval(bounds.position.x-expandAmount/2, bounds.position.y-expandAmount/2,
                bounds.width+expandAmount, bounds.height+expandAmount);
    }

    
    @Override
    public void handleMouseMove(Position mousePosition) {
        isHovered = bounds.isPositionInside(mousePosition);
    }

    
    @Override
    public void handleMousePress(Position mousePosition, boolean isLeft) {
        if(isActive && bounds.isPositionInside(mousePosition)) {
            bottomPlayer.setUnoState(Player.UNOState.Called);
            CurrentGameInterface.getCurrentGame().showGeneralOverlay("UNOCalled"+bottomPlayer.getPlayerID());
        }
    }
}
 