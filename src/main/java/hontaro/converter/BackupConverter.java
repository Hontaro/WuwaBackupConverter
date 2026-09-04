package hontaro.converter;

import java.io.IOException;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import com.wuwapal.WuwaPalBackup;
import com.wuwapal.WuwaPalBanner;
import com.wuwatracker.WuwaTrackerBackup;
import com.wuwatracker.WuwaTrackerPull;

public class BackupConverter {

    private static final Map<String, Integer> bannerMapper = Map.of(
            "featured_resonator", 1, 
            "featured_weapon", 2,
            "standard_resonator", 3, 
            "standard_weapon", 4,
            "beginner", 5,
            "beginner_choice", 6,
            "cp_collab_resonator", 10,
            "cp_collab_weapon", 11);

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
                wuwaPalBackup.date().atZone(ZoneId.of(ServerTimeZone.EUROPE.getTimeZone())),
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
}
