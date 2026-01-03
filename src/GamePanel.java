import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class GamePanel extends JPanel implements MouseListener, MouseMotionListener, ActionListener {
    public static final int PANEL_HEIGHT = 720;
    public static final int PANEL_WIDTH = 1280;

    private final PauseInterface pauseWnd; 
    private WndInterface activeInterface; 
    public static boolean DEBUG_MODE;

    public GamePanel() {
        setPreferredSize(new Dimension(PANEL_WIDTH, PANEL_HEIGHT));
        setBackground(Theme.BACKGROUND);

        pauseWnd = new PauseInterface(new Rectangle(PANEL_WIDTH/2-100,PANEL_HEIGHT/2-100,200,200), this);
        pauseWnd.setEnabled(false);

        showLobby(); 

        Timer updateTimer = new Timer(20, this); 
        updateTimer.start();

        addMouseListener(this);
        addMouseMotionListener(this);
        DEBUG_MODE = false;
    }

    public void showLobby() {
        if(!(activeInterface instanceof LobbyInterface)) {
            activeInterface = new LobbyInterface(new Rectangle(0, 0, PANEL_WIDTH, PANEL_HEIGHT), this);
        }
        setPauseState(false);
    }

    public void showPostGame(List<Player> playerList, RuleSet ruleSet) {
        activeInterface = new PostGameInterface(new Rectangle(0,0,PANEL_WIDTH, PANEL_HEIGHT),
                                                playerList, ruleSet, this);
    }

    public void startGame(List<LobbyPlayer> playerList, RuleSet ruleSet) {
        activeInterface = new CurrentGameInterface(new Rectangle(0,0,PANEL_WIDTH,PANEL_HEIGHT),
                                                    ruleSet, playerList, this);
    }

    public void startNextRound(List<Player> playerList, RuleSet ruleSet) {
        activeInterface = new CurrentGameInterface(new Rectangle(0,0,PANEL_WIDTH,PANEL_HEIGHT),
                playerList, ruleSet, this);
    }

    public void paint(Graphics g) {
        super.paint(g);
        if(activeInterface != null) activeInterface.paint(g);
        if(pauseWnd.isEnabled()) pauseWnd.paint(g);
        if(DEBUG_MODE) {
            g.setColor(Theme.TEXT);
            g.setFont(new Font("Arial", Font.BOLD, 20));
            g.drawString("DEBUG ON", 10,20);
        }
    }

    public void setPauseState(boolean isPaused) {
        if(activeInterface != null) activeInterface.setEnabled(!isPaused);
        pauseWnd.setEnabled(isPaused);
    }

    public void quitGame() {
        System.exit(0);
    }

    public void handleInput(int keyCode) {
        if(keyCode == KeyEvent.VK_ESCAPE) setPauseState(!pauseWnd.isEnabled());
        else if(keyCode == KeyEvent.VK_0) DEBUG_MODE = !DEBUG_MODE;
        else activeInterface.handleInput(keyCode);
        repaint();
    }

    @Override
    public void mousePressed(MouseEvent e) {
        Position mousePosition = new Position(e.getX(), e.getY());
        pauseWnd.handleMousePress(mousePosition, e.getButton() == 1);
        if(activeInterface != null) activeInterface.handleMousePress(mousePosition, e.getButton() == 1);
        repaint();
    }

    public void paintUnoTitle(Graphics g, Rectangle bounds) {
        g.setFont(new Font("Arial", Font.BOLD, 40));
        g.drawString("UNO!", bounds.width/2-40, 50);
        g.setFont(new Font("Arial", Font.BOLD, 10));
        g.drawString("Developed by BMSCE", bounds.width/2-70, 65);

        g.setFont(new Font("Arial", Font.BOLD, 40));
        g.setColor(Card.getColourByID(0)); g.drawString("U", bounds.width/2-40+2, 48);
        g.setColor(Card.getColourByID(1)); g.drawString("N", bounds.width/2-40+32, 48);
        g.setColor(Card.getColourByID(2)); g.drawString("O", bounds.width/2-40+62, 48);
        g.setColor(Card.getColourByID(3)); g.drawString("!", bounds.width/2-40+92, 48);
    }

    @Override
    public void mouseMoved(MouseEvent e) {
        Position mousePosition = new Position(e.getX(), e.getY());
        pauseWnd.handleMouseMove(mousePosition);
        if(activeInterface != null) activeInterface.handleMouseMove(mousePosition);
        repaint();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if(activeInterface != null) activeInterface.update(20);
        repaint();
    }

    @Override public void mouseClicked(MouseEvent e) {}
    @Override public void mouseReleased(MouseEvent e) {}
    @Override public void mouseEntered(MouseEvent e) {}
    @Override public void mouseExited(MouseEvent e) {}
    @Override public void mouseDragged(MouseEvent e) {}
}
