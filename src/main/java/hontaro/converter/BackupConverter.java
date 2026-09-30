package hontaro.converter;

import java.io.IOException;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.wuwapal.WuwaPalBackup;
import com.wuwapal.WuwaPalBanner;
import com.wuwatracker.WuwaTrackerBackup;
import com.wuwatracker.WuwaTrackerPull;

public class BackupConverter {

    private static final Map<String, Integer> bannerMapper = initializeBannerMapper();

    private static enum ServerTimeZone {
        EUROPE("UTC+1"),
        AMERICAS("UTC-5"),
        ASIA("UTC+8");

        private String timeZone;

        private ServerTimeZone(String timeZone) {
            this.timeZone = timeZone;
        }

        public String getTimeZone() {
            return timeZone;
        }

    }

    /**
     * Convert a WuwaPal backup to a WuwaTracker backup.
     */
    public WuwaTrackerBackup convertToWuwaTracker(WuwaPalBackup wuwaPalBackup) throws IOException {
        return new WuwaTrackerBackup("v4.8.19", "0.0.2",
                wuwaPalBackup.date().atZone(ZoneId.of(getTimezoneFromUID(wuwaPalBackup.active()).getTimeZone())),
                wuwaPalBackup.active(), parseWuwaPalBanners(wuwaPalBackup.banners()));
    }

    /**
     * Convert all WuwaPal pulls to a Wuwa Tracker-compatible list.
     * 
     * @param wuwaPalBanners
     * @return
     */
    private List<WuwaTrackerPull> parseWuwaPalBanners(List<WuwaPalBanner> wuwaPalBanners) {

        var wuwaTrackerPulls = wuwaPalBanners.stream().flatMap(banner -> {
            var cardPoolType = bannerMapper.get(banner.name());
            return banner.items().stream()
                    .map(wuwaPalPull -> new WuwaTrackerPull(cardPoolType, Integer.valueOf(wuwaPalPull.q()),
                            wuwaPalPull.n(), wuwaPalPull.t().atOffset(ZoneOffset.ofHours(1)), true, -1));
        }).toList();

        setGroup(wuwaTrackerPulls);
        return wuwaTrackerPulls.reversed().stream().sorted(Comparator.comparing(WuwaTrackerPull::getCardPoolType))
                .toList();
    }

    /**
     * Set the group for 10-pulls by checking the timestamp. The group count
     * resets after 10 in case multiple 10-pulls happened in the same second
     * (functionally impossible).
     */
    private void setGroup(List<WuwaTrackerPull> pulls) {
        WuwaTrackerPull previous = null;
        int counter = 1;
        for (int n = 0; n < pulls.size(); n++) {
            WuwaTrackerPull current = pulls.get(n);
            if (previous != null && previous.getTime().equals(current.getTime())) {
                counter = (counter % 10) + 1;
            } else {
                counter = 1;
            }
            current.setGroup(counter);
            previous = current;
        }
    }

    private ServerTimeZone getTimezoneFromUID(String uid) {

        return switch (uid.charAt(0)) {
        case '5' -> ServerTimeZone.AMERICAS;
        case '6' -> ServerTimeZone.EUROPE;
        case '7', '8', '9' -> ServerTimeZone.ASIA;
        default -> ServerTimeZone.ASIA;
        };
    }

    private static Map<String, Integer> initializeBannerMapper() {
        var map = new HashMap<String, Integer>();
        map.put("featured_resonator", 1);
        map.put("featured_weapon", 2);
        map.put("standard_resonator", 3);
        map.put("standard_weapon", 4);
        map.put("beginner", 5);
        map.put("beginner_choice", 6);
        map.put("selector_ticket", 7);
        map.put("new_voyage_resonator", 8);
        map.put("new_voyage_weapon", 9);
        map.put("cp_collab_resonator", 10);
        map.put("cp_collab_weapon", 11);
        map.put("reverb_resonator", 12);
        map.put("reverb_weapon", 13);
        return map;
    }
}
