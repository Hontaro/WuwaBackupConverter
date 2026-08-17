package com.wuwapal;

import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

public record WuwaPalBackup(String version, String active,
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy hh:mm a", locale = "en") LocalDateTime date,
        List<WuwaPalBanner> banners) {}
