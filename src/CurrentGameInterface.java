import java.awt.*;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;


public class CurrentGameInterface extends WndInterface {

   
    private final Deck deck;
   
    private final List<Card> recentCards;
    
    private final Position centredCardPos;
    
    private Player bottomPlayer;
    
    private final OverlayManager overlayManager;
   
    private TurnActionFactory.TurnAction currentTurnAction;
   
    private TurnActionFactory.TurnAction queuedTurnAction;
    
    private final List<Player> players;
    
    private int currentPlayerID;
    
    private final PlayDirectionAnimation playDirectionAnimation;
    
    private boolean isIncreasing;
   
    private final RuleSet ruleSet;
    
    private static CurrentGameInterface activeSingleton;
    
    private final GamePanel gamePanel;
    
    private boolean debugShowTaskActionNotes;
    
    private boolean debugShowTreeOnNewAction;

    public static CurrentGameInterface getCurrentGame() {
        return activeSingleton;
    }

   
    public CurrentGameInterface(Rectangle bounds, RuleSet ruleSet, List<LobbyPlayer> lobbyPlayers, GamePanel gamePanel) {
        this(bounds, createPlayersFromLobby(lobbyPlayers, bounds), ruleSet, gamePanel);
    }

   
    public CurrentGameInterface(Rectangle bounds, List<Player> playerList, RuleSet ruleSet, GamePanel gamePanel) {
        super(bounds);
        activeSingleton = this;
        this.ruleSet = ruleSet;
        this.gamePanel = gamePanel;
        recentCards = new ArrayList<>();
        centredCardPos = new Position(bounds.position.x+bounds.width/2-30,bounds.position.y+bounds.height/2-45);
        deck = new Deck(new Position(centredCardPos.x-160,centredCardPos.y));

        this.players = playerList;
        for (Player player : players) {
            if(player.getPlayerType() == Player.PlayerType.ThisPlayer) {
                bottomPlayer = player;
            }
            
            player.emptyHand();
            for(int i = 0; i < 7; i++) {
                player.addCardToHand(deck.drawCard());
            }
        }
        currentPlayerID = (int) (Math.random()*players.size());
        isIncreasing = (Math.random() * 100 < 50);
        playDirectionAnimation = new PlayDirectionAnimation(new Position(bounds.width/2,bounds.height/2), 120, 5);
        playDirectionAnimation.setIsIncreasing(isIncreasing);

        overlayManager = new OverlayManager(bounds, players);
        forcePlayCard(deck.drawCard());
        currentTurnAction = null;
        debugShowTaskActionNotes = false;
        debugShowTreeOnNewAction = false;
    }

    
    @Override
    public void update(int deltaTime) {
        if(!isEnabled()) return;

        playDirectionAnimation.update(deltaTime);
        overlayManager.update(deltaTime);
        updateTurnAction();
        players.forEach(player -> player.update(deltaTime));
        checkForEndOfRound();
    }

    
    private void checkForEndOfRound() {
        for(Player player : players) {
            if(player.getHand().size() == 0) {
                int totalScore = 0;
                for (Player value : players) {
                    if (value != player) {
                        value.setCurrentRoundScore(0);
                        totalScore += value.getHandTotalScore();
                    }
                }
                player.setCurrentRoundScore(totalScore);
                player.setWon();
                gamePanel.showPostGame(players, ruleSet);
                return;
            }
        }
    }

   
    private void updateTurnAction() {
        if(currentTurnAction != null) {
            
            if(GamePanel.DEBUG_MODE && debugShowTaskActionNotes) {
                if (currentTurnAction instanceof TurnActionFactory.TurnDecisionAction) {
                    if (!((TurnActionFactory.TurnDecisionAction) currentTurnAction).hasRunOnce) {
                        System.out.println(currentTurnAction.actionDebugText);
                    }
                } else {
                    System.out.println(currentTurnAction.actionDebugText);
                }
            }
            currentTurnAction.performAction();
            currentTurnAction = currentTurnAction.getNext();
            if(queuedTurnAction != null) {
                currentTurnAction = queuedTurnAction;
                queuedTurnAction = null;
            }
        }
    }


