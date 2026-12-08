package com.kiro.hardcore.gui;

import com.kiro.hardcore.KiroHardcoreCore;
import com.kiro.hardcore.manager.WorldManager;
import com.kiro.hardcore.model.DeathbanRecord;
import com.kiro.hardcore.model.Rank;
import com.kiro.hardcore.util.TextUtil;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class AdminGui {

    private static final int PAGE_SIZE = 36;
    private final KiroHardcoreCore plugin;

    public AdminGui(KiroHardcoreCore plugin) {
        this.plugin = plugin;
    }

    public void openMainMenu(Player viewer) {
        KiroMenuHolder holder = new KiroMenuHolder(KiroMenuHolder.MenuType.ADMIN_MAIN);
        Inventory inv = Bukkit.createInventory(holder, 45, TextUtil.color(TextUtil.SERVER_NAME + " &8- &4Admin Panel"));
        holder.setInventory(inv);

        for (int i = 0; i < 45; i++) {
            inv.setItem(i, TextUtil.fillerPane());
        }

        inv.setItem(11, TextUtil.withAction(
                TextUtil.createItem(
                        Material.NETHER_STAR,
                        "&6&lإدارة الرتب &7(/ranks)",
                        "&7تعيين رتب اللاعبين بالضغط على رؤوسهم",
                        "&eOWNER | ADMIN | VIP | MEMBER"
                ),
                "OPEN_RANK_PLAYERS"
        ));

        inv.setItem(13, TextUtil.withAction(
                TextUtil.createItem(
                        Material.ENDER_EYE,
                        "&b&lالتحكم بالعوالم الثلاثة &7(/worlds)",
                        "&7فتح أو إغلاق: Overworld, Nether, End",
                        "&eاضغط للتحكم بالبوابات والانتقال"
                ),
                "OPEN_WORLDS"
        ));

        inv.setItem(15, TextUtil.withAction(
                TextUtil.createItem(
                        Material.BEACON,
                        "&a&lحماية السبون &7(/spawn)",
                        "&7تحديد موقع السبون وتعديل مساحة الحماية",
                        "&7المساحة الحالية: &a" + plugin.getSpawnManager().getRadius() + " بلوك"
                ),
                "OPEN_SPAWN"
        ));

        inv.setItem(29, TextUtil.withAction(
                TextUtil.createItem(
                        Material.SKELETON_SKULL,
                        "&c&lإدارة المحظورين بالموت &7(/deathbans)",
                        "&7عرض المحظورين وفك الباند بالضغط أو البحث بالسندان",
                        "&7المحظورون حالياً: &c" + plugin.getDeathbanManager().getAllActiveBans().size()
                ),
                "OPEN_DEATHBANS"
        ));

        inv.setItem(31, TextUtil.withAction(
                TextUtil.createItem(
                        Material.SPYGLASS,
                        "&e&lتفتيش اللاعبين والانتقال",
                        "&7TP / TP Here / الحقيبة / الإندر / GameMode",
                        "&7المتصلون الآن: &a" + Bukkit.getOnlinePlayers().size()
                ),
                "OPEN_INSPECTOR_PLAYERS"
        ));

        inv.setItem(33, TextUtil.withAction(
                TextUtil.createItem(
                        Material.SHIELD,
                        "&d&lواجهة التيمات &7(/team)",
                        "&7فتح قائمة التيمات التفاعلية"
                ),
                "OPEN_TEAM_MAIN"
        ));

        viewer.openInventory(inv);
    }

    public void openWorldsControl(Player viewer) {
        KiroMenuHolder holder = new KiroMenuHolder(KiroMenuHolder.MenuType.WORLDS_CONTROL);
        Inventory inv = Bukkit.createInventory(holder, 27, TextUtil.color(TextUtil.SERVER_NAME + " &8- &bWorlds"));
        holder.setInventory(inv);

        for (int i = 0; i < 27; i++) {
            inv.setItem(i, TextUtil.fillerPane());
        }

        int[] slots = {11, 13, 15};
        for (int i = 0; i < WorldManager.MANAGED_WORLDS.size(); i++) {
            String worldName = WorldManager.MANAGED_WORLDS.get(i);
            boolean open = plugin.getWorldManager().isWorldOpen(worldName);
            Material mat = open ? Material.LIME_WOOL : Material.RED_WOOL;
            String stateText = open ? "&a&lمفتوح (OPEN)" : "&c&lمغلق (LOCKED)";
            ItemStack item = TextUtil.createItem(
                    mat,
                    plugin.getWorldManager().getWorldDisplayName(worldName),
                    "&7الحالة: " + stateText,
                    "&eاضغط للتبديل بين مفتوح ومغلق"
            );
            inv.setItem(slots[i], TextUtil.withActionValue(item, "TOGGLE_WORLD", worldName));
        }

        inv.setItem(22, TextUtil.withAction(
                TextUtil.createItem(Material.ARROW, "&cالعودة للوحة الإدارة"),
                "OPEN_ADMIN_MAIN"
        ));

        viewer.openInventory(inv);
    }

    public void openSpawnControl(Player viewer) {
        KiroMenuHolder holder = new KiroMenuHolder(KiroMenuHolder.MenuType.SPAWN_CONTROL);
        Inventory inv = Bukkit.createInventory(holder, 36, TextUtil.color(TextUtil.SERVER_NAME + " &8- &aSpawn Control"));
        holder.setInventory(inv);

        for (int i = 0; i < 36; i++) {
            inv.setItem(i, TextUtil.fillerPane());
        }

        Location spawn = plugin.getSpawnManager().getSpawnLocation();
        int radius = plugin.getSpawnManager().getRadius();

        inv.setItem(4, TextUtil.createItem(
                Material.COMPASS,
                "&a&lمعلومات السبون الحالي",
                "&7العالم: &f" + spawn.getWorld().getName(),
                String.format("&7الإحداثيات: &f%.1f, %.1f, %.1f", spawn.getX(), spawn.getY(), spawn.getZ()),
                "&7نطاق الحماية الحالي: &a&l" + radius + " بلوك"
        ));

        inv.setItem(10, TextUtil.withActionValue(
                TextUtil.createItem(Material.RED_STAINED_GLASS_PANE, "&c&l-10 بلوكات", "&7تقليص مساحة حماية السبون بمقدار 10"),
                "SPAWN_RADIUS", "-10"
        ));
        inv.setItem(11, TextUtil.withActionValue(
                TextUtil.createItem(Material.ORANGE_STAINED_GLASS_PANE, "&6&l-5 بلوكات", "&7تقليص مساحة حماية السبون بمقدار 5"),
                "SPAWN_RADIUS", "-5"
        ));

        inv.setItem(13, TextUtil.withAction(
                TextUtil.createItem(Material.BEACON, "&a&lتحديد السبون هنا (Set Spawn)", "&7يضبط نقطة السبون على موقعك الحالي ويحفظها"),
                "SPAWN_SET_HERE"
        ));

        inv.setItem(15, TextUtil.withActionValue(
                TextUtil.createItem(Material.LIME_STAINED_GLASS_PANE, "&a&l+5 بلوكات", "&7توسيع مساحة حماية السبون بمقدار 5"),
                "SPAWN_RADIUS", "5"
        ));
        inv.setItem(16, TextUtil.withActionValue(
                TextUtil.createItem(Material.GREEN_STAINED_GLASS_PANE, "&2&l+10 بلوكات", "&7توسيع مساحة حماية السبون بمقدار 10"),
                "SPAWN_RADIUS", "10"
        ));

        inv.setItem(22, TextUtil.withAction(
                TextUtil.createItem(Material.ENDER_PEARL, "&bالانتقال للسبون"),
                "SPAWN_TP"
        ));

        inv.setItem(31, TextUtil.withAction(
                TextUtil.createItem(Material.ARROW, "&cالعودة للوحة الإدارة"),
                "OPEN_ADMIN_MAIN"
        ));

        viewer.openInventory(inv);
    }

    public void openDeathbansList(Player viewer, int page) {
        List<DeathbanRecord> bans = plugin.getDeathbanManager().getAllActiveBans();
        int maxPage = Math.max(0, (bans.size() - 1) / PAGE_SIZE);
        int safePage = Math.max(0, Math.min(page, maxPage));

        KiroMenuHolder holder = new KiroMenuHolder(KiroMenuHolder.MenuType.DEATHBANS_LIST, null, safePage);
        Inventory inv = Bukkit.createInventory(holder, 54, TextUtil.color(TextUtil.SERVER_NAME + " &8- &cDeathbans"));
        holder.setInventory(inv);

        int start = safePage * PAGE_SIZE;
        int end = Math.min(bans.size(), start + PAGE_SIZE);
        for (int i = start; i < end; i++) {
            DeathbanRecord record = bans.get(i);
            ItemStack head = TextUtil.createHead(
                    record.uuid(),
                    "&c&l" + record.playerName(),
                    List.of(
                            "&7سبب الموت: &f" + record.deathCause(),
                            "&7الوقت المتبقي: &e" + TextUtil.formatDuration(record.getRemainingMillis()),
                            "&aاضغط لفك الباند فوراً"
                    )
            );
            inv.setItem(i - start, TextUtil.withActionAndTarget(head, "DEATHBAN_UNBAN", record.uuid().toString()));
        }

        for (int i = 36; i < 54; i++) {
            inv.setItem(i, TextUtil.fillerPane());
        }
        if (safePage > 0) {
            inv.setItem(45, TextUtil.withActionAndPage(
                    TextUtil.createItem(Material.ARROW, "&eالصفحة السابقة"),
                    "DEATHBAN_PAGE",
                    safePage - 1
            ));
        }

        inv.setItem(48, TextUtil.withAction(
                TextUtil.createItem(
                        Material.ANVIL,
                        "&e&lبحث بالسندان لفك الحظر",
                        "&7اضغط لفتح السندان وكتابة اسم اللاعب لفك حظره"
                ),
                "DEATHBAN_ANVIL_SEARCH"
        ));

        inv.setItem(50, TextUtil.withAction(
                TextUtil.createItem(Material.BARRIER, "&cالعودة للوحة الإدارة"),
                "OPEN_ADMIN_MAIN"
        ));

        if (safePage < maxPage) {
            inv.setItem(53, TextUtil.withActionAndPage(
                    TextUtil.createItem(Material.ARROW, "&eالصفحة التالية"),
                    "DEATHBAN_PAGE",
                    safePage + 1
            ));
        }

        viewer.openInventory(inv);
    }

    public void openInspectorPlayers(Player viewer, int page) {
        List<Player> players = new ArrayList<>(Bukkit.getOnlinePlayers());
        int maxPage = Math.max(0, (players.size() - 1) / PAGE_SIZE);
        int safePage = Math.max(0, Math.min(page, maxPage));

        KiroMenuHolder holder = new KiroMenuHolder(KiroMenuHolder.MenuType.INSPECTOR_PLAYERS, null, safePage);
        Inventory inv = Bukkit.createInventory(holder, 54, TextUtil.color(TextUtil.SERVER_NAME + " &8- &eInspector"));
        holder.setInventory(inv);

        int start = safePage * PAGE_SIZE;
        int end = Math.min(players.size(), start + PAGE_SIZE);
        for (int i = start; i < end; i++) {
            Player target = players.get(i);
            Rank rank = plugin.getRankManager().getRank(target);
            ItemStack head = TextUtil.createHead(
                    target.getUniqueId(),
                    rank.getNameColor() + target.getName(),
                    List.of(
                            "&7الرتبة: " + rank.getDisplay(),
                            "&7الوضع: &f" + target.getGameMode().name(),
                            "&7العالم: &f" + target.getWorld().getName(),
                            "&eاضغط لفتح أدوات التفتيش"
                    )
            );
            inv.setItem(i - start, TextUtil.withActionAndTarget(head, "INSPECT_TARGET", target.getUniqueId().toString()));
        }

        for (int i = 36; i < 54; i++) {
            inv.setItem(i, TextUtil.fillerPane());
        }
        if (safePage > 0) {
            inv.setItem(45, TextUtil.withActionAndPage(
                    TextUtil.createItem(Material.ARROW, "&eالصفحة السابقة"),
                    "INSPECTOR_PAGE",
                    safePage - 1
            ));
        }
        inv.setItem(49, TextUtil.withAction(
                TextUtil.createItem(Material.BARRIER, "&cالعودة للوحة الإدارة"),
                "OPEN_ADMIN_MAIN"
        ));
        if (safePage < maxPage) {
            inv.setItem(53, TextUtil.withActionAndPage(
                    TextUtil.createItem(Material.ARROW, "&eالصفحة التالية"),
                    "INSPECTOR_PAGE",
                    safePage + 1
            ));
        }

        viewer.openInventory(inv);
    }

    public void openInspectTarget(Player viewer, UUID targetUuid) {
        Player target = Bukkit.getPlayer(targetUuid);
        if (target == null || !target.isOnline()) {
            viewer.sendMessage(TextUtil.prefixed("&cاللاعب غير متصل حالياً."));
            openInspectorPlayers(viewer, 0);
            return;
        }

        KiroMenuHolder holder = new KiroMenuHolder(KiroMenuHolder.MenuType.INSPECTOR_TARGET, targetUuid, 0);
        Inventory inv = Bukkit.createInventory(holder, 36, TextUtil.color(TextUtil.SERVER_NAME + " &8- &e" + target.getName()));
        holder.setInventory(inv);

        for (int i = 0; i < 36; i++) {
            inv.setItem(i, TextUtil.fillerPane());
        }

        inv.setItem(4, TextUtil.createHead(
                target.getUniqueId(),
                "&e&l" + target.getName(),
                List.of(
                        "&7الرتبة: " + plugin.getRankManager().getRank(target).getDisplay(),
                        "&7الصحة: &c" + String.format("%.1f", target.getHealth()) + " HP",
                        "&7الوضع الحالي: &f" + target.getGameMode().name()
                )
        ));

        inv.setItem(10, TextUtil.withActionAndTarget(
                TextUtil.createItem(Material.ENDER_PEARL, "&b&lالانتقال إليه (TP)", "&7ينقلك فوراً إلى موقع اللاعب"),
                "INSPECT_TP", targetUuid.toString()
        ));

        inv.setItem(12, TextUtil.withActionAndTarget(
                TextUtil.createItem(Material.LEAD, "&a&lسحبه إليك (TP Here)", "&7يسحب اللاعب إلى موقعك الحالي"),
                "INSPECT_TP_HERE", targetUuid.toString()
        ));

        inv.setItem(14, TextUtil.withActionAndTarget(
                TextUtil.createItem(Material.CHEST, "&6&lفتح حقيبته (Inventory)", "&7تفتيش حقيبة اللاعب مباشرة"),
                "INSPECT_INVENTORY", targetUuid.toString()
        ));

        inv.setItem(16, TextUtil.withActionAndTarget(
                TextUtil.createItem(Material.ENDER_CHEST, "&5&lفتح صندوق الإندر", "&7تفتيش Ender Chest الخاص باللاعب"),
                "INSPECT_ENDERCHEST", targetUuid.toString()
        ));

        inv.setItem(20, TextUtil.withActionTargetAndValue(
                TextUtil.createItem(Material.IRON_SWORD, "&a&lوضع البقاء (Survival)"),
                "INSPECT_GAMEMODE", targetUuid.toString(), GameMode.SURVIVAL.name()
        ));

        inv.setItem(22, TextUtil.withActionTargetAndValue(
                TextUtil.createItem(Material.GLASS, "&7&lوضع المشاهد (Spectator)"),
                "INSPECT_GAMEMODE", targetUuid.toString(), GameMode.SPECTATOR.name()
        ));

        if (plugin.getRankManager().canUseCreative(viewer)) {
            inv.setItem(24, TextUtil.withActionTargetAndValue(
                    TextUtil.createItem(Material.COMMAND_BLOCK, "&6&lوضع الإبداع (Creative)", "&7متاح للأونر والـ OP فقط"),
                    "INSPECT_GAMEMODE", targetUuid.toString(), GameMode.CREATIVE.name()
            ));
        } else {
            inv.setItem(24, TextUtil.createItem(
                    Material.BARRIER,
                    "&c&lالإبداع مقفل (Locked)",
                    "&7Creative حصري لرتبة OWNER أو الـ OP فقط"
            ));
        }

        inv.setItem(31, TextUtil.withAction(
                TextUtil.createItem(Material.ARROW, "&cرجوع لقائمة التفتيش"),
                "OPEN_INSPECTOR_PLAYERS"
        ));

        viewer.openInventory(inv);
    }
}