import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class AIPlayer extends Player {
    public enum AIStrategy { Offensive, Defensive, Chaotic, Random }

    private AIStrategy strategy;
    private double delayTimer;
    private int consideringPlayerID;
    private double consideringDelayTimer;
    private boolean canJumpIn;
    private boolean consideringJumpIn;
    private double consideringJumpInTimer;

    public AIPlayer(int playerNumber, String playerName, Rectangle bounds, AIStrategy strategy, boolean showPlayerNameLeft) {
        super(playerNumber, playerName, PlayerType.AIPlayer, bounds, showPlayerNameLeft);
        if(strategy == AIStrategy.Random) {
            selectRandomStrategy();
        } else {
            this.strategy = strategy;
        }
        resetDelayTimer();
        consideringDelayTimer = -1;
    }

    private void selectRandomStrategy() {
        switch((int)(Math.random()*3)) {
            case 0 -> strategy = AIStrategy.Offensive;
            case 1 -> strategy = AIStrategy.Defensive;
            case 2 -> strategy = AIStrategy.Chaotic;
        }
    }

    @Override
    public void update(int deltaTime) {
        updateAntiUnoCheck(deltaTime);
        updateJumpInCheck(deltaTime);

        if(CurrentGameInterface.getCurrentGame().getCurrentPlayer().getPlayerID() != getPlayerID()) {
            return;
        }

        delayTimer -= deltaTime;
        if(delayTimer <= 0) {
            resetDelayTimer();
        } else {
            return;
        }

        if(CurrentGameInterface.getCurrentGame().getCurrentTurnAction() == null) {
           performTurn();
        } else {
            TurnActionFactory.TurnAction currentAction = CurrentGameInterface.getCurrentGame().getCurrentTurnAction();
            if(currentAction instanceof TurnActionFactory.TurnDecisionAction) {
                TurnActionFactory.TurnDecisionAction decisionAction = (TurnActionFactory.TurnDecisionAction) currentAction;
                if(decisionAction.timeOut) {
                    handleTurnDecision(decisionAction);
                }
            }
        }
    }

    private void updateAntiUnoCheck(int deltaTime) {
        for(Player player : CurrentGameInterface.getCurrentGame().getAllPlayers()) {
            if(player != this && !player.isSafe() && player.getHand().size() == 1) {
                if(consideringPlayerID != player.getPlayerID()) {
                    consideringDelayTimer = Math.random() * 800 + 200;
                }
                consideringPlayerID = player.getPlayerID();
            }
        }
        if(consideringPlayerID == -1 || CurrentGameInterface.getCurrentGame().getPlayerByID(consideringPlayerID).isSafe()) {
            consideringPlayerID = -1;
        } else {
            consideringDelayTimer -= deltaTime;
            if(consideringDelayTimer <= 0) {
                consideringDelayTimer = Math.random() * 1200 + 300;
                if(Math.random() * 100 < 30) {
                    CurrentGameInterface.getCurrentGame().applyAntiUno(consideringPlayerID);
                }
            }
        }
    }

    private void updateJumpInCheck(int deltaTime) {
        if(CurrentGameInterface.getCurrentGame().getRuleSet().allowJumpInRule()
                && CurrentGameInterface.getCurrentGame().getCurrentTurnAction() == null
                && CurrentGameInterface.getCurrentGame().getCurrentPlayer() != this) {
            Card topCard = CurrentGameInterface.getCurrentGame().getTopCard();
            List<Card> validCards = getHand().stream()
                    .filter(card -> card.getFaceValueID() == topCard.getFaceValueID()
                                    && card.getColourID() == topCard.getColourID())
                    .collect(Collectors.toList());
            if(!validCards.isEmpty()) {
                if(!canJumpIn) {
                    consideringJumpIn = Math.random() * 100 < 80;
                    consideringJumpInTimer = Math.random() * 200 + 100;
                }
                canJumpIn = true;
            } else {
                canJumpIn = false;
                consideringJumpIn = false;
            }
        } else {
            canJumpIn = false;
            consideringJumpIn = false;
        }

        if(consideringJumpIn) {
            consideringJumpInTimer -= deltaTime;
            if(consideringJumpInTimer <= 0) {
                Card topCard = CurrentGameInterface.getCurrentGame().getTopCard();
                List<Card> validCards = getHand().stream()
                        .filter(card -> card.getFaceValueID() == topCard.getFaceValueID()
                                && card.getColourID() == topCard.getColourID())
                        .collect(Collectors.toList());
                if(!validCards.isEmpty()) {
                    CurrentGameInterface.getCurrentGame().jumpIn(getPlayerID(), validCards.get(0));
                }
            }
        }
    }

    private void performTurn() {
        Card topCard = CurrentGameInterface.getCurrentGame().getTopCard();
        List<Card> validMoves = getValidMoves(topCard.getFaceValueID(), topCard.getColourID());
        if(validMoves.isEmpty()) {
            CurrentGameInterface.getCurrentGame().setCurrentTurnAction(TurnActionFactory.drawCardAsAction(getPlayerID()));
        } else {
            Card cardToPlay = chooseCard(validMoves);
            checkCallUNO();
            CurrentGameInterface.getCurrentGame().setCurrentTurnAction(TurnActionFactory.playCardAsAction(
                    getPlayerID(), cardToPlay.getCardID(), cardToPlay.getFaceValueID(), cardToPlay.getColourID()));
        }
    }

    private void resetDelayTimer() {
        delayTimer = 1500;
    }

    private Card chooseCard(List<Card> validCards) {
        if(strategy == AIStrategy.Chaotic) {
            return validCards.get((int)(Math.random()*validCards.size()));
        }

        validCards.sort(Comparator.comparingInt(Card::getScoreValue));

        if(strategy == AIStrategy.Defensive) {
            return validCards.get(validCards.size()-1);
        } else {
            return validCards.get(0);
        }
    }

    private void handleTurnDecision(TurnActionFactory.TurnDecisionAction decisionAction) {
        switch (decisionAction.flagName) {
            case "wildColour" -> chooseWildColour(decisionAction);
            case "keepOrPlay" -> chooseKeepOrPlay(decisionAction);
            case "otherPlayer" -> choosePlayerToSwapWith(decisionAction);
            case "isChallenging" -> chooseChallengeOrDecline(decisionAction);
            case "isStacking" -> chooseStackPlus2(decisionAction);
        }
    }

    private void chooseWildColour(TurnActionFactory.TurnDecisionAction decisionAction) {
        List<Card> colouredHandCards = getHand().stream().filter(card -> card.getColourID() != 4).collect(Collectors.toList());

        if(colouredHandCards.isEmpty() || Math.random() * 100 > 90) {
            decisionAction.injectProperty("colourID", (int)(Math.random()*4));
        } else {
            decisionAction.injectProperty("colourID", colouredHandCards.get(0).getColourID());
        }
        decisionAction.injectFlagProperty(1);
    }

    private void chooseKeepOrPlay(TurnActionFactory.TurnDecisionAction decisionAction) {
        checkCallUNO();
        decisionAction.injectFlagProperty(1);
    }

    private void choosePlayerToSwapWith(TurnActionFactory.TurnDecisionAction decisionAction) {
        Player chosenPlayer = this;
        int cardCount = 9999;
        for(Player player : CurrentGameInterface.getCurrentGame().getAllPlayers()) {
            if(player.getHand().size() < cardCount && player != this) {
                chosenPlayer = player;
                cardCount = chosenPlayer.getHand().size();
            }
        }
        decisionAction.injectFlagProperty(chosenPlayer.getPlayerID());
    }

    private void chooseChallengeOrDecline(TurnActionFactory.TurnDecisionAction decisionAction) {
        if(CurrentGameInterface.getCurrentGame().getRuleSet().canStackCards()) {
            Card validCard = getHand().stream().filter(card -> card.getFaceValueID() == 13).findFirst().orElse(null);
            if(validCard != null) {
                checkCallUNO();
                decisionAction.injectProperty("faceValueID", validCard.getFaceValueID());
                decisionAction.injectProperty("colourID", validCard.getColourID());
                decisionAction.injectProperty("cardID", validCard.getCardID());
                decisionAction.injectProperty("isChaining", 1);
                decisionAction.injectFlagProperty(0);
                return;
            }
        }
        decisionAction.injectProperty("isChaining", 0);
        decisionAction.injectFlagProperty((int)(Math.random()*2));
    }

    private void chooseStackPlus2(TurnActionFactory.TurnDecisionAction decisionAction) {
        if(CurrentGameInterface.getCurrentGame().getRuleSet().canStackCards()) {
            Card validCard = getHand().stream().filter(card -> card.getFaceValueID() == 10).findFirst().orElse(null);
            if(validCard != null) {
                checkCallUNO();
                decisionAction.injectProperty("faceValueID", validCard.getFaceValueID());
                decisionAction.injectProperty("colourID", validCard.getColourID());
                decisionAction.injectProperty("cardID", validCard.getCardID());
                decisionAction.injectFlagProperty(1);
                return;
            }
        }
        decisionAction.injectFlagProperty(0);
    }

    private void checkCallUNO() {
        if(getHand().size() != 2) return;
        if(Math.random() * 100 < 70) {
            setUnoState(UNOState.Called);
            CurrentGameInterface.getCurrentGame().showGeneralOverlay("UNOCalled"+getPlayerID());
        }
    }
}
