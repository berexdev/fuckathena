package dev.rutbe.rank;

import org.bukkit.Material;

public class Rank {
    private final String id;
    private final String displayName;
    private final int requiredKills;
    private final double requiredMoney;
    private final int requiredHours;
    private final Material icon;

    public Rank(String id, String displayName, int requiredKills, double requiredMoney, int requiredHours, Material icon) {
        this.id = id;
        this.displayName = displayName;
        this.requiredKills = requiredKills;
        this.requiredMoney = requiredMoney;
        this.requiredHours = requiredHours;
        this.icon = icon;
    }

    public String getId() {
        return id;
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

    public int getRequiredHours() {
        return requiredHours;
    }

    public Material getIcon() {
        return icon;
    }
}
