package balintpuddle.io.input;

import balintpuddle.global.MutableFlags;
import balintpuddle.io.Camera;
import balintpuddle.io.gui.dialog.SettingsDialog;
import balintpuddle.io.gui.scenegui.BoxPanel;
import balintpuddle.io.gui.scenegui.InteractablePanel;
import balintpuddle.io.gui.GuiHandler;
import balintpuddle.io.renderer.Renderer;
import balintpuddle.tree.card.Card;
import balintpuddle.tree.card.CardSizeTypes;
import balintpuddle.tree.card.CardTeamAssignments;
import balintpuddle.tree.card.TreeHandler;
import balintpuddle.tree.team.TeamHandler;
import balintpuddle.math.Vector2i;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;

public class Input implements KeyListener, MouseListener {
    private static final int MOVE_SPEED = 15;

    public static boolean dragging;
    public static Card[] connectionPair;
    public static Component selectedComponent;
    public static int selectedWidth, selectedHeight;

    public Input() {
        dragging = false;
        connectionPair = new Card[2];
    }

    @Override
    public void keyTyped(KeyEvent e) {

    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyChar() == 'w') {
            Renderer.scene.transformAll(0, -MOVE_SPEED);
        }
        else if (e.getKeyChar() == 's') {
            Renderer.scene.transformAll(0, MOVE_SPEED);
        }
        else if (e.getKeyChar() == 'a') {
            Renderer.scene.transformAll(-MOVE_SPEED, 0);
        }
        else if (e.getKeyChar() == 'd') {
            Renderer.scene.transformAll(MOVE_SPEED, 0);
        }

