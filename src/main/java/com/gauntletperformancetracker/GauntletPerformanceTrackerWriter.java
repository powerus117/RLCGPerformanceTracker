package com.gauntletperformancetracker;

import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.client.util.Filepath;

import javax.inject.Inject;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

@Slf4j
public class GauntletPerformanceTrackerWriter {

    @Inject
    private Client client;
    @Setter
    private String username;
    @Setter
    private Filepath dataDir;

    @Inject
    private GauntletPerformanceTrackerConfig config;

    @Inject
    private JsonUtils jsonUtils;

    @Inject
    public GauntletPerformanceTrackerWriter() {

    }

    private static final String FILE_PREFIX = "gauntletTracker";

    private Filepath getDataFilePath(String fileName) throws IOException {
        Filepath directory = dataDir.joinSegment(username);
        directory.createDirectories();
        return directory.joinSegment(fileName);
    }

    public Filepath getTrackerFilePath() throws IOException {
        username = client.getLocalPlayer().getName();
        Date currentDate = new Date();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd-HH-mm");
        String formattedDate = dateFormat.format(currentDate);
        String fileName = FILE_PREFIX + "-" + username + "-" + formattedDate + ".json";
        return getDataFilePath(fileName);
    }

    public void writePerformanceToFile(PerformanceStatistics performanceStatistics) {
        if (!config.saveResultsToFile())
            return;

        if (dataDir == null) {
            log.error("Unable to write JSON file, plugin data directory unavailable");
            return;
        }

        Filepath trackerFile;
        try {
            trackerFile = getTrackerFilePath();
        } catch (IOException e) {
            log.error("Unable to create directory for JSON file", e);
            return;
        }

        jsonUtils.writeJsonFile(trackerFile, performanceStatistics, new PerformanceTrackerSerializer());

    }
}
