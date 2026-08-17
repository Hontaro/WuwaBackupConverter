package hontaro.converter;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Collectors;

import com.wuwapal.WuwaPalBackup;

import tools.jackson.databind.ObjectMapper;

public class Main {

    public static void main(String[] args) throws Exception {
        var wuwaPalBackupJson = Files.readAllLines(Path.of("/src/test/resources/backup.json")).stream()
                .collect(Collectors.joining("\n"));
        var om = new ObjectMapper();
        var backup = om.readValue(wuwaPalBackupJson, WuwaPalBackup.class);
        var converter = new BackupConverter();
        var wuwaTrackerBackup = converter.convertToWuwaTracker(backup);
        System.out.println(om.writeValueAsString(wuwaTrackerBackup));
    }
}