        else if (e.getKeyChar() == 'e') {
            createCardAtPoint(MouseInfo.getPointerInfo().getLocation());
        }
        else if (e.getKeyChar() == 'c') {
            Renderer.scene.transformAll(-Camera.x, -Camera.y);
        }
        else if (e.getKeyChar() == 't') {
            Renderer.window.createDialog("Project Settings", 900, 400, new SettingsDialog(), 1);
        }
        else if (e.getKeyChar() == 'n') {
            if (TreeHandler.getCount() > 0) {
                int maxDistance = 0;
                Card nearest = null;
                for (Card card : TreeHandler.getCards()) {
                    int distance = (new Vector2i(card.getPosition().x - Camera.x, card.getPosition().y - Camera.y)).magnitude();
                    if (distance > maxDistance) {
                        maxDistance = distance;
                        nearest = card;
                    }
                }
                Renderer.scene.transformAll(
                        nearest.getPosition().x - Renderer.window.getWidth()/2,
                        nearest.getPosition().y - Renderer.window.getHeight()/2);
            }
        }
        else if (e.getKeyChar() == '1') {
            GuiHandler.setMode(InteractionMode.MOVE);
        }
        else if (e.getKeyChar() == '2') {
            GuiHandler.setMode(InteractionMode.ADD);
        }
        else if (e.getKeyChar() == '3') {
            GuiHandler.setMode(InteractionMode.EDIT);
        }
        else if (e.getKeyChar() == '4') {
            GuiHandler.setMode(InteractionMode.CONNECT);
        }
        else if (e.getKeyChar() == '5') {
            GuiHandler.setMode(InteractionMode.DELETE);
        }
        else if (e.getKeyCode() == KeyEvent.VK_ENTER) {
            if (GuiHandler.getMode() == InteractionMode.CONNECT) {
                if (connectionPair[0] != null && connectionPair[1] != null) {
                    connectPairs();
                }
            }
        }
        else if (e.getKeyCode() == KeyEvent.VK_DELETE) {
            if (GuiHandler.getMode() == InteractionMode.CONNECT) {
                if (connectionPair[0] != null && connectionPair[1] != null) {
                    disconnectPairs();
                }
            }
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {

    }

    //MOUSE EVENTS ------------------------------------------------

    @Override
    public void mouseClicked(MouseEvent e) {

    }

    @Override
    public void mousePressed(MouseEvent e) {
        if (GuiHandler.getMode() == InteractionMode.MOVE) {
            if (e.getButton() == 1) {
                Component component = Renderer.window.getComponentAt(e.getX(), e.getY());
                if (component instanceof InteractablePanel) {
                    selectedComponent = component;
                    selectedWidth = component.getWidth();
                    selectedHeight = component.getHeight();
                    dragging = true;
                }
            }
        }
        else if (GuiHandler.getMode() == InteractionMode.ADD) {
            if (e.getButton() == 1) {
                createCardAtPoint(MouseInfo.getPointerInfo().getLocation());
            }
        }
        else if (GuiHandler.getMode() == InteractionMode.EDIT) {
            if (e.getButton() == 1) {
                Component component = Renderer.window.getComponentAt(e.getX(), e.getY());
                if (component instanceof InteractablePanel) {
                    selectedComponent = component;
                    GuiHandler.openCardEditor(TreeHandler.getCardByPanel((JPanel) selectedComponent));
                }
            }
        }
        else if (GuiHandler.getMode() == InteractionMode.CONNECT) {
            if (e.getButton() == 1) {
                Component component = Renderer.window.getComponentAt(e.getX(), e.getY());
                if (connectionPair[0] != null) {
                    if (connectionPair[1] != null) {
                        connectPairs();
                    }
                    else {
                        if (component instanceof InteractablePanel) {
                            selectedComponent = component;
                            ((BoxPanel) selectedComponent).setHighlighted(true);

                            connectionPair[1] = TreeHandler.getCardByPanel((JPanel) selectedComponent);
                        }
                    }
                }
                else {
                    if (component instanceof InteractablePanel) {
                        selectedComponent = component;
                        ((BoxPanel) selectedComponent).setHighlighted(true);

                        connectionPair[0] = TreeHandler.getCardByPanel((JPanel) selectedComponent);
                    }
                }
            }
            else if (e.getButton() == 3) {
                resetPairs();
            }
        }
        else if (GuiHandler.getMode() == InteractionMode.DELETE) {
            if (e.getButton() == 1) {
                Component component = Renderer.window.getComponentAt(e.getX(), e.getY());
                if (component instanceof InteractablePanel panel) {
                    Card card = TreeHandler.getCardByPanel(panel);
                    card.removeChildren();
                    if (card.hasParents()) {
                        card.getParents().getFirst().removeChild(card);
                    }
                    Renderer.window.removePanel(panel);
                    Renderer.window.getContainer().repaint();
                    TreeHandler.removeCard(card);
                }
            }
        }
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        dragging = false;
        selectedComponent = null;
    }

    @Override
    public void mouseEntered(MouseEvent e) {

    }

    @Override
    public void mouseExited(MouseEvent e) {

    }

    private static void connectPairs() {
        TreeHandler.connect(connectionPair[0], connectionPair[1]);
        resetPairs();
    }

    private static void disconnectPairs() {
        TreeHandler.disconnect(connectionPair[0], connectionPair[1]);
        resetPairs();
    }

    public static void resetPairs() {
        if (connectionPair[0] != null) {
            ((BoxPanel) connectionPair[0].getPanel()).setHighlighted(false);
            connectionPair[0] = null;
        }
        if (connectionPair[1] != null) {
            ((BoxPanel) connectionPair[1].getPanel()).setHighlighted(false);
            connectionPair[1] = null;
        }
    }

    private static void createCardAtPoint(Point point) {
        TreeHandler.addCard(
                Renderer.window.PositionToGrid(Renderer.scene.screenToWorldSpace(new Vector2i(
                        point.x - CardSizeTypes.SMALL.x/2 - Renderer.window.getWindowScrenLocation().x,
                        point.y - CardSizeTypes.SMALL.y/2 - Renderer.window.getWindowScrenLocation().y))),
                TreeHandler.getTeamMode() == CardTeamAssignments.DEFAULT ? TeamHandler.getdefault() : MutableFlags.lastUsedTeam,
                CardSizeTypes.SMALL
        );
    }

    public static void moveComponentToMouse() {
        try {
            Vector2i newPos = Renderer.window.PositionToGridPosition(Renderer.scene.screenToWorldSpace(
                    MouseInfo.getPointerInfo().getLocation().x - selectedWidth/2 - Renderer.window.getWindowScrenLocation().x,
                    MouseInfo.getPointerInfo().getLocation().y - selectedHeight/2 - Renderer.window.getWindowScrenLocation().y)
            );
            if (selectedComponent != null) {
                selectedComponent.setLocation(newPos.x, newPos.y);
                Card card = TreeHandler.getCardByPanel((JPanel) selectedComponent);
                card.update();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}