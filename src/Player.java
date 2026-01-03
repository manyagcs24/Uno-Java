import java.awt.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Player {
    
    public enum PlayerType { ThisPlayer, AIPlayer}

    public enum UNOState { Safe, Called, NotSafe }

    private final int playerID;   
    private final String playerName; 
    private final PlayerType playerType;  

    private final Rectangle bounds;

    private final List<Card> hand;   
    private Card hoveredCard;     
    private boolean showCards;    
    private int totalScore;   
    private int currentRoundScore;   
    private boolean wonRound;
    private final boolean showPlayerNameLeft;
    private UNOState unoState;

    public Player(int playerID, String playerName, PlayerType playerType, Rectangle bounds, boolean showPlayerNameLeft) {
        this.playerName = playerName;
        this.playerID = playerID;
        this.playerType = playerType;
        this.bounds = bounds;
        this.showPlayerNameLeft = showPlayerNameLeft;
        hand = new ArrayList<>();
        showCards = playerType == PlayerType.ThisPlayer;
        wonRound = false;
        totalScore = currentRoundScore = 0;
        unoState = UNOState.Safe;
    }

    public void update(int deltaTime) {

    }

    public void paint(Graphics g) {
        if(showCards) {
            hand.forEach(card -> card.paint(g));
        } else {
            hand.forEach(card -> Card.paintCardBack(g, card));
        }
        g.setFont(new Font("Arial", Font.BOLD, 20));
        int strWidth = g.getFontMetrics().stringWidth(playerName);
        g.setColor(Theme.TRANSLUCENT_TEXT);
        int nameXOffset = bounds.position.x + (showPlayerNameLeft ? -(strWidth-50) : (bounds.width/2-(strWidth+30)/2));
        int nameYOffset = bounds.position.y + (showPlayerNameLeft ? (bounds.height/2-20) : -10);
        g.fillRect(nameXOffset, nameYOffset, strWidth+30, 40);
        g.setColor(CurrentGameInterface.getCurrentGame().getCurrentPlayer().getPlayerID() == getPlayerID()
            ? Theme.ACCENT : Theme.BUTTON_TEXT);
        g.drawString(playerName, nameXOffset+15, nameYOffset+25);
    }

    public void addCardToHand(Card card) {
        hand.add(card);
        recalculateCardPositions();
    }

  
    public void emptyHand() {   
        hand.clear();
    }

    public void revealHand(boolean reveal) {   
        showCards = reveal;
    }

    public PlayerType getPlayerType() {
        return playerType;
    }

    public int getPlayerID() {
        return playerID;
    }

    public List<Card> getValidMoves(int curFaceValue, int curColourValue) {
        List<Card> result = new ArrayList<>();
        for(Card card : hand) {
            if(card.getFaceValueID() == curFaceValue || card.getColourID() == curColourValue
            || card.getFaceValueID() == 13 || card.getFaceValueID() == 14) {
                result.add(card);
            }
        }
        return result;
    }

    public void sortHand() {
        Comparator<Card> compareByCard = Comparator
                .comparing(Card::getColourID)
                .thenComparing(Card::getFaceValueID);
        hand.sort(compareByCard);
        recalculateCardPositions();
    }

    public void updateHover(Position mousePosition) {
        if(hoveredCard != null && !hoveredCard.isPositionInside(mousePosition)) {
            hoveredCard = null;
        }
        for(Card card : hand) {
            if(card.isPositionInside(mousePosition)) {
                hoveredCard = card;
                break;
            }
        }
        recalculateCardPositions();
    }

    public void removeCard(Card card) {
        hand.remove(card);
        recalculateCardPositions();
    }

    public Card getCardByID(int cardID) {
        for(Card card : hand) {
            if(card.getCardID() == cardID) {
                return card;
            }
        }
        return null;
    }

    public Card chooseCardFromClick(Position mousePosition) {
        updateHover(mousePosition);
        return hoveredCard;
    }

    public List<Card> getHand() {
        return hand;
    }

    public String getPlayerName() {
        return playerName;
    }

    public int getHandTotalScore() {
        int score = 0;
        for (Card card : hand) {
            score += card.getScoreValue();
        }
        return score;
    }

    public Position getCentreOfBounds() {
        return bounds.getCentre();
    }

    private void recalculateCardPositions() {
        int paddingX = -15;
        int paddingY = (playerType == PlayerType.ThisPlayer) ? 10 : -Card.CARD_HEIGHT/2-10;
        int elementsPerRow = (bounds.width+paddingX)/Card.CARD_WIDTH;
        int rows = (int)Math.ceil(hand.size()/(double)elementsPerRow);
        int startY = bounds.position.y+bounds.height/2-rows*(Card.CARD_HEIGHT+paddingY)/2;
        int x = 0;
        int y = 0;
        int remainingElements = hand.size();
        int rowXOffset = bounds.width/2-(int)(elementsPerRow*(Card.CARD_WIDTH+paddingX)/2.0);

        if(remainingElements < elementsPerRow) {
            rowXOffset = bounds.width/2-(int)(remainingElements*(Card.CARD_WIDTH+paddingX)/2.0);
        }
        for(Card card : hand) {
            
            int hoverOffset = (card == hoveredCard) ? -10 : 0;
            card.position.setPosition(bounds.position.x + rowXOffset + x*(Card.CARD_WIDTH+paddingX),
                                     startY + y*(Card.CARD_HEIGHT+paddingY) + hoverOffset);
            x++;
            remainingElements--;
            
            if(x >= elementsPerRow) {
                x = 0;
                y++;
                rowXOffset = bounds.width/2-(int)(elementsPerRow*(Card.CARD_WIDTH+paddingX)/2.0);
                
                if(remainingElements < elementsPerRow) {
                    rowXOffset = bounds.width/2-(int)(remainingElements*(Card.CARD_WIDTH+paddingX)/2.0);
                }
            }
        }
    }

    public void setCurrentRoundScore(int newCurrentRoundScore) {
        this.currentRoundScore = newCurrentRoundScore;
        totalScore += currentRoundScore;
    }

    public void setWon() {
        wonRound = true;
    }

    public boolean getWon() {
        return wonRound;
    }

    public int getTotalScore() {
        return totalScore;
    }

    public int getCurrentRoundScore() {
        return currentRoundScore;
    }

    public void resetScore() {
        totalScore = 0;
        currentRoundScore = 0;
        wonRound = false;
        unoState = UNOState.Safe;
    }

    public void setUnoState(UNOState unoState) {
        if(this.unoState == UNOState.Called && unoState == UNOState.NotSafe) {
            return;
        }
        this.unoState = unoState;
    }

    public boolean isSafe() {
        return unoState != UNOState.NotSafe;
    }

    public UNOState getUnoState() {
        return unoState;
    }
}