    @Override
    public void paint(Graphics g) {
        deck.paint(g);
        recentCards.forEach(card -> card.paint(g));
        players.forEach(player -> {if(player.getPlayerType() != Player.PlayerType.ThisPlayer) player.paint(g);});
        bottomPlayer.paint(g);
        overlayManager.paint(g);

        playDirectionAnimation.paint(g);
    }

  
    @Override
    public void handleMousePress(Position mousePosition, boolean isLeft) {
        if(!isEnabled()) return;

        overlayManager.handleMousePress(mousePosition, isLeft);

        if(currentTurnAction == null && currentPlayerID == bottomPlayer.getPlayerID()) {
            if (deck.isPositionInside(mousePosition)) {
                currentTurnAction = TurnActionFactory.drawCardAsAction(currentPlayerID);
            } else {
                Card cardToPlay = bottomPlayer.chooseCardFromClick(mousePosition);
                Card topCard = getTopCard();
                if (bottomPlayer.getValidMoves(topCard.getFaceValueID(), topCard.getColourID()).contains(cardToPlay)) {
                    currentTurnAction = TurnActionFactory.playCardAsAction(currentPlayerID, cardToPlay.getCardID(), cardToPlay.getFaceValueID(), cardToPlay.getColourID());
                }
            }
        } else if(currentTurnAction == null && currentPlayerID != bottomPlayer.getPlayerID() &&
                    CurrentGameInterface.getCurrentGame().getRuleSet().allowJumpInRule()) {
            Card cardToPlay = bottomPlayer.chooseCardFromClick(mousePosition);
            if(cardToPlay != null) {
                jumpIn(bottomPlayer.getPlayerID(), cardToPlay);
            }
        }
    }

  
    @Override
    public void handleMouseMove(Position mousePosition) {
        if(!isEnabled()) return;

        overlayManager.handleMouseMove(mousePosition);
        bottomPlayer.updateHover(mousePosition);
    }

  
    @Override
    public void handleInput(int keyCode) {
        if(keyCode == KeyEvent.VK_Q) {
            sortHand();
        } else if(GamePanel.DEBUG_MODE && keyCode == KeyEvent.VK_9) {
            revealHands();
        } else if(GamePanel.DEBUG_MODE && keyCode == KeyEvent.VK_8) {
            toggleTurnDirection();
        } else if(GamePanel.DEBUG_MODE && keyCode == KeyEvent.VK_7) {
            bottomPlayer.emptyHand();
        } else if(GamePanel.DEBUG_MODE && keyCode == KeyEvent.VK_6) {
            bottomPlayer.removeCard(bottomPlayer.getHand().get(0));
        } else if(GamePanel.DEBUG_MODE && keyCode == KeyEvent.VK_5) {
            debugShowTreeOnNewAction = !debugShowTreeOnNewAction;
        } else if(GamePanel.DEBUG_MODE && keyCode == KeyEvent.VK_4) {
            debugShowTaskActionNotes = !debugShowTaskActionNotes;
        } else {
            overlayManager.handleInput(keyCode);
        }
    }

 
    public void jumpIn(int playerID, Card cardToPlay) {
        Card topCard = getTopCard();
        if(currentTurnAction == null && currentPlayerID != playerID
                && topCard.getFaceValueID() == cardToPlay.getFaceValueID()
                && topCard.getColourID() == cardToPlay.getColourID()) {
            currentPlayerID = playerID;
            showGeneralOverlay("JumpIn"+playerID);
            currentTurnAction = TurnActionFactory.playCardAsAction(currentPlayerID, cardToPlay.getCardID(),
                    cardToPlay.getFaceValueID(), cardToPlay.getColourID());
        }
    }

  
    public void showOverlayForTurnAction() {
        if(currentTurnAction instanceof TurnActionFactory.TurnDecisionAction) {
            overlayManager.showDecisionOverlay((TurnActionFactory.TurnDecisionAction) currentTurnAction);
        }
    }

  
    public void showGeneralOverlay(String overlayName) {
        overlayManager.showGeneralOverlay(overlayName);
    }

    
    public void revealHands() {
        players.forEach(player -> player.revealHand(true));
    }


    public void sortHand() {
        bottomPlayer.sortHand();
    }


    public Player getBottomPlayer() {
        return bottomPlayer;
    }
    

    public void toggleTurnDirection() {
        isIncreasing = !isIncreasing;
        playDirectionAnimation.setIsIncreasing(isIncreasing);
    }

   
    public void moveToNextPlayer() {
        updateUNOState();
        if(isIncreasing) {
            currentPlayerID++;
            if (currentPlayerID >= players.size()) {
                currentPlayerID = 0;
            }
        } else {
            currentPlayerID--;
            if(currentPlayerID < 0) {
                currentPlayerID = players.size()-1;
            }
        }
    }

    
    private void updateUNOState() {
        players.get(currentPlayerID).setUnoState(players.get(currentPlayerID).getHand().size() == 1 ? Player.UNOState.NotSafe : Player.UNOState.Safe);
        for(Player player : players) {
            if(player.getPlayerID() != currentPlayerID) {
                player.setUnoState(Player.UNOState.Safe);
            }
        }
    }

    
    public void applyAntiUno(int playerID) {
        CurrentGameInterface.getCurrentGame().showGeneralOverlay("AntiUnoCalled"+playerID);
        // Set to safe to prevent multiple anti-uno callouts.
        players.get(playerID).setUnoState(Player.UNOState.Safe);
        players.get(playerID).addCardToHand(deck.drawCard());
        players.get(playerID).addCardToHand(deck.drawCard());
    }

    
    public boolean isIncreasing() {
        return isIncreasing;
    }


