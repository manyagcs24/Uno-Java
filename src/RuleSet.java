
public class RuleSet {
   
    public enum CardAction { Nothing, Plus2, Plus4, Wild, Skip, Reverse, Swap, PassAll}

    public enum ScoreLimitType {OneRound, Score200, Score300, Score500, Unlimited}

    private final CardAction[] faceValueToActionMap;

    private boolean canStackCards;
    
    private boolean drawnTillCanPlay;
    
    private final int defaultTimeOut;
   
    private boolean onlyTwoPlayers;
   
    private boolean sevenZeroRule;
   
    private boolean noBluffingRule;
    
    private boolean allowJumpInRule;
    
    private boolean forcedPlayRule;
   
    private ScoreLimitType scoreLimitType;

    public RuleSet() {
        faceValueToActionMap = new CardAction[15];
        for(int i = 0; i <= 9; i++) {
            faceValueToActionMap[i] = CardAction.Nothing;
        }
        faceValueToActionMap[10] = CardAction.Plus2;
        faceValueToActionMap[11] = CardAction.Skip;
        faceValueToActionMap[12] = CardAction.Reverse;
        faceValueToActionMap[13] = CardAction.Plus4;
        faceValueToActionMap[14] = CardAction.Wild;
        defaultTimeOut = 25;
        setToDefaults();
    }

    public void setToDefaults() {
        setCanStackCards(true);
        setDrawnTillCanPlay(true);
        setTwoPlayers(false);
        setSevenZeroRule(false);
        setForcedPlayRule(false);
        setAllowJumpInRule(false);
        setNoBuffingRule(false);
        setScoreLimitType(ScoreLimitType.OneRound);
    }

    public CardAction getActionForCard(int faceValueID) {
        return faceValueToActionMap[faceValueID];
    }

    public boolean canStackCards() {
        return canStackCards;
    }

    public void setCanStackCards(boolean canStackCards) {
        this.canStackCards = canStackCards;
    }

    public boolean shouldDrawnTillCanPlay() {
        return drawnTillCanPlay;
    }

    public void setDrawnTillCanPlay(boolean drawnTillCanPlay) {
        this.drawnTillCanPlay = drawnTillCanPlay;
    }

    public int getDefaultTimeOut() {
        return defaultTimeOut;
    }

    public void setTwoPlayers(boolean onlyTwoPlayers) {
        this.onlyTwoPlayers = onlyTwoPlayers;
        faceValueToActionMap[12] = onlyTwoPlayers ? CardAction.Skip : CardAction.Reverse;
    }

    public boolean getOnlyTwoPlayers() {
        return onlyTwoPlayers;
    }

    public void setSevenZeroRule(boolean sevenZeroRule) {
        this.sevenZeroRule = sevenZeroRule;
        faceValueToActionMap[0] = sevenZeroRule ? CardAction.Swap : CardAction.Nothing;
        faceValueToActionMap[7] = sevenZeroRule ? CardAction.PassAll : CardAction.Nothing;
    }

    public boolean getSevenZeroRule() {
        return sevenZeroRule;
    }

    public void setNoBuffingRule(boolean noBluffingRule) {
        this.noBluffingRule = noBluffingRule;
    }

    public boolean getNoBluffingRule() {
        return noBluffingRule;
    }

    public void setAllowJumpInRule(boolean allowJumpInRule) {
        this.allowJumpInRule = allowJumpInRule;
    }

    public boolean allowJumpInRule() {
        return allowJumpInRule;
    }

    public void setForcedPlayRule(boolean forcedPlayRule) {
        this.forcedPlayRule = forcedPlayRule;
    }

    public boolean getForcedPlayRule() {
        return forcedPlayRule;
    }

    public void setScoreLimitType(ScoreLimitType scoreLimitType) {
        this.scoreLimitType = scoreLimitType;
    }

    public ScoreLimitType getScoreLimitType() {
        return scoreLimitType;
    }
}
