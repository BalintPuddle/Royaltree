package balintpuddle.io.file;

import balintpuddle.io.renderer.Window;
import balintpuddle.tree.card.TreeHandler;
import balintpuddle.tree.team.TeamHandler;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

public class ProjectSerializer {
    private static final int version = 2;
    private static ObjectMapper mapper;
    private static final String PROJECT_JSON = "project.json";
    private static final Logger log = LoggerFactory.getLogger(ProjectSerializer.class);

    public static void init() {
        mapper = new ObjectMapper();
        mapper.disable(JsonGenerator.Feature.AUTO_CLOSE_TARGET); //Stops jackson from closing the zip stream too early and always throwing a stream closed exception
    }

    public static void save(Path file) throws IOException {
        log.info("SAVING Project to file: {}", file.toString());
        Project project = new Project(version, TreeHandler.getCards(), TeamHandler.getTeams());

        //Write to TEMP application directory
        Path tempFile = AppDirectories.getTempDirectory().resolve(file.getFileName().toString());
        try (OutputStream outputStream = Files.newOutputStream(tempFile)) {
            ZipOutputStream zip = new ZipOutputStream(outputStream);

            // Create project.json inside the ZIP
            ZipEntry projectEntry = new ZipEntry(PROJECT_JSON);
            zip.putNextEntry(projectEntry);

            // Write the project as JSON
            mapper.writeValue(zip, project);

            zip.closeEntry();
            zip.finish();
            log.info("Successfully wrote project to TEMP directory");
        }
        Files.move(tempFile, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        log.info("Successfully SAVED project!");
    }

    public static Project load(Path file) throws IOException {
        log.info("LOADING project from file: {}", file.toString());
        try (InputStream inputStream = Files.newInputStream(file)) {
            ZipInputStream zip = new ZipInputStream(inputStream);

            ZipEntry entry;

            while ((entry = zip.getNextEntry()) != null) {

                if (entry.getName().equals(PROJECT_JSON)) {

                    return mapper.readValue(
                            zip,
                            Project.class
                    );
                }

                zip.closeEntry();
            }
        }

        throw new IOException("Failed to load: project.json not found");
    }

    public static int getFormatVersion() {
        return version;
    }
}
