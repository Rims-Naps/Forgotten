package com.ruse.donation;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.ruse.model.Item;
import com.ruse.world.entity.impl.player.Player;
import lombok.Getter;

import java.io.FileReader;
import java.lang.reflect.Type;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.Locale;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.StandardOpenOption;

public class PersonalCampaignHandler {

    private static LocalDateTime endDate = getEndDate();
    public static Map<String, List<DataSet>> monthlyRewards = Collections.emptyMap();

    // Get the current month's end date (last day of the month at 23:59)
    private static LocalDateTime getEndDate() {
        LocalDate today = LocalDate.now();
        return LocalDateTime.of(today.getYear(), today.getMonth(), today.lengthOfMonth(), 23, 59);
    }

    public static void loadMonthlyRewards() {
        String month = LocalDate.now().getMonth().name().toLowerCase(Locale.ROOT);
        Path relativePath = Paths.get("data", "donations", "rewards_" + month + ".json");
        Path workspacePath = Paths.get("azura-server", "data", "donations", "rewards_" + month + ".json");
        Path parentWorkspacePath = Paths.get("..", "data", "donations", "rewards_" + month + ".json");

        try {
            Path rewardsPath = Files.exists(relativePath) ? relativePath
                    : Files.exists(workspacePath) ? workspacePath
                    : Files.exists(parentWorkspacePath) || Files.isRegularFile(Paths.get("..", "pom.xml"))
                    ? parentWorkspacePath : relativePath;
            Files.createDirectories(rewardsPath.getParent());
            try {
                Files.write(rewardsPath, Collections.singletonList("{\"" + month + "\": []}"),
                        StandardCharsets.UTF_8, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
            } catch (FileAlreadyExistsException ignored) {
                // Preserve configured rewards.
            }
            Type type = new TypeToken<Map<String, List<DataSet>>>() {}.getType();
            try (FileReader reader = new FileReader(rewardsPath.toFile())) {
                Map<String, List<DataSet>> loadedRewards = new Gson().fromJson(reader, type);
                monthlyRewards = loadedRewards == null ? Collections.emptyMap() : loadedRewards;
                endDate = getEndDate();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static class DataSet {
        @Getter
        private int maxThreshold;
        @Getter
        private Item[] items;

        public DataSet(int maxThreshold, Item[] items) {
            this.maxThreshold = maxThreshold;
            this.items = items;
        }
    }

    // Reset the campaign data at the start of a new month
    public static void reset(Player plr) {
        LocalDate lastReset = plr.getLastCampaignResetDate();
        LocalDate now = LocalDate.now();

        if (lastReset == null || !java.time.YearMonth.from(lastReset).equals(java.time.YearMonth.from(now))) {
            loadMonthlyRewards();
            plr.claimed = new boolean[getDataSets().size()];
            plr.setDonatedThroughMonth(0);
            plr.setLastCampaignResetDate(now);
            plr.msgFancyPurp("Your Personal Rewards Campaign has reset.");
        }
    }

    public static void attemptGive(Player plr, int amount) {
        plr.setDonatedThroughMonth(plr.getDonatedThroughMonth() + amount);
        updateInterface(plr);

        // Prevents deals being given after the ending date is reached.
        if (LocalDateTime.now().isAfter(endDate)) {
            return;
        }
        checkAndUpdateClaimedArray(plr);
        for (DataSet data : getDataSets()) {
            if (plr.getDonatedThroughMonth() >= data.getMaxThreshold() && !plr.claimed[getDataSets().indexOf(data)]) {
                plr.getBank(0).add(data.getItems());
                plr.setClaimed(getDataSets().indexOf(data), true);
            }
        }
    }

    public static void updateInterface(Player plr) {
        // Initialize milestones array based on the size of the DataSet list
        List<DataSet> dataSets = getDataSets();
        Milestone[] milestones = new Milestone[dataSets.size()];

        int maxVal = 0;

        // Iterate over the data sets to populate milestones and determine max and current values
        for (int i = 0; i < dataSets.size(); i++) {
            DataSet data = dataSets.get(i);
            milestones[i] = new Milestone(data.getMaxThreshold(), data.getItems(), Milestone.MilestoneType.ITEMS);

            if (data.getMaxThreshold() > maxVal) {
                maxVal = data.getMaxThreshold();
            }
        }

        int donatedThruMonth = 0;
        if (plr.getDonatedThroughMonth() >= maxVal)
            donatedThruMonth = maxVal;
        else
            donatedThruMonth = plr.getDonatedThroughMonth();


        // Send the custom progress bar with milestones to the client
        plr.getPacketSender().sendCustomProgressBarWMilestones(28604, donatedThruMonth, milestones, maxVal);
    }

    private static List<DataSet> getDataSets() {
        String month = LocalDate.now().getMonth().name().toLowerCase(Locale.ROOT);
        List<DataSet> defaultValue = new java.util.ArrayList<>();
        return monthlyRewards == null ? defaultValue : monthlyRewards.getOrDefault(month, defaultValue);
    }

    public static void checkAndUpdateClaimedArray(Player plr) {
        List<DataSet> dataSets = getDataSets(); // Get the current list of DataSet
        int newSize = dataSets.size();

        // If the new size is larger than the existing claimed array, resize it
        if (plr.claimed.length < newSize) {
            boolean[] newClaimedArray = new boolean[newSize];

            // Copy the old values to the new array
            System.arraycopy(plr.claimed, 0, newClaimedArray, 0, plr.claimed.length);

            // Set the new array back to the player
            plr.claimed = newClaimedArray;
        }
    }
}
