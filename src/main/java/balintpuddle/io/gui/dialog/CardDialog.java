package balintpuddle.io.gui.dialog;

import balintpuddle.Main;
import balintpuddle.global.MutableFlags;
import balintpuddle.tree.card.Card;
import balintpuddle.tree.card.Duration;
import balintpuddle.tree.team.TeamHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.awt.*;

public class CardDialog implements iDialogInfo {
    JTextField headerfield, reignstart, reignend;
    JComboBox<String> teamcombo;
    JCheckBox reigncheckbox = new JCheckBox("Reign");
    private static final Logger log = LoggerFactory.getLogger(CardDialog.class);

    @Override
    public <T> void create(JPanel panel, T modifiable) {
        panel.setLayout(new GridLayout(2, 1));
        Card card = (Card) modifiable;
        headerfield = new JTextField(15);
        headerfield.setDocument(new TextDocument(35));
        headerfield.setText(card.getHeader());
        reigncheckbox.setBackground(Color.LIGHT_GRAY);
        reigncheckbox.setSelected(card.hasReign());
        reignstart = new JTextField(15);
        reignstart.setDocument(new NumberDocument(8));
        reignstart.setText(String.valueOf(card.getDuration().from));
        reignend = new JTextField(15);
        reignend.setDocument(new NumberDocument(8));
        reignend.setText(String.valueOf(card.getDuration().to));

        JPanel fieldsPanel = new JPanel(new GridLayout(2, 1));

        // [NAME] INPUT FIELD ----------------
        JPanel panel1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel1.add(new JLabel("Enter the name:"));
        panel1.add(headerfield);
        fieldsPanel.add(panel1);

        //TEAM BOX SELECTOR ---------------------------------------
        JPanel panel4 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel4.add(new JLabel("Team:"));
        teamcombo = new JComboBox<>(TeamHandler.getTeamNames());
        teamcombo.setSelectedItem(card.getTeam().getName());
        panel4.add(teamcombo);
        fieldsPanel.add(panel4);

        // REIGN DURATION INPUT FIELDS ------------------------------
        JPanel durationPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        durationPanel.setBackground(Color.LIGHT_GRAY);

        durationPanel.add(reigncheckbox);

        JPanel start = new JPanel();
        start.setBackground(Color.LIGHT_GRAY);
        start.add(new JLabel("Enter Start:"));
        start.add(reignstart);
        durationPanel.add(start);

        JPanel end = new JPanel();
        end.setBackground(Color.LIGHT_GRAY);
        end.add(new JLabel("Enter End:"));
        end.add(reignend);
        durationPanel.add(end);

        panel.add(fieldsPanel);
        panel.add(durationPanel);
        log.info("Opened Card Editor for Card: {}", card.getId());
    }

    @Override
    public <T> void action(T modifiable) {
        Card card = (Card) modifiable;
        String name = headerfield.getText();
        String start = reignstart.getText();
        String end = reignend.getText();

        if (!name.isEmpty() && !start.isEmpty() && !end.isEmpty()) {
            log.info("Finished editing:");
            log.info("Header: '{}' -> '{}'", card.getHeader(), name);
            log.info("Duration: '{}' -> '{}'", card.getDuration().get(), new Duration(Integer.parseInt(start), Integer.parseInt(end)).get());
            log.info("Reign: {}", card.hasReign());

            card.setHeader(name);
            card.setReign(reigncheckbox.isSelected());
            card.setDuration(new Duration(Integer.parseInt(start), Integer.parseInt(end)));
            card.setTeam(TeamHandler.get((String) teamcombo.getSelectedItem()));
            card.update();

            MutableFlags.lastUsedTeam = card.getTeam();
        }
        else {
            log.warn("Failed to edit card due to empty field(s)");
        }
    }
}
