package balintpuddle;


import balintpuddle.global.ImmutableFlags;
import balintpuddle.io.file.AppDirectories;
import balintpuddle.io.file.ProjectSerializer;
import balintpuddle.io.gui.dialog.SettingsDialog;
import balintpuddle.io.renderer.Renderer;
import balintpuddle.time.Tick;
import balintpuddle.tree.card.TreeHandler;
import balintpuddle.tree.team.TeamHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Main {
    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        log.info("STARTING initialization");
        init();
        log.info("Successfully FINISHED initialization!");
        log.info("Running version: " + ImmutableFlags.VERSION);
        log.info("Screen Resolution: " + (int) Renderer.window.getScrenResolution().getWidth() + "x" + (int) Renderer.window.getScrenResolution().getHeight());
        log.info("Window Resolution: " + Renderer.window.getFrame().getWidth() + "x" + Renderer.window.getFrame().getHeight());
    }

    public static void init() {
        Renderer.render();
        log.info("Renderer initialized!");
        TeamHandler.init();
        log.info("TeamHandler initialized!");
        TreeHandler.init();
        log.info("TreeHandler initialized!");
        ProjectSerializer.init();
        log.info("ProjectSerializer initialized!");
        Tick.start();
        log.info("Tick started!");
        AppDirectories.init();
    }
}