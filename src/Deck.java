import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Deck extends Rectangle {

    private final List<Card> deck;

    private int nextCardID;

    public Deck(Position position) {
        super(position, Card.CARD_WIDTH, Card.CARD_HEIGHT);
        deck = new ArrayList<>();
        nextCardID = 0;
    }

    public void paint(Graphics g) {
        Card.paintCardBack(g, this);

        g.setColor(Color.BLACK);
        int strWidth = g.getFontMetrics().stringWidth("DECK");
        g.drawString("DECK", position.x+width/2-strWidth/2, position.y-4);
    }

    public Card drawCard() {
        if(deck.isEmpty()) {
            fillDeck();
        }
        Card drawnCard = deck.get(0);
        deck.remove(0);
        return drawnCard;
    }

    private void fillDeck() {
        deck.clear();
        
        for(int colourID = 0; colourID < 4; colourID++) {
            
            deck.add(new Card(0, colourID, nextCardID++));
            
            for(int faceValue = 1; faceValue <= 12; faceValue++) {
                deck.add(new Card(faceValue, colourID, nextCardID++));
                deck.add(new Card(faceValue, colourID, nextCardID++));
            }
        }

        for(int i = 0; i < 4; i++) {
            deck.add(new Card(13, 4, nextCardID++));
            deck.add(new Card(14, 4, nextCardID++));
        }
 
        Collections.shuffle(deck);
    }
}
