package balintpuddle.tree.card;

import balintpuddle.io.renderer.Renderer;
import balintpuddle.tree.line.Line;
import balintpuddle.tree.line.LineMode;
import balintpuddle.tree.line.LineType;
import balintpuddle.tree.team.Team;
import balintpuddle.math.Location;
import balintpuddle.math.Vector2i;
import balintpuddle.math.Vector4i;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class TreeHandler {
    private static List<Card> cards = new ArrayList<>();
    private static List<Line> lines = new ArrayList<>();
    private static LineMode mode = LineMode.HIGH_CENTER;
    private static String yearFormat;
    private static CardTeamAssignments teamMode;
    private static final Logger log = LoggerFactory.getLogger(TreeHandler.class);

    public static void init() {
        yearFormat = "AD";
        teamMode = CardTeamAssignments.DEFAULT;
    }

    public static void addCard(String id, Location gridPosition, Team team) {
        Card card = new Card(Renderer.window.GridToPosition(gridPosition), team);
        cards.add(card);
    }

    public static void addCard(Location gridPosition, Team team, Vector2i size) {
        Card card = new Card(Renderer.window.GridToPosition(gridPosition), team, size);
        cards.add(card);
        Renderer.window.refresh();
    }

    public static Card createCard(Location gridPosition, Team team, Vector2i size) { //Same as add card but this one returns the card
        Card card = new Card(Renderer.window.GridToPosition(gridPosition), team, size);
        cards.add(card);
        Renderer.window.refresh();
        return card;
    }

    public static Card createCardAtExact(Vector2i position, Team team, Vector2i size) { //Same as add card but this one returns the card
        Card card = new Card(position, team, size);
        cards.add(card);
        Renderer.window.refresh();
        return card;
    }

    public static void removeCard(Card card) {
        cards.remove(card);
    }

    public static List<Card> getCards() {
        return cards;
    }

    public static Card getCard(int id) {
        for (Card card : cards) {
            if (card.getId() == id) {
                return card;
            }
        }
        return null;
    }

    public static Card getCardByPanel(JPanel panel) {
        for (Card card : cards) {
            if (card.getPanel() == panel) {
                return card;
            }
        }
        return null;
    }

    public static void updateAllCards() {
        for (Card card : cards) {
            card.update();
        }
    }

    public static int getCount() {
        return cards.size();
    }

    //LINES SECTION ----------------------------------------------------------------------------------

    public static void addLine(Card from, Card to, LineType type, Vector4i positions) {
        lines.add(new Line(from, to, type, positions, Color.BLACK));
    }

    public static void drawCardLine(Card from, Card to, ConnectionType connectionType) {
        setupLine(from, to, connectionType, false);
    }

    public static void drawCardLineWith(Card from, Card with, Card to) {
        setupLineWith(from, with, to, false);
    }

    public static void updateCardLine(Card from, Card to, ConnectionType connectionType) {
        setupLine(from, to, connectionType, true);
    }

    private static void setupLine(Card from, Card to, ConnectionType connectionType, boolean update) {
        Vector2i startPoint, endPoint;
        int width, height, side = 1;

        if (connectionType == ConnectionType.CHILD) {
            //Establishing the starting point of the line
            startPoint = new Vector2i(
                    from.getPosition().x + from.getWidth()/2,
                    from.getPosition().y + from.getHeight());

            //Establishing the end point of the line
            endPoint = new Vector2i(
                    to.getPosition().x + to.getWidth() / 2,
                    to.getPosition().y);

            width = Math.abs(startPoint.x - endPoint.x);
            height = Math.abs(startPoint.y - endPoint.y);

            if (startPoint.x > endPoint.x) {
                side = -1;  //Determining whether the "to" card is to the left/right, and setting a value to compensate for that
            }

            if (update) {
                getLine(from, to, LineType.START).updatePositions(getTypePosition(LineType.START, startPoint, endPoint, width, height, side, from));
                getLine(from, to, LineType.MIDDLE).updatePositions(getTypePosition(LineType.MIDDLE, startPoint, endPoint, width, height, side, from));
                getLine(from, to, LineType.END).updatePositions(getTypePosition(LineType.END, startPoint, endPoint, width, height, side, from));
            }
            else {
                addLine(from, to, LineType.START, getTypePosition(LineType.START, startPoint, endPoint, width, height, side, from));
                addLine(from, to, LineType.MIDDLE, getTypePosition(LineType.MIDDLE, startPoint, endPoint, width, height, side, from));
                addLine(from, to, LineType.END, getTypePosition(LineType.END, startPoint, endPoint, width, height, side, from));
            }
        }
        else if (connectionType == ConnectionType.PARTNER) {
            if (from.getPosition().x > to.getPosition().x) {
                side = 0;  //Determining whether the "to" card is to the left/right, and setting a value to compensate for that
            }

            //Establishing the starting point of the line
            startPoint = new Vector2i(
                    from.getPosition().x + from.getWidth()*side,
                    from.getPosition().y + from.getHeight()/2);

            //Establishing the end point of the line
            endPoint = new Vector2i(
                    to.getPosition().x + to.getWidth()-to.getWidth()*side,
                    to.getPosition().y + to.getHeight()/2);

            width = Math.abs(startPoint.x - endPoint.x);
            height = Math.abs(startPoint.y - endPoint.y);

            if (update) {
                getLine(from, to,LineType.DIRECT).updatePositions(getTypePosition(LineType.DIRECT, startPoint, endPoint, width, height, side, from));
            }
            else {
                addLine(from, to, LineType.DIRECT, getTypePosition(LineType.DIRECT, startPoint, endPoint, width, height, side, from));
            }
        }
    }

    private static void setupLineWith(Card from, Card with, Card to, boolean update) {
        Vector2i startPoint, endPoint;
        int width, height, side = 1;

        //Get the card with the lower x position
        if (from.getPosition().x < with.getPosition().x) {
            startPoint = new Vector2i(
                    from.getPosition().x+(Math.abs(from.getPosition().x+from.getWidth()-with.getPosition().x)/2),
                    from.getPosition().y+(Math.abs(from.getPosition().y-with.getPosition().y)/2)+from.getHeight()/2);
        }
        else {
            startPoint = new Vector2i(
                    with.getPosition().x+(Math.abs(from.getPosition().x+from.getWidth()-with.getPosition().x)/2),
                    with.getPosition().y+(Math.abs(from.getPosition().y-with.getPosition().y)/2)+from.getHeight()/2);
        }

        //Establishing the end point of the line
        endPoint = new Vector2i(
                to.getPosition().x + to.getWidth() / 2,
                to.getPosition().y);

        width = Math.abs(startPoint.x - endPoint.x);
        height = Math.abs(startPoint.y - endPoint.y);

        if (startPoint.x > endPoint.x) {
            side = -1;  //Determining whether the "to" card is to the left/right, and setting a value to compensate for that
        }

        if (update) {
            getLine(from, to, LineType.START).updatePositions(getTypePosition(LineType.START, startPoint, endPoint, width, height, side, from));
            getLine(from, to, LineType.MIDDLE).updatePositions(getTypePosition(LineType.MIDDLE, startPoint, endPoint, width, height, side, from));
            getLine(from, to, LineType.END).updatePositions(getTypePosition(LineType.END, startPoint, endPoint, width, height, side, from));
        }
        else {
            addLine(from, to, LineType.START, getTypePosition(LineType.START, startPoint, endPoint, width, height, side, from));
            addLine(from, to, LineType.MIDDLE, getTypePosition(LineType.MIDDLE, startPoint, endPoint, width, height, side, from));
            addLine(from, to, LineType.END, getTypePosition(LineType.END, startPoint, endPoint, width, height, side, from));
        }
    }

    public static Vector4i getTypePosition(LineType type, Vector2i startPoint, Vector2i endPoint, int width, int height, int side, Card from) {
        switch (mode) {
            case CENTER:
                switch (type) {
                    case START ->
                    {
                        return new Vector4i(
                                startPoint.x,   startPoint.y,  //START X, START Y
                                startPoint.x, startPoint.y + height/2);  // END X, END Y
                    }
                    case MIDDLE ->
                    {
                        return new Vector4i(startPoint.x+(5*(-side+1)/2), startPoint.y + height/2, //START X, START Y
                                startPoint.x + width * side, startPoint.y + height/2); // END X, END Y
                    }
                    case END ->
                    {
                        return new Vector4i(startPoint.x + width * side, startPoint.y + height/2, //START X, START Y
                                startPoint.x + width * side, startPoint.y + height); // END X, END Y
                    }
                    case null, default ->
                    {
                        return new Vector4i();
                    }
                }
            case HIGH_CENTER:
                Card highest = from.getHighestChild();

                switch (type) {
                    case START ->
                    {
                        int difference = Math.abs(highest.getPosition().y - endPoint.y);
                        return new Vector4i(
                                startPoint.x,   startPoint.y,  //START X, START Y
                                startPoint.x, startPoint.y + height/2 - difference/2);  // END X, END Y
                    }
                    case MIDDLE ->
                    {
                        int difference = Math.abs(highest.getPosition().y - endPoint.y);
                        return new Vector4i(
                                startPoint.x+(5*(-side+1)/2), startPoint.y + height/2 - difference/2, //START X, START Y
                                startPoint.x + width * side, startPoint.y + height/2 - difference/2); // END X, END Y
                    }
                    case END ->
                    {
                        int difference = Math.abs(highest.getPosition().y - endPoint.y);
                        return new Vector4i(
                                startPoint.x + width * side, startPoint.y + height/2 - difference/2, //START X, START Y
                                startPoint.x + width * side, startPoint.y + height); // END X, END Y
                    }
                    case DIRECT ->
                    {
                        return new Vector4i(startPoint.x, startPoint.y, endPoint.x, endPoint.y);
                    }
                    case null, default ->
                    {
                        return new Vector4i();
                    }
                }
            case null, default:
                return new Vector4i();
        }
    }

    public static void removeCardLine(Card from, Card to) {
        getLine(from, to, LineType.START).destroy();
        getLine(from, to, LineType.MIDDLE).destroy();
        getLine(from, to, LineType.END).destroy();
    }

    public static void connect(Card from, Card to) {
        if (from != null && to != null) {
            if (from.getPosition().y + from.getPanel().getHeight()/2 < to.getPosition().y - to.getPanel().getHeight()/2) {
                if (!from.isParentOf(to)) {
                    log.info("Connecting from " + from.getId() + " to " + to.getId());
                    from.addChild(to);
                }
            }
            else if (from.getPosition().y == to.getPosition().y) {
                if (!from.isParentOf(to)) {
                    from.addPartner(to);
                }
            }
        }
        else {
            log.warn("Failed to connect cards from " + (from == null ? "NULL" : from.getId()) + " to " + (to == null ? "NULL" : to.getId()));
        }
    }

    public static void connectToPartners(Card partner1, Card partner2, Card to) {
        if (partner1 != null && partner2 != null && to != null) {
            if (!partner1.isParentOf(to) && !partner2.isParentOf(to)) {
                log.info("Connecting from " + partner1.getId() + " to " + to.getId());
                partner1.minPriority(partner2).addChildWith(partner1.maxPriority(partner2), to);
            }
        }
        else {
            log.warn("Failed to connect cards from " + (partner1 == null ? "NULL" : partner1.getId()) + ", " + (partner2 == null ? "NULL" : partner2.getId()) + " to " + (to == null ? "NULL" : to.getId()));
        }
    }

    public static void disconnect(Card from, Card to) {
        from.removeChild(to);
    }

    public static List<Line> getLines() {
        return lines;
    }

    public static Line getLine(Card from, Card to, LineType type) {
        for (Line line : lines) {
            if (line.from == from && line.to == to && line.type == type) {
                //System.out.println(from.getId() + " " + to.getId() + " " + type);
                return line;
            }
        }
        log.error("TreeHandler tried to get a non existent line: FROM:{} -> TO:{} TYPE:{}\n", from.getId(), to.getId(), type.toString());
        return null;
    }

    public static LineMode getMode() {
        return mode;
    }

    public static void setMode(LineMode mode) {
        TreeHandler.mode = mode;
    }

    public static String getYearFormat() {
        return yearFormat;
    }

    public static void setYearFormat(String yearFormat) {
        TreeHandler.yearFormat = yearFormat;
    }

    public static void clear() {
        cards.clear();
    }

    public static CardTeamAssignments getTeamMode() {
        return teamMode;
    }

    public static void setTeamMode(CardTeamAssignments teamMode) {
        TreeHandler.teamMode = teamMode;
    }
}
