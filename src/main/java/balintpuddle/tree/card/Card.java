package balintpuddle.tree.card;

import balintpuddle.io.gui.scenegui.BoxPanel;
import balintpuddle.io.renderer.Renderer;
import balintpuddle.scene.Entity;
import balintpuddle.tree.line.LineMode;
import balintpuddle.tree.team.Team;
import balintpuddle.math.Vector2i;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

public class Card extends Entity {
    private final int id;
    private List<Card> parents;
    private List<Card> children;
    private List<Card> partners;
    private Team team;

    private String header;
    private Duration duration;
    private boolean reign;

    private static final Logger log = LoggerFactory.getLogger(Card.class);

    public Card(Vector2i position, Team team) {
        super(position);
        this.id = TreeHandler.getCount();
        this.team = team;
        this.header = "New Card";
        this.duration = new Duration(0, 0);
        this.reign = true;
        this.parents = new ArrayList<>();
        this.children = new ArrayList<>();

        panel = new BoxPanel(
                position.x,
                position.y,
                team.getColor(),
                null,
                header,
                "0-0 " + TreeHandler.getYearFormat()
        );
        Renderer.scene.addEntity(this);
        Renderer.window.addPanel(panel);
        Renderer.window.refresh();

        log.info("Created new card at S(" + panel.getX() + "," + panel.getY() + ") W"
                + Renderer.scene.screenToWorldSpace(panel.getX(), panel.getY()) + " G"
                + Renderer.window.PositionToGrid(Renderer.scene.screenToWorldSpace(panel.getX(), panel.getY())));
    }

    public Card(Vector2i position, Team team, Vector2i size) {
        super(position);
        this.id = TreeHandler.getCount();
        this.team = team;
        this.parents = new ArrayList<>();
        this.children = new ArrayList<>();
        this.header = "New Card";
        this.duration = new Duration(0, 0);
        this.reign = true;
        this.parents = new ArrayList<>();
        this.children = new ArrayList<>();
        this.partners = new ArrayList<>();

        panel = new BoxPanel(
                position.x,
                position.y,
                team.getColor(),
                size,
                header,
                "0-0 "  + TreeHandler.getYearFormat()
        );
        Renderer.scene.addEntity(this);
        Renderer.window.addPanel(panel);
        Renderer.window.refresh();

        log.info("Created new card at S(" + panel.getX() + "," + panel.getY() + ") W"
                + Renderer.scene.screenToWorldSpace(panel.getX(), panel.getY()) + " G"
                + Renderer.window.PositionToGrid(Renderer.scene.screenToWorldSpace(panel.getX(), panel.getY())));
    }

    public Vector2i getPoint(int point) {
        switch (point) {
            case CardPoints.TOP -> {
                return  new Vector2i(position.x+getWidth()/2, position.y);
            }
            case CardPoints.CENTER ->
            {
                return new Vector2i(position.x+getWidth()/2, position.y+getHeight()/2);
            }
            case CardPoints.BOTTOM -> {
                return  new Vector2i(position.x+getWidth()/2, position.y+getHeight());
            }
            case CardPoints.LEFT -> {
                return  new Vector2i(position.x, position.y+getHeight()/2);
            }
            case CardPoints.RIGHT -> {
                return  new Vector2i(position.x+getWidth(), position.y+getHeight()/2);
            }
            default -> {
                return position;
            }
        }
    }

    @Override
    public void update() {
        for (Card child : children) {
            TreeHandler.updateCardLine(this, child, ConnectionType.CHILD);
        }
        for (Card parent : parents) {
            TreeHandler.updateCardLine(parent, this, ConnectionType.CHILD);

            if (TreeHandler.getMode() == LineMode.HIGH_CENTER) {
                for (Card sibling : getSiblings()) {
                    TreeHandler.updateCardLine(parent, sibling, ConnectionType.CHILD);
                }
            }
        }
        for (Card partner : partners) {
            TreeHandler.updateCardLine(minPriority(partner), maxPriority(partner), ConnectionType.PARTNER);
        }
        panel.setBackground(team.getColor());
    }

    @Override
    public BoxPanel getPanel() {
        return (BoxPanel) panel;
    }

    public int getId() {
        return id;
    }

    public Team getTeam() {
        return team;
    }

