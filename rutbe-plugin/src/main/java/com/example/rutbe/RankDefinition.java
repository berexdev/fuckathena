package com.example.rutbe;

public final class RankDefinition {
    private final Rank rank;
    private final String displayName;
    private final int requiredKills;
    private final double requiredMoney;
    private final long requiredHours;

    public RankDefinition(Rank rank, String displayName, int requiredKills, double requiredMoney, long requiredHours) {
        this.rank = rank;
        this.displayName = displayName;
        this.requiredKills = requiredKills;
        this.requiredMoney = requiredMoney;
        this.requiredHours = requiredHours;
    }

    public Rank getRank() { return rank; }
    public String getDisplayName() { return displayName; }
    public int getRequiredKills() { return requiredKills; }
    public double getRequiredMoney() { return requiredMoney; }
    public long getRequiredHours() { return requiredHours; }
}
