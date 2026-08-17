package com.wuwatracker;

import java.time.ZonedDateTime;
import java.util.List;

public record WuwaTrackerBackup(String siteVersion, String version, ZonedDateTime date, String playerId,
        List<WuwaTrackerPull> pulls) {}