package com.wuwapal;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

public record WuwaPalPull(String q, String s, String n,
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime t, String c) {}