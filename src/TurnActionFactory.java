import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class TurnActionFactory {

    public static class TurnAction {
        protected final Map<String, Integer> storedData;
        protected final Consumer<Map<String, Integer>> action;
        protected final TurnAction next;
        protected final String actionDebugText;

        public TurnAction(TurnAction next, Map<String, Integer> storedData, Consumer<Map<String, Integer>> action, String actionDebugText) {
            this.next = next;
            this.storedData = storedData;
            this.action = action;
            this.actionDebugText = actionDebugText;
        }

        public void performAction() {
            if(action != null) {
                action.accept(storedData);
            }
        }

        public TurnAction getNext() {
            return next;
        }

        public void injectProperty(String key, Integer value) {
            storedData.put(key, value);
        }
    }

    public static class TurnDecisionAction extends TurnAction {
        protected final boolean timeOut;
        protected final TurnAction otherNext;
        protected final String flagName;
        protected boolean hasRunOnce;

        public TurnDecisionAction(TurnAction next, TurnAction otherNext, boolean timeOut, String flagName,
                                  Map<String, Integer> storedData, Consumer<Map<String, Integer>> action, String actionDebugText) {
            super(next, storedData, action, actionDebugText);
            this.otherNext = otherNext;
            this.timeOut = timeOut;
            this.flagName = flagName;
            hasRunOnce = false;
        }

        @Override
        public TurnAction getNext() {
            if(storedData.containsKey(flagName)) {
                return (storedData.get(flagName) == 0) ? next : otherNext;
            }
            return this;
        }

        @Override
        public void performAction() {
            if(hasRunOnce) return;
            hasRunOnce = true;
            super.performAction();
        }

        public void injectFlagProperty(Integer value) {
            injectProperty(flagName, value);
        }
    }

    public static TurnAction playCardAsAction(int playerID, int cardID, int faceValueID, int colourID) {
        Map<String, Integer> storedData = new HashMap<>();
        storedData.put("playerID", playerID);
        storedData.put("cardID", cardID);
        storedData.put("faceValueID", faceValueID);
        storedData.put("colourID", colourID);
        TurnAction nextSequence = cardIDToTurnAction(faceValueID, storedData);
        return new TurnAction(nextSequence, storedData, TurnActionFactory::placeCard, "Place Card");
    }

    public static void debugOutputTurnActionTree(TurnAction headNode) {
        debugRecursiveNodeOutput(headNode, 0);
    }

    private static void debugRecursiveNodeOutput(TurnAction currentNode, int indentLevel) {
        if(currentNode == null) return;
        if(currentNode instanceof TurnDecisionAction) {
            TurnDecisionAction currentSplitNode = (TurnDecisionAction) currentNode;
            System.out.println("\t".repeat(indentLevel) + "? " + (indentLevel+1) + ". " + currentSplitNode.flagName
                                + " Timeout: " + currentSplitNode.timeOut + " " + currentSplitNode.actionDebugText);
            debugRecursiveNodeOutput(currentSplitNode.next,indentLevel+1);
            if(currentSplitNode.next != currentSplitNode.otherNext) {
                debugRecursiveNodeOutput(currentSplitNode.otherNext, indentLevel + 1);
            }
        } else {
            System.out.println("\t".repeat(indentLevel) + "- " + (indentLevel+1) + ". " + currentNode.actionDebugText);
            debugRecursiveNodeOutput(currentNode.next,indentLevel+1);
        }
    }

    public static TurnAction drawCardAsAction(int playerID) {
        Map<String, Integer> storedData = new HashMap<>();
        storedData.put("playerID", playerID);
        TurnAction moveToNextTurn = new TurnAction(null, storedData, TurnActionFactory::moveNextTurn, "Move to Next Turn");
        TurnAction playCard = new TurnAction(null, storedData, TurnActionFactory::playCardAsActionFromData, "Play the Drawn Card");
        TurnDecisionAction keepOrPlay = new TurnDecisionAction(moveToNextTurn, playCard, true,
                "keepOrPlay", storedData, TurnActionFactory::beginChoiceOverlay, "Keep Or Play Choice");
        TurnDecisionAction isForcedPlay = new TurnDecisionAction(keepOrPlay, playCard, false,
                "isForcedPlay", storedData, TurnActionFactory::checkForcedPlayRule, "Check if the Forced Play is enabled and force the play if so.");
        TurnAction keepDrawing = new TurnAction(null, storedData, TurnActionFactory::drawCardAsActionFromData, "Draw Another Card (Recursive Tree)");
        TurnDecisionAction drawTillCanPlay = new TurnDecisionAction(moveToNextTurn,keepDrawing,false,
                "drawTillCanPlay?", storedData, TurnActionFactory::checkDrawTillCanPlayRule, "Check Draw Till Can Play Rule");
        TurnDecisionAction canPlayCard = new TurnDecisionAction(drawTillCanPlay, isForcedPlay, false,
                "cardPlayable", storedData, TurnActionFactory::isCardPlayable, "Check is the Card Playable");
        return new TurnAction(canPlayCard, storedData, TurnActionFactory::drawCard, "Draw a Card");
    }

    private static void playCardAsActionFromData(Map<String, Integer> storedData) {
        TurnAction playCard = playCardAsAction(storedData.get("playerID"), storedData.get("cardID"),
                storedData.get("faceValueID"), storedData.get("colourID"));
        playCard.injectProperty("drawCount", storedData.get("drawCount"));
        CurrentGameInterface.getCurrentGame().setCurrentTurnAction(playCard);
    }

    private static void drawCardAsActionFromData(Map<String, Integer> storedData) {
        TurnAction drawCardSequence = drawCardAsAction(storedData.get("playerID"));
        CurrentGameInterface.getCurrentGame().setCurrentTurnAction(drawCardSequence);
    }

    private static TurnAction playPlus2Action(Map<String, Integer> storedData) {
        TurnAction moveToNextTurn = new TurnAction(null, storedData, TurnActionFactory::moveNextTurn, "Move to Next Turn");
        TurnAction dealPenalty = new TurnAction(moveToNextTurn, storedData, TurnActionFactory::drawNCards, "Draw N Number Cards");
        TurnAction playCard = new TurnAction(null, storedData, TurnActionFactory::playCardAsActionFromData, "Play another +2 (Recursive)");
        TurnDecisionAction waitForPlay2OrCancel = new TurnDecisionAction(dealPenalty,playCard, true,
                "isStacking", storedData, TurnActionFactory::beginChoiceOverlay, "Check for +2 or Cancel Choice");
        TurnDecisionAction checkCanRespond = new TurnDecisionAction(dealPenalty, waitForPlay2OrCancel, false,
                "hasPlus2AndResponseAllowed", storedData, TurnActionFactory::hasPlus2AndResponseAllowed, "Can Stack and has a +2");
        TurnAction increaseDrawCount = new TurnAction(checkCanRespond, storedData, TurnActionFactory::increaseDrawCountBy2, "Increase N (drawCount) by 2");
        return new TurnAction(increaseDrawCount, storedData, TurnActionFactory::moveNextTurn, "Move to Next Turn");
    }

    private static TurnAction playPlus4Action(Map<String, Integer> storedData) {
        TurnAction moveToNextSkipDamagedPlayer = new TurnAction(null, storedData, TurnActionFactory::moveNextTurn, "Move to Next Turn");
        TurnAction drawNCards = new TurnAction(moveToNextSkipDamagedPlayer, storedData, TurnActionFactory::drawNCards, "Draw N Number Cards");
        TurnAction increaseDrawBy4 = new TurnAction(drawNCards, storedData, TurnActionFactory::increaseDrawCountBy4, "Increase N (drawCount) by 4");
        TurnAction playCardAsResponse = new TurnAction(null, storedData, TurnActionFactory::playCardAsActionFromData, "Stack +4 on Previous (Recursive)");
        TurnAction increaseDrawBy4ThenStack = new TurnAction(playCardAsResponse, storedData, TurnActionFactory::increaseDrawCountBy4, "Increase N (drawCount) by 4");
        TurnDecisionAction isChainingCard = new TurnDecisionAction(increaseDrawBy4, increaseDrawBy4ThenStack,
                false, "isChaining", storedData, null, "No Action");
        TurnAction drawNCardsAndDoNothing = new TurnAction(null, storedData, TurnActionFactory::drawNCards, "Draw N Number Cards");
        TurnAction moveBackToNext = new TurnAction(drawNCardsAndDoNothing, storedData, TurnActionFactory::moveNextTurn, "Move to Next Turn");
        TurnAction applyPenalty = new TurnAction(moveBackToNext, storedData, TurnActionFactory::draw4ChallengeSuccess, "Apply penalty (+4) to Player");
        TurnAction moveToPreviousPlayer = new TurnAction(applyPenalty, storedData, TurnActionFactory::movePrevious, "Move to Previous Player");
        TurnAction increaseDrawBy2 = new TurnAction(increaseDrawBy4, storedData, TurnActionFactory::increaseDrawCountBy2, "Increase N (drawCount) by 2");
        TurnDecisionAction couldPreviousPlayCard = new TurnDecisionAction(increaseDrawBy2, moveToPreviousPlayer,
                false, "couldPreviousPlayCard", storedData, TurnActionFactory::showChallengeResult, "Could the Previous Player Have played a Card? (No Action)");
        TurnDecisionAction isChallenging = new TurnDecisionAction(isChainingCard, couldPreviousPlayCard, true,
                "isChallenging", storedData, TurnActionFactory::beginChoiceOverlay, "Ask if the player wants to Challenge, Stack, or Do Nothing");
        TurnDecisionAction canChallengeOrStack = new TurnDecisionAction(increaseDrawBy4, isChallenging, false,
                "canChallenge", storedData, TurnActionFactory::checkNoBluffingRule, "Check if a Challenge is allowed or if there is a card to Stack");
        TurnAction moveToNextTurn = new TurnAction(canChallengeOrStack, storedData, TurnActionFactory::moveNextTurn, "Move to Next Turn");
        TurnAction setTopOfPileColour = new TurnAction(moveToNextTurn, storedData, TurnActionFactory::setTopPileColour, "Change the Colour on Top of Pile");
        TurnDecisionAction chooseWildColour = new TurnDecisionAction(setTopOfPileColour, setTopOfPileColour,
                true, "wildColour", storedData, TurnActionFactory::beginChoiceOverlay, "Ask player for a Colour Choice");
        return new TurnAction(chooseWildColour, storedData, TurnActionFactory::checkCouldPlayCard, "Check if a Card Could have been Played");
    }

    private static TurnAction playWildAction(Map<String, Integer> storedData) {
        TurnAction moveToNextTurn = new TurnAction(null, storedData, TurnActionFactory::moveNextTurn, "Move to Next Turn");
        TurnAction setTopOfPileColour = new TurnAction(moveToNextTurn, storedData, TurnActionFactory::setTopPileColour, "Change the Colour on Top of Pile");
        return new TurnDecisionAction(setTopOfPileColour, setTopOfPileColour,
                true, "wildColour", storedData, TurnActionFactory::beginChoiceOverlay, "Ask player for a Colour Choice");
    }

    private static TurnAction playSkipAction(Map<String, Integer> storedData) {
        TurnAction moveToNextTurnAtEnd = new TurnAction(null, storedData, TurnActionFactory::moveNextTurn, "Move to Next Turn");
        TurnAction showSkip = new TurnAction(moveToNextTurnAtEnd, storedData, TurnActionFactory::showSkip, "Show a Skip Icon Over Player");
        return new TurnAction(showSkip, storedData, TurnActionFactory::moveNextTurn, "Move to Next Turn");
    }

    private static TurnAction playReverseAction(Map<String, Integer> storedData) {
        TurnAction moveToNextTurn = new TurnAction(null, storedData, TurnActionFactory::moveNextTurn, "Move to Next Turn");
        return new TurnAction(moveToNextTurn, storedData, TurnActionFactory::togglePlayDirection, "Toggle Direction of Play");
    }

    private static TurnAction playSwapAction(Map<String, Integer> storedData) {
        TurnAction moveToNextTurn = new TurnAction(null, storedData, TurnActionFactory::moveNextTurn, "Move to Next Turn");
        TurnAction swapHands = new TurnAction(moveToNextTurn, storedData, TurnActionFactory::swapHandWithOther, "Swap Hands with Selected Player");
        return new TurnDecisionAction(swapHands,swapHands,true,
                "otherPlayer",storedData,TurnActionFactory::beginChoiceOverlay, "Choose Other Player to Swap With");
    }

    private static TurnAction playPassAllAction(Map<String, Integer> storedData) {
        TurnAction moveToNextTurn = new TurnAction(null, storedData, TurnActionFactory::moveNextTurn, "Move to Next Turn");
        return new TurnAction(moveToNextTurn, storedData, TurnActionFactory::passAllHands, "Pass All Hands");
    }

    private static TurnAction cardIDToTurnAction(int faceValueID, Map<String, Integer> storedData) {
        return switch (CurrentGameInterface.getCurrentGame().getRuleSet().getActionForCard(faceValueID)) {
            case Plus2 -> playPlus2Action(storedData);
            case Plus4 -> playPlus4Action(storedData);
            case Wild -> playWildAction(storedData);
            case Skip -> playSkipAction(storedData);
            case Reverse -> playReverseAction(storedData);
            case Swap -> playSwapAction(storedData);
            case PassAll -> playPassAllAction(storedData);
            case Nothing -> new TurnAction(null, storedData, TurnActionFactory::moveNextTurn, "Move to Next Turn");
        };
    }

    private static void drawCard(Map<String, Integer> storedData) {
        Deck deck = CurrentGameInterface.getCurrentGame().getDeck();
        Card drawnCard = deck.drawCard();
        storedData.put("cardID", drawnCard.getCardID());
        storedData.put("faceValueID", drawnCard.getFaceValueID());
        storedData.put("colourID", drawnCard.getColourID());
        CurrentGameInterface.getCurrentGame().getCurrentPlayer().addCardToHand(drawnCard);
    }

    private static void placeCard(Map<String, Integer> storedData) {
        Player currentPlayer = CurrentGameInterface.getCurrentGame().getCurrentPlayer();
        Card cardToPlace = currentPlayer.getCardByID(storedData.get("cardID"));
        currentPlayer.removeCard(cardToPlace);
        CurrentGameInterface.getCurrentGame().placeCard(cardToPlace);
    }

    private static void moveNextTurn(Map<String, Integer> storedData) {
        CurrentGameInterface.getCurrentGame().moveToNextPlayer();
    }

    private static void increaseDrawCountBy2(Map<String, Integer> storedData) {
        increaseDrawCountByN(2, storedData);
    }

    private static void increaseDrawCountBy4(Map<String, Integer> storedData) {
        increaseDrawCountByN(4, storedData);
    }

    private static void increaseDrawCountByN(int N, Map<String, Integer> storedData) {
        int result = N;
        if(storedData.containsKey("drawCount") && storedData.get("drawCount") != null) {
            result += storedData.get("drawCount");
        }
        storedData.put("drawCount", result);
    }

    private static void drawNCards(Map<String, Integer> storedData) {
        if(storedData.containsKey("drawCount") && storedData.get("drawCount") != null && storedData.get("drawCount") > 0) {
            int count = storedData.get("drawCount");
            for(int i = 0; i < count; i++) {
                drawCard(storedData);
            }
            CurrentGameInterface.getCurrentGame().showGeneralOverlay(
                    "DrawN"+CurrentGameInterface.getCurrentGame().getCurrentPlayer().getPlayerID()
                                + ";" + count);
            storedData.remove("drawCount");
        }
    }

    private static void isCardPlayable(Map<String, Integer> storedData) {
        Card latestCard = CurrentGameInterface.getCurrentGame().getTopCard();
        boolean isPlayable = storedData.get("faceValueID") == latestCard.getFaceValueID()
                || storedData.get("colourID") == latestCard.getColourID()
                || storedData.get("faceValueID") >= 13;
        storedData.put("cardPlayable", isPlayable ? 1 : 0);
    }

    private static void beginChoiceOverlay(Map<String, Integer> storedData) {
        CurrentGameInterface.getCurrentGame().showOverlayForTurnAction();
    }

    private static void checkDrawTillCanPlayRule(Map<String, Integer> storedData) {
        storedData.put("drawTillCanPlay?",
                CurrentGameInterface.getCurrentGame().getRuleSet().shouldDrawnTillCanPlay() ? 1 : 0);
    }

    private static void hasPlus2AndResponseAllowed(Map<String, Integer> storedData) {
        if(CurrentGameInterface.getCurrentGame().getRuleSet().canStackCards() &&
                CurrentGameInterface.getCurrentGame().getCurrentPlayer().getHand().stream().anyMatch(card -> card.getFaceValueID() == 10)) {
            storedData.put("hasPlus2AndResponseAllowed", 1);
        } else {
            storedData.put("hasPlus2AndResponseAllowed", 0);
        }
    }

    private static void showSkip(Map<String, Integer> storedData) {
        CurrentGameInterface.getCurrentGame().showGeneralOverlay("SkipVisual"
                + CurrentGameInterface.getCurrentGame().getCurrentPlayer().getPlayerID());
    }

    private static void togglePlayDirection(Map<String, Integer> storedData) {
        CurrentGameInterface.getCurrentGame().toggleTurnDirection();
    }

    private static void setTopPileColour(Map<String, Integer> storedData) {
        CurrentGameInterface.getCurrentGame().setTopCardColour(storedData.get("colourID"));
    }

    private static void checkCouldPlayCard(Map<String, Integer> storedData) {
        List<Card> recentCards = CurrentGameInterface.getCurrentGame().getRecentCards();
        Card cardBeforeLast = recentCards.get(recentCards.size()-2);
        List<Card> validMoves = CurrentGameInterface.getCurrentGame().getCurrentPlayer().getValidMoves(
                cardBeforeLast.getFaceValueID(), cardBeforeLast.getColourID());
        for(Card card : validMoves) {
            if(card.getFaceValueID() < 13) {
                storedData.put("couldPreviousPlayCard",1);
                return;
            }
        }
        storedData.put("couldPreviousPlayCard",0);
    }

    private static void draw4ChallengeSuccess(Map<String, Integer> storedData) {
        for(int i = 0; i < 4; i++) {
            drawCard(storedData);
        }
        CurrentGameInterface.getCurrentGame().showGeneralOverlay(
                "DrawN"+CurrentGameInterface.getCurrentGame().getCurrentPlayer().getPlayerID() + ";4");
    }

    private static void movePrevious(Map<String, Integer> storedData) {
        togglePlayDirection(storedData);
        moveNextTurn(storedData);
        togglePlayDirection(storedData);
    }

    private static void swapHandWithOther(Map<String, Integer> storedData) {
        int targetPlayerID = storedData.get("otherPlayer");
        Player targetPlayer = CurrentGameInterface.getCurrentGame().getPlayerByID(targetPlayerID);
        Object[] targetPlayerHand = targetPlayer.getHand().toArray();
        targetPlayer.emptyHand();
        Player currentPlayer = CurrentGameInterface.getCurrentGame().getCurrentPlayer();
        Object[] currentPlayerHand = currentPlayer.getHand().toArray();
        currentPlayer.emptyHand();
        for(Object card : targetPlayerHand) {
            currentPlayer.addCardToHand((Card)card);
        }
        for(Object card : currentPlayerHand) {
            targetPlayer.addCardToHand((Card)card);
        }
    }

    private static void passAllHands(Map<String, Integer> storedData) {
        List<Object[]> hands = new ArrayList<>();
        List<Player> players = CurrentGameInterface.getCurrentGame().getAllPlayers();
        for(Player player : players) {
            hands.add(player.getHand().toArray());
            player.emptyHand();
        }

        if(CurrentGameInterface.getCurrentGame().isIncreasing()) {
            Object[] movedHand = hands.get(0);
            hands.remove(0);
            hands.add(movedHand);
        } else {
            Object[] movedHand = hands.get(hands.size()-1);
            hands.remove(hands.size()-1);
            hands.add(0, movedHand);
        }

        for(int playerID = 0; playerID < players.size(); playerID++) {
            for(Object card : hands.get(playerID)) {
                players.get(playerID).addCardToHand((Card)card);
            }
        }
    }

    private static void showChallengeResult(Map<String, Integer> storedData) {
        if(storedData.get("couldPreviousPlayCard") == 0) {
            CurrentGameInterface.getCurrentGame().showGeneralOverlay(
                    "ChallengeFailed"+CurrentGameInterface.getCurrentGame().getCurrentPlayer().getPlayerID());
        } else {
            CurrentGameInterface.getCurrentGame().showGeneralOverlay(
                    "ChallengeSuccess"+CurrentGameInterface.getCurrentGame().getCurrentPlayer().getPlayerID());
        }
    }

    private static void checkNoBluffingRule(Map<String, Integer> storedData) {
        boolean canStack = CurrentGameInterface.getCurrentGame().getRuleSet().canStackCards();
        boolean hasAPlus4 = CurrentGameInterface.getCurrentGame().getCurrentPlayer().getHand().stream().anyMatch(card -> card.getFaceValueID() == 13);
        boolean canBluff = !CurrentGameInterface.getCurrentGame().getRuleSet().getNoBluffingRule();

        boolean canChallenge = canBluff || (canStack && hasAPlus4);

        storedData.put("canChallenge",canChallenge ? 1 : 0);
    }

    private static void checkForcedPlayRule(Map<String, Integer> storedData) {
        storedData.put("isForcedPlay", CurrentGameInterface.getCurrentGame().getRuleSet().getForcedPlayRule() ? 1 : 0);
    }
}
