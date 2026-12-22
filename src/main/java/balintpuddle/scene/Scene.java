package balintpuddle.scene;

import balintpuddle.io.gui.GuiHandler;
import balintpuddle.io.renderer.Window;
import balintpuddle.io.Camera;
import balintpuddle.io.renderer.Renderer;
import balintpuddle.math.Location;
import balintpuddle.math.Vector2i;

import java.util.ArrayList;
import java.util.List;

public class Scene {
    public List<Entity> entities;
    private Window window;

    public Scene(Window window) {
        this.window = window;
        entities = new ArrayList<>();
        Renderer.window.getContainer().removeAll();
        Renderer.window.refresh();
        GuiHandler.init();
    }

    public void addEntity(Entity entity) {
        entities.add(entity);
    }

    public void transformAll(int dx, int dy) {
        for (Entity entity : entities) {
            entity.transform(dx, dy);
        }
        Camera.moveRelative(dx, dy);
        Renderer.window.getContainer().repaint();
    }

    public Location screenToWorldSpace(Vector2i space) {
        return new Location(space.x + Camera.x, space.y + Camera.y);
    }

    public Location screenToWorldSpace(int x, int y) {
        return new Location(x + Camera.x, y + Camera.y);
    }

    public Vector2i worldToScreenSpace(Vector2i space) {
        return new Vector2i(space.x - Camera.x, space.y - Camera.y);
    }

    public Vector2i worldToScreenSpace(int x, int y) {
        return new Vector2i(x - Camera.x, y - Camera.y);
    }
}
