import java.awt.*;

public class StackChoiceOverlay extends WndInterface implements TurnDecisionOverlayInterface {
    private final Button declineButton;
    private TurnActionFactory.TurnDecisionAction currentAction;
    private final Player playerReference;

    // Init overlay with decline button and player reference
    public StackChoiceOverlay(Rectangle bounds) {
        super(bounds);
        setEnabled(false);
        Position centre = bounds.getCentre();
        declineButton = new Button(new Position(centre.x-50, centre.y+100), 100, 40, "Decline", 0);
        playerReference = CurrentGameInterface.getCurrentGame().getBottomPlayer();
    }

    @Override
    public void update(int deltaTime) {}

    @Override
    public void paint(Graphics g) {
        declineButton.paint(g);
    }

    @Override
    public void showOverlay(TurnActionFactory.TurnDecisionAction currentAction) {
        this.currentAction = currentAction;
        setEnabled(true);
    }

    @Override
    public void handleMouseMove(Position mousePosition) {
        if(!isEnabled()) return;
        declineButton.setHovering(declineButton.isPositionInside(mousePosition));
    }

    @Override
    public void handleMousePress(Position mousePosition, boolean isLeft) {
        if(!isEnabled()) return;

        if(declineButton.isPositionInside(mousePosition)) {
            currentAction.injectFlagProperty(0);
            setEnabled(false);
            return;
        }

        Card clickedCard = playerReference.chooseCardFromClick(mousePosition);
        if(clickedCard != null && clickedCard.getFaceValueID() == 10) {
            currentAction.injectProperty("faceValueID", clickedCard.getFaceValueID());
            currentAction.injectProperty("colourID", clickedCard.getColourID());
            currentAction.injectProperty("cardID", clickedCard.getCardID());
            currentAction.injectFlagProperty(1);
            setEnabled(false);
        }
    }
}
