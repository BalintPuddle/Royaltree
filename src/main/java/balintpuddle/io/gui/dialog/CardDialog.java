package balintpuddle.io.gui.dialog;

import balintpuddle.global.MutableFlags;
import balintpuddle.tree.card.Card;
import balintpuddle.tree.card.Duration;
import balintpuddle.tree.team.TeamHandler;

import javax.swing.*;
import java.awt.*;

public class CardDialog implements iDialogInfo {
    JTextField headerfield, reignstart, reignend;
    JComboBox<String> teamcombo;

    @Override
    public <T> void create(JPanel panel, T modifiable) {
        panel.setLayout(new GridLayout(5, 1));
        Card card = (Card) modifiable;
        headerfield = new JTextField(15);
        headerfield.setDocument(new TextDocument(35));
        headerfield.setText(card.getHeader());
        reignstart = new JTextField(15);
        reignstart.setDocument(new NumberDocument(8));
        reignstart.setText(String.valueOf(card.getDuration().from));
        reignend = new JTextField(15);
        reignend.setDocument(new NumberDocument(8));
        reignend.setText(String.valueOf(card.getDuration().to));

        // [NAME] INPUT FIELD ----------------
        JPanel panel1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel1.add(new JLabel("Enter the name:"));
        panel1.add(headerfield);

        // REIGN DURATION INPUT FIELDS ------------------------------
        JPanel panel2 = new JPanel();
        panel2.setBackground(Color.LIGHT_GRAY);
        panel2.add(new JLabel("Enter Start:"));
        panel2.add(reignstart);

        JPanel panel3 = new JPanel();
        panel3.setBackground(Color.LIGHT_GRAY);
        panel3.add(new JLabel("Enter End:"));
        panel3.add(reignend);

        //TEAM BOX SELECTOR ---------------------------------------
        JPanel panel4 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel4.add(new JLabel("Team:"));
        teamcombo = new JComboBox<>(TeamHandler.getTeamNames());
        teamcombo.setSelectedItem(card.getTeam().getName());
        panel4.add(teamcombo);

        panel.add(panel1);
        panel.add(panel4);
        panel.add(new JLabel("Reign:"));
        panel.add(panel2);
        panel.add(panel3);
    }

    @Override
    public <T> void action(T modifiable) {
        Card card = (Card) modifiable;
        String name = headerfield.getText();
        String start = reignstart.getText();
        String end = reignend.getText();
        if (!name.isEmpty()) {
            card.setHeader(name);
            card.setDuration(new Duration(Integer.parseInt(start), Integer.parseInt(end)));
            card.setTeam(TeamHandler.get((String) teamcombo.getSelectedItem()));
            card.update();

            MutableFlags.lastUsedTeam = card.getTeam();
        }
    }
}
