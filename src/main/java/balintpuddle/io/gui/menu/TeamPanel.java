package balintpuddle.io.gui.menu;

import balintpuddle.tree.team.Team;

import javax.swing.*;
import java.awt.*;

public class TeamPanel extends JPanel {
    private final Team team;

    public TeamPanel(Team team) {
        super();
        this.team = team;
        setLayout(new BoxLayout(this, BoxLayout.X_AXIS));
        setBackground(Color.getHSBColor(0f, 0f, 0.85f));
        setMinimumSize(new Dimension(400, 50));
        setPreferredSize(new Dimension(400, 50));
        setMaximumSize(new Dimension(500, 50));
    }

    public Team getTeam() {
        return team;
    }
}
