package balintpuddle.io.renderer;

import balintpuddle.global.ImmutableFlags;
import balintpuddle.io.file.ProjectHandler;
import balintpuddle.io.gui.GuiHandler;
import balintpuddle.io.gui.dialog.AboutDialog;
import balintpuddle.io.gui.dialog.DialogStrings;
import balintpuddle.io.gui.dialog.SettingsDialog;
import balintpuddle.io.gui.dialog.iDialogInfo;
import balintpuddle.io.input.Input;
import balintpuddle.scene.Scene;
import balintpuddle.math.Location;
import balintpuddle.math.Vector2i;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.net.URL;

public class Window {
    private JFrame frame;
    private Container container;

    private int grid_size = 50;
    private boolean showGrid;
    private static final Logger log = LoggerFactory.getLogger(Window.class);

    public Window() {
        createWindow();
    }

    public void createWindow() {
        frame = new JFrame();
        frame.setTitle(ImmutableFlags.TITLE);
        frame.setSize(getScrenResolution());
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(null);
        frame.setResizable(true);
        frame.setFocusable(true);
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setIconImage(getAppIcon());

        Input input = new Input();
        frame.addKeyListener(input);
        frame.addMouseListener(input);
        frame.setJMenuBar(createMenubar());
        frame.setVisible(true);

        showGrid = true;
        frame.setContentPane(new WindowPanel(grid_size, frame.getWidth()));
        container = frame.getContentPane();
        frame.requestFocus();

        frame.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                GuiHandler.onWindowResize(container.getWidth(), container.getHeight());
            }
        });

        frame.addWindowStateListener(e -> {
            if ((e.getNewState() & Frame.MAXIMIZED_BOTH) != 0) {
                GuiHandler.onWindowResize(container.getWidth(), container.getHeight());
            }
            else {
                GuiHandler.onWindowResize(container.getWidth(), container.getHeight());
            }
        });

        getScrenResolution();
        DialogStrings.init();
    }

    private Dimension getScrenResolution() {
        Rectangle bounds = frame.getGraphicsConfiguration().getBounds();
        return new Dimension(bounds.width, bounds.height);
    }

    private JMenuBar createMenubar() {
        //Sets up the top of the screen menu bar and its submenus
        JMenuBar bar = new JMenuBar();
        JMenu filemenu = new JMenu("File");
        JMenu editmenu = new JMenu("Edit");
        JMenu aboutmenu = new JMenu("About");
        JMenu helpmenu = new JMenu("Help");

        // [FILE] --> MENU ITEMS

            JMenuItem newproject = new JMenuItem("New Project");
            JMenuItem open = new JMenuItem("Open..");
            JMenuItem save = new JMenuItem("Save");
            JMenuItem saveas = new JMenuItem("Save As..");
            JMenuItem exit = new JMenuItem("Exit");

            newproject.addActionListener(_ -> {
                Renderer.scene = new Scene(this);
            });

            save.addActionListener(_ -> {
                ProjectHandler.save();
            });

            saveas.addActionListener(_ -> {
                ProjectHandler.saveAs();
            });

            open.addActionListener(_ -> {
                ProjectHandler.load();
            });

            exit.addActionListener(_ -> System.exit(0));

            filemenu.add(newproject);
            filemenu.add(open);
            filemenu.add(save);
            filemenu.add(saveas);
            filemenu.add(exit);

        // [EDIT] --> MENU ITEMS

            JMenuItem settings = new JMenuItem("Settings");

            settings.addActionListener(_ ->
                    Renderer.window.createDialog("Project Settings", 900, 400, new SettingsDialog(), null));

            JMenuItem teams = new JMenuItem("Teams");
            teams.addActionListener(_ ->
                    Renderer.window.createDialog("Project Settings", 900, 400, new SettingsDialog(), 1));

            editmenu.add(settings);
            editmenu.add(teams);

        // [ABOUT] --> MENU ITEMS
            JMenuItem royaltree  = new JMenuItem("Royaltree");
            royaltree.addActionListener(_ ->  {
                createDialog("About Royaltree", 900, 400, new AboutDialog(), DialogStrings.ABOUT_ROYALTREE);
            });
            JMenuItem credits = new JMenuItem("Credits");
            credits.addActionListener(_ -> {
                createDialog("Credits", 450, 300, new AboutDialog(), DialogStrings.ABOUT_CREDITS);
            });

            aboutmenu.add(royaltree);
            aboutmenu.add(credits);

        // [HELP --> MENU ITEMS
            JMenuItem docs = new JMenuItem("Open Docs");
            helpmenu.add(docs);

        //====================================================
        //Adding all the menus  to the bar
        bar.add(filemenu);
        bar.add(editmenu);
        bar.add(aboutmenu);
        bar.add(helpmenu);
        return bar;
    }

    public Image getAppIcon() {
        Image image = null;
        URL iconURL = GuiHandler.class.getResource("/appicon.png");

        if (iconURL != null) {
            ImageIcon icon = new ImageIcon(iconURL);
            Image appimage = icon.getImage();
            return appimage;
        }
        else {
            log.error("Could not find button icon with path: " + "/appicon.png");
        }
        return null;
    }

    public <T> void createDialog(String title, int width, int height, iDialogInfo info, T modifiable) {
        JPanel panel = new JPanel();   //Creating a panel that will be the parent to every component and the actual visual part
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setPreferredSize(new Dimension(width, height));

        info.create(panel, modifiable);

        int result = JOptionPane.showConfirmDialog(
                frame,
                panel,
                title,
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {
            info.action(modifiable);
        }
    }

    public <T> iDialogInfo showDialog(String title, int width, int height, iDialogInfo info, T modifiable) {
        JPanel panel = new JPanel();   //Creating a panel that will be the parent to every component and the actual visual part
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setPreferredSize(new Dimension(width, height));

        info.create(panel, modifiable);

        int result = JOptionPane.showConfirmDialog(
                frame,
                panel,
                title,
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {
            info.action(modifiable);
        }

        return info;
    }

    /**
     *
     * @param position Screen space position
     * @return World space grid coordinates of position
     */
    public Location PositionToGrid (Vector2i position) {
        return new Location(
                position.x / grid_size,
                position.y / grid_size
        );
    }

    public Vector2i GridToPosition (Location gridPosition) {
        return Renderer.scene.worldToScreenSpace(
                gridPosition.x * grid_size,
                gridPosition.y * grid_size
        );
    }

    public Vector2i PositionToGridPosition(Location position) {
        //IMPORTANT TO DIVIDE IT AND MULTIPLE IT AS INTEGER DIVISION FLOORS THE VALUE
        return Renderer.scene.worldToScreenSpace(
                position.x / grid_size * grid_size,
                position.y / grid_size * grid_size
        );
    }

    public Component getComponentAt(int x, int y) {
        return frame.findComponentAt(x, y);
    }

    public void refresh() {
        frame.setVisible(true);
        frame.getContentPane().setVisible(true);
        frame.repaint();
    }

    public void addPanel(JPanel panel) {
        container.add(panel);
    }

    public void removePanel(JPanel panel) {
        container.remove(panel);
    }

    public String getTitle() {
        return frame.getTitle();
    }

    public int getWidth() {
        return container.getWidth();
    }

    public int getHeight() {
        return container.getHeight();
    }

    public int getGridSize() {
        return grid_size;
    }

    public Container getContainer() {
        return container;
    }

    public int getWidthPercent(float percent) {
        return (int) (getWidth() * (percent/100));
    }

    public int getHeightPercent(float percent) {
        return (int) (getHeight() * (percent/100));
    }

    public void setGridSize(int size) {
        this.grid_size = size;
    }

    public boolean isGridShowing() {
        return showGrid;
    }

    public void setShowGrid(boolean showGrid) {
        this.showGrid = showGrid;
    }

    public Point getWindowScrenLocation() {
        return frame.getLocationOnScreen();
    }

    public JFrame getFrame() {
        return frame;
    }
}