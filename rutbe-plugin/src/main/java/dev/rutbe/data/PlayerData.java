package dev.rutbe.data;

import java.util.UUID;

public class PlayerData {
    private final UUID uuid;
    private String lastKnownName;
    private int kills;
    private long playtimeMillis;
    private String currentRankId; // e.g. SAVASCI / SOVALYE / ... ; null or empty means no rank yet

    public PlayerData(UUID uuid) {
        this.uuid = uuid;
    }

    public UUID getUuid() {
        return uuid;
    }

    public String getLastKnownName() {
        return lastKnownName;
    }

    public void setLastKnownName(String lastKnownName) {
        this.lastKnownName = lastKnownName;
    }

    public int getKills() {
        return kills;
    }

    public void addKill() {
        this.kills += 1;
    }

    public void setKills(int kills) {
        this.kills = kills;
    }

    public long getPlaytimeMillis() {
        return playtimeMillis;
    }

    public void addPlaytimeMillis(long delta) {
        if (delta > 0) {
            this.playtimeMillis += delta;
        }
    }

    public void setPlaytimeMillis(long playtimeMillis) {
        this.playtimeMillis = playtimeMillis;
    }

    public String getCurrentRankId() {
        return currentRankId;
    }

    public void setCurrentRankId(String currentRankId) {
        this.currentRankId = currentRankId;
    }
}
