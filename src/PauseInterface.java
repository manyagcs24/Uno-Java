import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class PauseInterface extends WndInterface {
    private final List<Button> buttonList;
    private final GamePanel gamePanel;
    private final List<String> leftMessages, rightMessages;

    public PauseInterface(Rectangle bounds, GamePanel gamePanel) {
        super(bounds);
        this.gamePanel = gamePanel;
        buttonList = new ArrayList<>();
        buttonList.add(new Button(new Position(bounds.position.x+6, bounds.position.y+6+60),
                bounds.width-12, 30, "Resume", 1));
        buttonList.add(new Button(new Position(bounds.position.x+6, bounds.position.y+6+30+6+60),
                        bounds.width-12, 30, "Return to Lobby", 3));
        buttonList.add(new Button(new Position(bounds.position.x+6, bounds.position.y+6+(30+6)*2+60),
                bounds.width-12, 30, "Quit", 2));

        leftMessages = new ArrayList<>();
        rightMessages = new ArrayList<>();

        leftMessages.add("Escape: Pause");
        leftMessages.add("Q: Sort hand");

        rightMessages.add("0: Turn on Debug");
        rightMessages.add("9: Reveal All Hands");
        rightMessages.add("8: Toggle Turn Direction");
        rightMessages.add("7: Empty Player Hand");
        rightMessages.add("6: Remove Left Player Card");
        rightMessages.add("5: Toggle Show Turn Action Sequence");
        rightMessages.add("4: Toggle Show Turn Action Tree On Set");
    }

    @Override
    public void update(int deltaTime) {

    }

    @Override
    public void paint(Graphics g) {
        g.setColor(Theme.OVERLAY_BG);
        g.fillRect(0, 0, GamePanel.PANEL_WIDTH, GamePanel.PANEL_HEIGHT);

        g.setColor(Theme.PANEL);
        g.fillRect(bounds.position.x, bounds.position.y, bounds.width, bounds.height);
        g.fillRect(170, 300, 160, 90);
        g.fillRect(790, 220, 410, 300);
        g.setColor(Theme.TEXT);
        g.drawRect(bounds.position.x, bounds.position.y, bounds.width, bounds.height);
        g.drawRect(170, 300, 160, 90);
        g.drawRect(790, 220, 410, 300);
        g.setFont(new Font("Arial", Font.BOLD, 40));
        int strWidth = g.getFontMetrics().stringWidth("Paused");
        g.drawString("Paused", bounds.position.x + bounds.width/2-strWidth/2, bounds.position.y+40);
        buttonList.forEach(button -> button.paint(g));

        g.setFont(new Font("Arial", Font.BOLD, 20));
        g.drawString("Controls", 210, 320);
        for(int y = 0; y < leftMessages.size(); y++) {
            g.drawString(leftMessages.get(y), 180, 350+y*30);
        }
        g.drawString("Debug Controls (0 first)", 880, 260);
        for(int y = 0; y < rightMessages.size(); y++) {
            g.drawString(rightMessages.get(y), 800, 300+y*30);
        }
    }

    @Override
    public void handleMouseMove(Position mousePosition) {
        if(!isEnabled()) return;

        for (Button button : buttonList) {
            button.setHovering(button.isPositionInside(mousePosition));
        }
    }

    @Override
    public void handleMousePress(Position mousePosition, boolean isLeft) {
        if(!isEnabled()) return;

        for (Button button : buttonList) {
            if(button.isPositionInside(mousePosition)) {
                handleButtonAction(button.getActionID());
                break;
            }
        }
    }

    private void handleButtonAction(int actionID) {
        switch(actionID) {
            case 1 -> gamePanel.setPauseState(false);
            case 2 -> gamePanel.quitGame();
            case 3 -> gamePanel.showLobby();
        }
    }
}
