package me.zenox.rutbe.model;

public enum Rank {
    SAVASCI("Savaşçı", 1000, 3000, 10 * 60 * 60),
    SOVALYE("Şövalye", 3000, 6000, 20 * 60 * 60),
    TERMINATOR("Terminatör", 5000, 10000, 30 * 60 * 60),
    SOUL("Soul", 100000, 50000, 100 * 60 * 60);

    private final String displayName;
    private final int requiredKills;
    private final double requiredMoney;
    private final long requiredPlaySeconds;

    Rank(String displayName, int requiredKills, double requiredMoney, long requiredPlaySeconds) {
        this.displayName = displayName;
        this.requiredKills = requiredKills;
        this.requiredMoney = requiredMoney;
        this.requiredPlaySeconds = requiredPlaySeconds;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getRequiredKills() {
        return requiredKills;
    }

    public double getRequiredMoney() {
        return requiredMoney;
    }

    public long getRequiredPlaySeconds() {
        return requiredPlaySeconds;
    }

    public Rank next() {
        Rank[] values = values();
        int idx = this.ordinal();
        if (idx + 1 < values.length) return values[idx + 1];
        return null;
    }
}
