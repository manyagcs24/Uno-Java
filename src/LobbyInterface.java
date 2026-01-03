import java.awt.*;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

public class LobbyInterface extends WndInterface {
  
    private final List<LobbyPlayer> playerList;

    private final List<Button> buttonList;
 
    private final GamePanel gamePanel;
 
    private final RuleSet ruleSet;

    private String stackRuleStateStr;
  
    private String drawTillPlayableRuleStateStr;
 
    private String twoPlayerRuleStr, twoPlayerPrefixStr;

    private String sevenZeroRuleStr;
  
    private String forcedPlayRuleStr;
 
    private String jumpInRuleStr;

    private String noBluffingRuleStr;
 
    private String scoreLimitStr;

    public LobbyInterface(Rectangle bounds, GamePanel gamePanel) {
        super(bounds);
        this.gamePanel = gamePanel;
        List<String> aiNames = getRandomAINameList();
        playerList = new ArrayList<>();
        playerList.add(new LobbyPlayer("Player", Player.PlayerType.ThisPlayer,
                new Rectangle(new Position(20,100),bounds.width/2, 100)));
        playerList.add(new LobbyPlayer(aiNames.get(0), Player.PlayerType.AIPlayer,
                new Rectangle(new Position(20,100+120),bounds.width/2, 100)));
        playerList.add(new LobbyPlayer(aiNames.get(1), Player.PlayerType.AIPlayer,
                new Rectangle(new Position(20,100+120*2),bounds.width/2, 100)));
        playerList.add(new LobbyPlayer(aiNames.get(2), Player.PlayerType.AIPlayer,
                new Rectangle(new Position(20,100+120*3),bounds.width/2, 100)));

        buttonList = new ArrayList<>();
        buttonList.add(new Button(new Position(bounds.width/4-150, bounds.height-100),300,60,
                "Toggle Number of Players", 1));
        buttonList.add(new Button(new Position(bounds.width*3/4-150, bounds.height-100),300,60,
                "Start Game", 2));
        ruleSet = new RuleSet();
        updateAllRuleLabels();
        buttonList.add(new Button(new Position(bounds.width/2+120, 145),150,40, "Toggle Rule", 3));
        buttonList.add(new Button(new Position(bounds.width/2+120, 195),150,40, "Toggle Rule", 4));
        buttonList.add(new Button(new Position(bounds.width/2+120, 285),150,40, "Toggle Rule", 5));
        buttonList.add(new Button(new Position(bounds.width/2+120, 335),150,40, "Toggle Rule", 6));
        buttonList.add(new Button(new Position(bounds.width/2+120, 385),150,40, "Toggle Rule", 7));
        buttonList.add(new Button(new Position(bounds.width/2+120, 435),150,40, "Toggle Rule", 8));
        buttonList.add(new Button(new Position(bounds.width/2+120, 485),150,40, "Cycle Limit", 9));
        buttonList.add(new Button(new Position(bounds.width*3/4-100, 535),200,40, "Reset To Default", 10));
    }

    @Override
    public void update(int deltaTime) {

    }

    @Override
    public void paint(Graphics g) {
        drawBackground(g);
        gamePanel.paintUnoTitle(g, bounds);

        buttonList.forEach(button -> button.paint(g));
        playerList.forEach(lobbyPlayer -> lobbyPlayer.paint(g));

        drawRuleText(g);
    }

    private void drawBackground(Graphics g) {
        g.setColor(Theme.PANEL_TRANSPARENT);
        g.fillRect(10, 80, bounds.width/2+20, 500);
        g.fillRect(bounds.width/2+40, 80, bounds.width/2-60, 500);
        g.setColor(Theme.TEXT);
        g.drawRect(10, 80, bounds.width/2+20, 500);
        g.drawRect(bounds.width/2+40, 80, bounds.width/2-60, 500);
    }

    private void drawRuleText(Graphics g) {
        g.setFont(new Font("Arial", Font.BOLD, 30));
        g.drawString("Rules", bounds.width/2+280, 120);
        g.setFont(new Font("Arial", Font.BOLD, 20));
        g.drawString(stackRuleStateStr, bounds.width/2+300, 175);
        g.drawString(drawTillPlayableRuleStateStr, bounds.width/2+300, 225);
        g.drawString(twoPlayerPrefixStr, bounds.width/2+140, 270);
        g.drawString(twoPlayerRuleStr, bounds.width/2+300, 270);
        g.drawString(sevenZeroRuleStr, bounds.width/2+300, 315);
        g.drawString(jumpInRuleStr, bounds.width/2+300, 365);
        g.drawString(forcedPlayRuleStr, bounds.width/2+300, 415);
        g.drawString(noBluffingRuleStr, bounds.width/2+300, 465);
        g.drawString(scoreLimitStr, bounds.width/2+300, 515);
    }

    @Override
    public void handleMouseMove(Position mousePosition) {
        if(!isEnabled()) return;

        buttonList.forEach(button -> button.setHovering(button.isPositionInside(mousePosition)));
        playerList.forEach(lobbyPlayer -> lobbyPlayer.updateHoverState(mousePosition));
    }

    @Override
    public void handleMousePress(Position mousePosition, boolean isLeft) {
        if(!isEnabled()) return;

        buttonList.forEach(button -> {
            if(button.isPositionInside(mousePosition))
                handleButtonPress(button.getActionID());
        });
        playerList.forEach(lobbyPlayer -> {
            if (lobbyPlayer.isPositionInside(mousePosition))
                lobbyPlayer.handleClick();
        });
    }

