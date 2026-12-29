package balintpuddle.io.gui.menu;

import javax.swing.*;
import java.awt.*;

public class ColorPicker extends JPanel {
    private Color current;
    private JPanel colorvisual;

    public ColorPicker(String title, Color defaultColor) {
        super(new FlowLayout(FlowLayout.LEFT));
        setMinimumSize(new Dimension(Integer.MAX_VALUE, 40));
        setPreferredSize(new Dimension(Integer.MAX_VALUE, 40));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        this.current = defaultColor;


        add(new JLabel(title + ":"));

        colorvisual = new JPanel();
        colorvisual.setPreferredSize(new Dimension(30, 30));
        colorvisual.setBackground(defaultColor);
        colorvisual.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        add(colorvisual);

        JButton pickcolor = new JButton("Pick Color");
        pickcolor.addActionListener(_ -> {
            JColorChooser colorchooser = new JColorChooser();
            current = JColorChooser.showDialog(null, "Pick Color", colorchooser.getColor());
            colorvisual.setBackground(current);
        });
        add(pickcolor);
    }

    public Color getColor() {
        return current;
    }

    public void setColor(Color current) {
        this.current = current;
        this.colorvisual.setBackground(current);
    }
}
