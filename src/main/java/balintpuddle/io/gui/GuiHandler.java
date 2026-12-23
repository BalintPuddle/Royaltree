package balintpuddle.io.gui;

import balintpuddle.Main;
import balintpuddle.io.gui.dialog.CardDialog;
import balintpuddle.io.input.Input;
import balintpuddle.io.input.InteractionMode;
import balintpuddle.io.renderer.Renderer;
import balintpuddle.tree.card.Card;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.net.URL;
import java.util.ArrayList;

public class GuiHandler {
    public static JLabel cordsLabel;
    private static ArrayList<JButton> buttons;
    private static GuiPanel sidebar;
    private static JButton moveButton, addButton, editButton, connectionButton, deleteButton;

    private static InteractionMode mode;
    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void init() {
        sidebar = new GuiPanel();
        sidebar.setSize(Renderer.window.getHeight()/15, Renderer.window.getHeight()/3);
        sidebar.setLocation(10, 10);
        sidebar.setLayout(new GridLayout(5, 1, 0, 1));
        sidebar.setBackground(Color.GRAY);
        sidebar.setVisible(true);

        buttons = new ArrayList<>();
        addButtons(sidebar);

        cordsLabel = new JLabel("0 0");
        cordsLabel.setSize(100, 100);
        cordsLabel.setForeground(Color.BLACK);
        cordsLabel.setLocation(Renderer.window.getWidth()/51, (int) (Renderer.window.getHeight() * 0.90));
        cordsLabel.setFont(new Font("Arial", Font.BOLD, Renderer.window.getHeight()/50));
        cordsLabel.setSize(Renderer.window.getWidth()/15, Renderer.window.getHeight()/15);

        Renderer.window.addPanel(sidebar);
        Renderer.window.getContainer().add(cordsLabel);
        Renderer.refresh();

        mode = InteractionMode.MOVE;
    }

    public static void onWindowResize(int newWidth, int newHeight) {
        if (sidebar != null) { //Sometimes this gets called before its initialized so it has to be null checked
            sidebar.setSize(newHeight/15, newHeight/3);
        }
        if (cordsLabel != null) { //Sometimes this gets called before its initialized so it has to be null checked
            cordsLabel.setLocation(newHeight/51, (int) (newHeight * 0.90));
            cordsLabel.setFont(new Font("Arial", Font.BOLD, newHeight/50));
            cordsLabel.setSize(newWidth/15, newHeight/15);
        }
    }

    private static void addButtons(GuiPanel toolpanel) {
        moveButton = createButton("/moveicon.png");
        addButton = createButton("/addicon.png");
        editButton = createButton("/editicon.png");
        connectionButton = createButton("/connecticon.png");
        deleteButton = createButton("/deleteicon.png");

        toggleButtonVisuals(0);

        //CLICK ACTION LISTENERS -------------------------------------------

        moveButton.addActionListener(_ -> {
            setMode(InteractionMode.MOVE);
            log.info("-> INTERACTION MODE: MOVE");
        });

        addButton.addActionListener(_ -> {
            setMode(InteractionMode.ADD);
            log.info("-> INTERACTION MODE: ADD");
        });

        editButton.addActionListener(_ -> {
            setMode(InteractionMode.EDIT);
            log.info("-> INTERACTION MODE: EDIT");
        });

        connectionButton.addActionListener(_ -> {
            setMode(InteractionMode.CONNECT);
            log.info("-> INTERACTION MODE: CONNECT");
        });

        deleteButton.addActionListener(_ -> {
            setMode(InteractionMode.DELETE);
            log.info("-> INTERACTION MODE: DELETE");
        });

        toolpanel.add(moveButton);
        toolpanel.add(addButton);
        toolpanel.add(editButton);
        toolpanel.add(connectionButton);
        toolpanel.add(deleteButton);
        toolpanel.setBorder(BorderFactory.createLineBorder(Color.black));
    }

    private static JButton createButton(String iconpath) {
        JButton button = new JButton();
        button.setFocusable(false);
        button.setEnabled(false);
        button.setBackground(Color.WHITE);

        URL buttonIconURL = GuiHandler.class.getResource(iconpath);

        if (buttonIconURL != null) {
            ImageIcon icon = new ImageIcon(buttonIconURL);
            Image scaled = icon.getImage().getScaledInstance(Renderer.window.getHeight()/20, Renderer.window.getHeight()/20, Image.SCALE_SMOOTH);
            button.setIcon(new ImageIcon(scaled));
        }
        else {
            log.error("Could not find button icon with path: {}", iconpath);
        }
        buttons.add(button);

        button.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                if (buttonIconURL != null) {
                    ImageIcon icon = new ImageIcon(buttonIconURL);
                    Image scaled = icon.getImage().getScaledInstance(Renderer.window.getHeight()/20, Renderer.window.getHeight()/20, Image.SCALE_SMOOTH);
                    button.setIcon(new ImageIcon(scaled));
                }
            }
        });

        return button;
    }

    public static void openCardEditor(Card card) {
        Renderer.window.createDialog("Card editor: " + card.getHeader(), 300, 250, new CardDialog(), card);
    }

    public static InteractionMode getMode() {
        return mode;
    }

    public static void setMode(InteractionMode mode) {
        GuiHandler.mode = mode;
        toggleButtonVisuals(mode.ordinal());
        Input.resetPairs();
    }

    public static void toggleButtonVisuals(int index) {
        for (JButton button : buttons) {
            if (button == buttons.get(index)) {
                button.setEnabled(false);
            }
            else {
                button.setEnabled(true);
            }
        }
    }
}