    public void setTeam(Team team) {
        this.team = team;
    }

    public boolean hasReign() {
        return reign;
    }

    public void setReign(boolean hasReign) {
        this.reign = hasReign;
        BoxPanel boxPanel = (BoxPanel) panel;
        boxPanel.setDurationEnabled(reign);
    }

    //The lower ID card gets priority in cases like them having "ownership" of lines shared with partners
    public Card minPriority(Card other) {
        return TreeHandler.getCard(Math.min(this.id, other.id));
    }

    public Card maxPriority(Card other) {
        return TreeHandler.getCard(Math.max(this.id, other.id));
    }

    public void addChild(Card child) {
        children.add(child);
        child.addParent(this);
        TreeHandler.drawCardLine(this, child, ConnectionType.CHILD);
        Renderer.window.getContainer().repaint();
    }

    public void addChildWith(Card with, Card child) {
        children.add(child);
        with.getChildren().add(child);
        child.addParent(this);
        child.addParent(with);
        TreeHandler.drawCardLineWith(this, with, child);
        Renderer.window.getContainer().repaint();
    }

    public void removeChild(Card child) {
        children.remove(child);
        child.parents.clear();
        TreeHandler.removeCardLine(this, child);
        Renderer.window.getContainer().repaint();
    }

    public void removeChildren() {
        final ArrayList<Card> childrenBuffer = new ArrayList<>(children);
        for (Card child : childrenBuffer) {
            removeChild(child);
        }
        children.clear();
    }

    public void addParent(Card parent) {
        parents.add(parent);
    }

    public Card getHighestChild() {
        if (!hasChildren()) return null;

        int y = children.getFirst().getPosition().y;
        Card returncard = null;
        for (Card child : children) {
            if (child.getPosition().y <= y) {
                y = child.getPosition().y;
                returncard = child;
            }
        }
        return returncard;
    }

    public void updateChildren() {
        for (Card child : children) {
            child.update();
        }
    }

    public boolean isChildOf(Card parent) {
        return parents.contains(parent);
    }

    public boolean isParentOf(Card child) {
        return children.contains(child);
    }

    public boolean isSiblingOf(Card sibling) {
        return getSiblings().contains(sibling);
    }

    public void addPartner(Card partner) {
        partners.add(partner);
        partner.getPartners().add(this);
        TreeHandler.drawCardLine(TreeHandler.getCard(Math.min(this.id, partner.getId())), TreeHandler.getCard(Math.max(this.id, partner.getId())), ConnectionType.PARTNER);
        Renderer.window.getContainer().repaint();
    }

    public void removePartner(Card partner) {
        partners.remove(partner);
        partner.getPartners().remove(this);
    }

    public List<Card> getPartners() {
        return partners;
    }

    public String getHeader() {
        return header;
    }

    public void setHeader(String header) {
        this.header = header;
        ((BoxPanel) panel).setHeader(header);
    }

    public Duration getDuration() {
        return duration;
    }

    public void setDuration(Duration duration) {
        this.duration = duration;
        BoxPanel boxPanel = (BoxPanel) panel;
        boxPanel.setDuration(duration.get());
    }

    public void setDuration(int from, int to) {
        this.duration = new Duration(from, to);
        BoxPanel boxPanel = (BoxPanel) panel;
        boxPanel.setDuration(duration.get());
    }

    public void setPosition(Vector2i position) {
        panel.setLocation(position.x, position.y);
    }

    public Vector2i getPosition() {
        return new Vector2i(panel.getX(), panel.getY());
    }

    public int getWidth() {
        return panel.getWidth();
    }

    public int getHeight() {
        return panel.getHeight();
    }

    public boolean hasParents() {
        return !parents.isEmpty();
    }

    public boolean hasChildren() {
        return !children.isEmpty();
    }

    public boolean hasPartners() {
        return !partners.isEmpty();
    }

    public List<Card> getParents() {
        return parents;
    }

    public List<Card> getChildren() {
        return children;
    }

    public List<Card> getSiblings() {
        List<Card> siblings = new ArrayList<>();
        for (Card other : getParents().getFirst().getChildren()) {
            if (other != this) {
                siblings.add(other);
            }
        }
        return siblings;
    }
}