    private void handleButtonPress(int actionID) {
        switch (actionID) {
            case 1 -> toggleNumberOfPlayers();
            case 2 -> gamePanel.startGame(playerList, ruleSet);
            case 3 -> toggleStackRule();
            case 4 -> toggleDrawTillCanPlayRule();
            case 5 -> toggleSevenZeroRule();
            case 6 -> toggleJumpInRule();
            case 7 -> toggleForcedPlayRule();
            case 8 -> toggleNoBluffingRule();
            case 9 -> cycleScoreLimit();
            case 10 -> resetRulesToDefault();
        }
    }

    private void toggleNumberOfPlayers() {
        ruleSet.setTwoPlayers(!ruleSet.getOnlyTwoPlayers());
        updatePlayerNumberStatus();
    }

    private void updatePlayerNumberStatus() {
        playerList.get(2).setEnabled(!ruleSet.getOnlyTwoPlayers());
        playerList.get(3).setEnabled(!ruleSet.getOnlyTwoPlayers());
        twoPlayerPrefixStr = ruleSet.getOnlyTwoPlayers() ? "Two Players:" : "Four Players:";
        twoPlayerRuleStr = ruleSet.getOnlyTwoPlayers() ? "Reverse is Skip" : "Normal Rules for Reverse";
    }

    private void toggleStackRule() {
        ruleSet.setCanStackCards(!ruleSet.canStackCards());
        updateStackRuleLabel();
    }

    private void updateStackRuleLabel() {
        stackRuleStateStr = "Stacking +2/+4: " + (ruleSet.canStackCards() ? "On" : "Off");
    }

    private void toggleDrawTillCanPlayRule() {
        ruleSet.setDrawnTillCanPlay(!ruleSet.shouldDrawnTillCanPlay());
        updateDrawTillCanPlayRuleLabel();
    }

    private void updateDrawTillCanPlayRuleLabel() {
        drawTillPlayableRuleStateStr = "Draw Till Can Play: " + (ruleSet.shouldDrawnTillCanPlay() ? "On" : "Off");
    }

    private void toggleSevenZeroRule() {
        ruleSet.setSevenZeroRule(!ruleSet.getSevenZeroRule());
        updateSevenZeroRuleLabel();
    }

    private void updateSevenZeroRuleLabel() {
        sevenZeroRuleStr = "Seven-0: " + (ruleSet.getSevenZeroRule() ? "On (7=Swap, 0=Pass All)" : "Off");
    }

    private void toggleForcedPlayRule() {
        ruleSet.setForcedPlayRule(!ruleSet.getForcedPlayRule());
        updateForcedPlayRuleLabel();
    }

    private void updateForcedPlayRuleLabel() {
        forcedPlayRuleStr = "Forced Play: " + (ruleSet.getForcedPlayRule() ? "On" : "Off");
    }

    private void toggleJumpInRule() {
        ruleSet.setAllowJumpInRule(!ruleSet.allowJumpInRule());
        updateJumpInRuleLabel();
    }

    private void updateJumpInRuleLabel() {
        jumpInRuleStr = "Jump In: " + (ruleSet.allowJumpInRule() ? "On" : "Off");
    }

    private void toggleNoBluffingRule() {
        ruleSet.setNoBuffingRule(!ruleSet.getNoBluffingRule());
        updateNoBuffingRuleLabel();
    }

    private void updateNoBuffingRuleLabel() {
        noBluffingRuleStr = "No Bluffing: " + (ruleSet.getNoBluffingRule() ? "On" : "Off");
    }

    private void cycleScoreLimit() {
        switch(ruleSet.getScoreLimitType()) {
            case OneRound -> ruleSet.setScoreLimitType(RuleSet.ScoreLimitType.Score200);
            case Score200 -> ruleSet.setScoreLimitType(RuleSet.ScoreLimitType.Score300);
            case Score300 -> ruleSet.setScoreLimitType(RuleSet.ScoreLimitType.Score500);
            case Score500 -> ruleSet.setScoreLimitType(RuleSet.ScoreLimitType.Unlimited);
            case Unlimited -> ruleSet.setScoreLimitType(RuleSet.ScoreLimitType.OneRound);
        }
        updateScoreLimitLabel();
    }

    private void updateScoreLimitLabel() {
        String scoreLabelMessage = "";
        switch(ruleSet.getScoreLimitType()) {
            case OneRound -> scoreLabelMessage = "One Round";
            case Score200 -> scoreLabelMessage = "200 Points";
            case Score300 -> scoreLabelMessage = "300 Points";
            case Score500 -> scoreLabelMessage = "500 Points";
            case Unlimited -> scoreLabelMessage = "Unlimited";
        }
        scoreLimitStr = "Score Limit: " + scoreLabelMessage;
    }

    private void resetRulesToDefault() {
        ruleSet.setToDefaults();
        updateAllRuleLabels();
    }

    private void updateAllRuleLabels() {
        updateStackRuleLabel();
        updateDrawTillCanPlayRuleLabel();
        updatePlayerNumberStatus();
        updateSevenZeroRuleLabel();
        updateJumpInRuleLabel();
        updateForcedPlayRuleLabel();
        updateNoBuffingRuleLabel();
        updateScoreLimitLabel();
    }

    private List<String> getRandomAINameList() {
        List<String> names = new ArrayList<>();
        try {
            Scanner scan = new Scanner(new File("AINameList.txt"));
            while(scan.hasNextLine()) {
                names.add(scan.nextLine().trim());
            }
        } catch (FileNotFoundException e) {
            System.out.println("Failed to read name list. File not found.");
        }
        Collections.shuffle(names);
        return names;
    }
}
