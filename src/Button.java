import java.awt.*;

public class Button extends Rectangle {

    private final int actionID;    
    private boolean isHovered;    
    private final String text;    

    public Button(Position position, int width, int height, String text, int actionID) {
        super(position, width, height);
        this.actionID = actionID;
        this.isHovered = false;
        this.text = text;
    }

    public void paint(Graphics g) {
       
        if(isHovered) g.setColor(Theme.BUTTON_HOVER);
        else g.setColor(Theme.BUTTON_BG);

        g.fillRect(position.x - (isHovered ? 3 : 0), 
                   position.y - (isHovered ? 3 : 0), 
                   width + (isHovered ? 6 : 0), 
                   height + (isHovered ? 6 : 0));

      
        g.setColor(isHovered ? Theme.BUTTON_TEXT : Theme.TEXT);
        g.drawRect(position.x - (isHovered ? 3 : 0), 
                   position.y - (isHovered ? 3 : 0), 
                   width + (isHovered ? 6 : 0), 
                   height + (isHovered ? 6 : 0));

 
        g.setFont(new Font("Arial", Font.BOLD, 20));
        int strWidth = g.getFontMetrics().stringWidth(text);
        g.setColor(isHovered ? Theme.BUTTON_TEXT : Theme.TEXT);
        g.drawString(text, position.x + width/2 - strWidth/2, position.y + height/2 + 8);
    }

    public int getActionID() {
        return actionID;
    }

    public void setHovering(boolean isHovering) {
        this.isHovered = isHovering;
    }
}
