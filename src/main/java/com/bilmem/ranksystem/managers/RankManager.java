package com.bilmem.ranksystem.managers;

import com.bilmem.ranksystem.models.Rank;
import org.bukkit.Material;

import java.util.*;

public class RankManager {
    
    private final Map<String, Rank> ranks;
    private final List<Rank> rankList;
    
    public RankManager() {
        this.ranks = new HashMap<>();
        this.rankList = new ArrayList<>();
        initializeRanks();
    }
    
    private void initializeRanks() {
        // Savaşçı rütbesi
        Rank savasci = new Rank(
            "savasci",
            "§6⚔ §eSavaşçı",
            Material.IRON_SWORD,
            1000,
            3000,
            10,
            Arrays.asList(
                "§7İlk rütbe seviyesi",
                "§7Güçlü bir savaşçı olmaya",
                "§7başladığınızı gösterir.",
                "",
                "§eGereksinimler:",
                "§7• 1000 öldürme",
                "§7• 3000 para",
                "§7• 10 saat oyun süresi"
            ),
            1
        );
        
        // Şövalye rütbesi
        Rank sovaly = new Rank(
            "sovaly",
            "§b⚔ §3Şövalye",
            Material.DIAMOND_SWORD,
            3000,
            6000,
            20,
            Arrays.asList(
                "§7Onurlu bir şövalye",
                "§7olduğunuzu gösterir.",
                "§7Daha güçlü silahlar",
                "§7kullanabilirsiniz.",
                "",
                "§eGereksinimler:",
                "§7• 3000 öldürme",
                "§7• 6000 para",
                "§7• 20 saat oyun süresi"
            ),
            2
        );
        
        // Terminatör rütbesi
        Rank terminator = new Rank(
            "terminator",
            "§c⚔ §4Terminatör",
            Material.NETHERITE_SWORD,
            5000,
            10000,
            30,
            Arrays.asList(
                "§7Korkunç bir terminatör",
                "§7olduğunuzu gösterir.",
                "§7Düşmanlarınız sizi",
                "§7gördüklerinde kaçarlar.",
                "",
                "§eGereksinimler:",
                "§7• 5000 öldürme",
                "§7• 10000 para",
                "§7• 30 saat oyun süresi"
            ),
            3
        );
        
        // Soul rütbesi
        Rank soul = new Rank(
            "soul",
            "§d⚔ §5Soul",
            Material.ENCHANTED_BOOK,
            100000,
            50000,
            100,
            Arrays.asList(
                "§7Efsanevi Soul rütbesi!",
                "§7Artık ruhsal güçlere",
                "§7sahipsiniz. Bu rütbe",
                "§7çok az kişiye nasip olur.",
                "",
                "§eGereksinimler:",
                "§7• 100000 öldürme",
                "§7• 50000 para",
                "§7• 100 saat oyun süresi"
            ),
            4
        );
        
        // Rütbeleri kaydet
        addRank(savasci);
        addRank(sovaly);
        addRank(terminator);
        addRank(soul);
    }
    
    public void addRank(Rank rank) {
        ranks.put(rank.getName(), rank);
        rankList.add(rank);
        rankList.sort(Comparator.comparingInt(Rank::getPriority));
    }
    
    public Rank getRank(String name) {
        return ranks.get(name.toLowerCase());
    }
    
    public List<Rank> getAllRanks() {
        return new ArrayList<>(rankList);
    }
    
    public Rank getNextRank(Rank currentRank) {
        int currentIndex = rankList.indexOf(currentRank);
        if (currentIndex >= 0 && currentIndex < rankList.size() - 1) {
            return rankList.get(currentIndex + 1);
        }
        return null;
    }
    
    public Rank getHighestUnlockedRank(int kills, int money, int playtime) {
        Rank highest = null;
        for (Rank rank : rankList) {
            if (rank.canUnlock(kills, money, playtime)) {
                highest = rank;
            } else {
                break;
            }
        }
        return highest;
    }
}