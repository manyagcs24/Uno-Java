import javax.swing.*;
import java.awt.*;

public class LobbyPlayer extends Rectangle {
  
    private String playerName;

    private final Player.PlayerType playerType;
  
    private AIPlayer.AIStrategy aiStrategy;
  
    private String strategyStr;
  
    private boolean isEnabled;
  
    private boolean isHovered;

    private final String playerTypeStr;

    public LobbyPlayer(String playerName, Player.PlayerType playerType, Rectangle bounds) {
        super(bounds.position, bounds.width, bounds.height);
        this.playerName = playerName;
        this.playerType = playerType;
        aiStrategy = AIPlayer.AIStrategy.Random;
        strategyStr = "Strategy: " + aiStrategy.toString();
        isEnabled = true;
        playerTypeStr = playerType == Player.PlayerType.ThisPlayer ? "You:" : "AI Player:";
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    public String getPlayerName() {
        return playerName;
    }

    public Player.PlayerType getPlayerType() {
        return playerType;
    }

    public void setEnabled(boolean isEnabled) {
        this.isEnabled = isEnabled;
    }

    public boolean isEnabled() {
        return isEnabled;
    }

    public AIPlayer.AIStrategy getAIStrategy() {
        return aiStrategy;
    }

    public void handleClick() {
        if(playerType == Player.PlayerType.AIPlayer) {
            iterateStrategy();
        } else {
            chooseNewName();
        }
    }

    private void chooseNewName() {
        String newName = JOptionPane.showInputDialog(null, "Enter a name up to 12 characters long!");
        if(newName != null) {
            newName = newName.trim();
            if(newName.length() > 12) {
                newName = newName.substring(0,12);
            }
            if(newName.length() > 0) {
                setPlayerName(newName);
            }
        }
    }

    private void iterateStrategy() {
        switch (aiStrategy) {
            case Random -> aiStrategy = AIPlayer.AIStrategy.Offensive;
            case Offensive -> aiStrategy = AIPlayer.AIStrategy.Defensive;
            case Defensive -> aiStrategy = AIPlayer.AIStrategy.Chaotic;
            case Chaotic -> aiStrategy = AIPlayer.AIStrategy.Random;
        }
        strategyStr = "Strategy: " + aiStrategy.toString();
    }

    public void paint(Graphics g) {
        if(!isEnabled) return;

        if(isHovered) {
            g.setColor(Theme.PANEL_TRANSPARENT);
        } else {
            g.setColor(Theme.PANEL);
        }
        g.fillRect(position.x, position.y, width, height);
        g.setColor(Theme.TEXT);
        g.drawRect(position.x, position.y, width, height);

        g.setFont(new Font("Arial", Font.BOLD, 20));
        g.drawString(playerTypeStr, position.x + 20, position.y+50);
        g.drawString(playerName, position.x + 120, position.y+50);

        if(playerType == Player.PlayerType.AIPlayer) {
            g.drawString(strategyStr, position.x+300, position.y+50);
            g.drawString("(Click to cycle strategies)", position.x+300, position.y+75);
        } else {
            g.drawString("(Click to change your name)", position.x+300, position.y+50);
        }
    }

    public void updateHoverState(Position mousePosition) {
        isHovered = isPositionInside(mousePosition);
    }
}