    public void setTopCardColour(int colourID) {
        recentCards.get(recentCards.size()-1).setColour(colourID);
    }

    
    public void setCurrentTurnAction(TurnActionFactory.TurnAction turnAction) {
        if(currentTurnAction != null) {
            queuedTurnAction = turnAction;
            if(GamePanel.DEBUG_MODE && debugShowTreeOnNewAction) {
                System.out.println("Queued action sequence:");
                TurnActionFactory.debugOutputTurnActionTree(turnAction);
            }
        } else {
            currentTurnAction = turnAction;
            if(GamePanel.DEBUG_MODE && debugShowTreeOnNewAction) {
                System.out.println("Set action sequence:");
                TurnActionFactory.debugOutputTurnActionTree(turnAction);
            }
        }
    }


    public void forcePlayCard(Card card) {
        placeCard(card);

        if(card.getFaceValueID() >= 13) {
            setTopCardColour((int)(Math.random()*4));
        }
    }


    public void placeCard(Card card) {
        card.position.setPosition(centredCardPos.x, centredCardPos.y);
        card.position.add(new Position((int)(Math.random()*24-12),(int)(Math.random()*24-12)));
        recentCards.add(card);
        int MAX_CARD_HISTORY = 10;
        if(recentCards.size() > MAX_CARD_HISTORY) {
            recentCards.remove(0);
        }
    }

  
    public TurnActionFactory.TurnAction getCurrentTurnAction() {
        return currentTurnAction;
    }


    public RuleSet getRuleSet() {
        return ruleSet;
    }

 
    public Player getCurrentPlayer() {
        return players.get(currentPlayerID);
    }

 
    public List<Player> getAllPlayers() {
        return players;
    }


    public Player getPlayerByID(int playerID) {
        return players.get(playerID);
    }


    public Deck getDeck() {
        return deck;
    }

 
    public List<Card> getRecentCards() {
        return recentCards;
    }


    public Card getTopCard() {
        return recentCards.get(recentCards.size()-1);
    }
    

    private static List<Player> createPlayersFromLobby(List<LobbyPlayer> playerList, Rectangle bounds) {
        List<Player> result = new ArrayList<>();
        List<LobbyPlayer> playersToAdd = playerList.stream().filter(LobbyPlayer::isEnabled).collect(Collectors.toList());
        if(playersToAdd.size() != 2 && playersToAdd.size() != 4) {
            System.out.println("Critical Error. Only combinations of 2 or 4 players are allowed");
            return result;
        }
        int thisPlayerIndex = -1;
        for(int i = 0; i < playersToAdd.size(); i++) {
            if(playersToAdd.get(i).getPlayerType() == Player.PlayerType.ThisPlayer) {
                if(thisPlayerIndex == -1) {
                    thisPlayerIndex = i;
                } else {
                    System.out.println("Critical Error. Only one ThisPlayer is allowed.");
                    return result;
                }
            }
        }
        if(thisPlayerIndex == -1) {
            System.out.println("Critical Error. One ThisPlayer is required!");
            return result;
        }

        for (int i = 0; i < playersToAdd.size(); i++) {
            Rectangle playerRegion;
            boolean showNameLeft;
            if(playersToAdd.size() == 4) {
                playerRegion = getPlayerRect((i + 4 - thisPlayerIndex) % 4, bounds);
                showNameLeft = (i + 4 - thisPlayerIndex) % 2 == 0;
            } else {
                playerRegion = getPlayerRect(playersToAdd.get(i).getPlayerType() == Player.PlayerType.ThisPlayer ? 0 : 2, bounds);
                showNameLeft = true;
            }
            if(playersToAdd.get(i).getPlayerType() == Player.PlayerType.AIPlayer) {
                result.add(new AIPlayer(i, playersToAdd.get(i).getPlayerName(), playerRegion, playersToAdd.get(i).getAIStrategy(), showNameLeft));
            } else {
                result.add(new Player(i, playersToAdd.get(i).getPlayerName(), playersToAdd.get(i).getPlayerType(), playerRegion, showNameLeft));
            }
        }
        return result;
    }

    private static Rectangle getPlayerRect(int direction, Rectangle bounds) {
        return switch (direction) {
            case 1 -> new Rectangle(bounds.position.x,
                    bounds.position.y + bounds.height / 2-150,
                    (Card.CARD_WIDTH + 4) * 6, bounds.height / 2 - 100 - 10);
            case 2 -> new Rectangle(bounds.position.x + bounds.width / 2 - (Card.CARD_WIDTH + 4) * 10 / 2,
                    bounds.position.y-30,
                    (Card.CARD_WIDTH + 4) * 10, bounds.height / 2 - 100 - 10);
            case 3 -> new Rectangle(bounds.position.x +bounds.width- ((Card.CARD_WIDTH + 4) * 6 + 50)+50,
                    bounds.position.y + bounds.height / 2-150,
                    (Card.CARD_WIDTH + 4) * 6, bounds.height / 2 - 100 - 10);
            default -> new Rectangle(bounds.position.x + bounds.width / 2 - (Card.CARD_WIDTH + 4) * 10 / 2,
                    bounds.position.y + bounds.height / 2 + 130,
                    (Card.CARD_WIDTH + 4) * 10, bounds.height / 2 - 100 - 10);
        };
    }
}
