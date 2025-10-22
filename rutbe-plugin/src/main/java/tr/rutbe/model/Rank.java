package tr.rutbe.model;

public enum Rank {
    SAVASCI("Savaşçı", 1000, 3000, 10),
    SOVALYE("Şövalye", 3000, 6000, 20),
    TERMINATOR("Terminatör", 5000, 10000, 30),
    SOUL("Soul", 100000, 50000, 100);

    private final String displayName;
    private final int requiredKills;
    private final double requiredMoney;
    private final int requiredHours;

    Rank(String displayName, int requiredKills, double requiredMoney, int requiredHours) {
        this.displayName = displayName;
        this.requiredKills = requiredKills;
        this.requiredMoney = requiredMoney;
        this.requiredHours = requiredHours;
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
}
