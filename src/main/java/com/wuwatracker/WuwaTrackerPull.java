package com.wuwatracker;

import java.time.OffsetDateTime;

public class WuwaTrackerPull {
    private Integer cardPoolType;
    private Integer qualityLevel;
    private String name;
    private OffsetDateTime time;
    private boolean isSorted;
    private Integer group;

    public WuwaTrackerPull(Integer cardPoolType, Integer qualityLevel, String name, OffsetDateTime time,
            boolean isSorted, Integer group) {
        super();
        this.cardPoolType = cardPoolType;
        this.qualityLevel = qualityLevel;
        this.name = name;
        this.time = time;
        this.isSorted = isSorted;
        this.group = group;
    }

    public Integer getCardPoolType() {
        return cardPoolType;
    }

    public void setCardPoolType(Integer cardPoolType) {
        this.cardPoolType = cardPoolType;
    }

    public Integer getQualityLevel() {
        return qualityLevel;
    }

    public void setQualityLevel(Integer qualityLevel) {
        this.qualityLevel = qualityLevel;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public OffsetDateTime getTime() {
        return time;
    }

    public void setTime(OffsetDateTime time) {
        this.time = time;
    }

    public boolean isSorted() {
        return isSorted;
    }

    public void setSorted(boolean isSorted) {
        this.isSorted = isSorted;
    }

    public Integer getGroup() {
        return group;
    }

    public void setGroup(Integer group) {
        this.group = group;
    }
}
