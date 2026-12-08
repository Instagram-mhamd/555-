package com.kiro.hardcore.gui;

import com.kiro.hardcore.KiroHardcoreCore;
import com.kiro.hardcore.model.Rank;
import com.kiro.hardcore.util.TextUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class RankGui {

    private static final int PAGE_SIZE = 36;
    private final KiroHardcoreCore plugin;

    public RankGui(KiroHardcoreCore plugin) {
        this.plugin = plugin;
    }

    public void openPlayersList(Player viewer, int page) {
        List<Player> players = new ArrayList<>(Bukkit.getOnlinePlayers());
        int maxPage = Math.max(0, (players.size() - 1) / PAGE_SIZE);
        int safePage = Math.max(0, Math.min(page, maxPage));

        KiroMenuHolder holder = new KiroMenuHolder(KiroMenuHolder.MenuType.RANK_PLAYERS, null, safePage);
        Inventory inv = Bukkit.createInventory(holder, 54, TextUtil.color(TextUtil.SERVER_NAME + " &8- &6Ranks"));
        holder.setInventory(inv);

        int start = safePage * PAGE_SIZE;
        int end = Math.min(players.size(), start + PAGE_SIZE);
        for (int i = start; i < end; i++) {
            Player target = players.get(i);
            Rank current = plugin.getRankManager().getRank(target);
            ItemStack head = TextUtil.createHead(
                    target.getUniqueId(),
                    current.getNameColor() + target.getName(),
                    List.of(
                            "&7الرتبة الحالية: " + current.getDisplay(),
                            "&eاضغط لتعديل رتبة اللاعب"
                    )
            );
            inv.setItem(i - start, TextUtil.withActionAndTarget(head, "RANK_SELECT_PLAYER", target.getUniqueId().toString()));
        }

        fillBottomBar(inv, safePage, maxPage, "RANK_PAGE", "OPEN_ADMIN_MAIN");
        viewer.openInventory(inv);
    }

    public void openAssignRank(Player viewer, UUID targetUuid) {
        OfflinePlayer target = Bukkit.getOfflinePlayer(targetUuid);
        String targetName = target.getName() != null ? target.getName() : targetUuid.toString().substring(0, 8);
        Rank current = plugin.getRankManager().getRank(targetUuid);

        KiroMenuHolder holder = new KiroMenuHolder(KiroMenuHolder.MenuType.RANK_ASSIGN, targetUuid, 0);
        Inventory inv = Bukkit.createInventory(holder, 27, TextUtil.color(TextUtil.SERVER_NAME + " &8- &e" + targetName));
        holder.setInventory(inv);

        for (int i = 0; i < 27; i++) {
            inv.setItem(i, TextUtil.fillerPane());
        }

        inv.setItem(4, TextUtil.createHead(
                targetUuid,
                "&f" + targetName,
                List.of("&7الرتبة الحالية: " + current.getDisplay())
        ));

        int[] slots = {10, 12, 14, 16};
        Rank[] rankOrder = {Rank.OWNER, Rank.ADMIN, Rank.VIP, Rank.MEMBER};
        for (int i = 0; i < rankOrder.length; i++) {
            Rank rank = rankOrder[i];
            boolean selected = (current == rank);
            List<String> lore = new ArrayList<>();
            lore.add("&7المعاينة: " + rank.getDisplay());
            if (rank == Rank.OWNER && !plugin.getRankManager().canUseCreative(viewer)) {
                lore.add("&cتعيين OWNER محصور على الأونر أو الـ OP فقط");
            } else if (selected) {
                lore.add("&a✔ هذه هي الرتبة الحالية");
            } else {
                lore.add("&eاضغط لتعيين هذه الرتبة");
            }
            ItemStack item = TextUtil.createItem(rank.getIcon(), rank.getDisplay(), lore);
            inv.setItem(slots[i], TextUtil.withActionTargetAndValue(item, "RANK_SET", targetUuid.toString(), rank.name()));
        }

        inv.setItem(22, TextUtil.withAction(
                TextUtil.createItem(Material.ARROW, "&cرجوع لقائمة اللاعبين"),
                "OPEN_RANK_PLAYERS"
        ));

        viewer.openInventory(inv);
    }

    private void fillBottomBar(Inventory inv, int page, int maxPage, String pageAction, String backAction) {
        for (int i = 36; i < 54; i++) {
            inv.setItem(i, TextUtil.fillerPane());
        }
        if (page > 0) {
            inv.setItem(45, TextUtil.withActionAndPage(
                    TextUtil.createItem(Material.ARROW, "&eالصفحة السابقة"),
                    pageAction,
                    page - 1
            ));
        }
        inv.setItem(49, TextUtil.withAction(
                TextUtil.createItem(Material.BARRIER, "&cالعودة للوحة الإدارة"),
                backAction
        ));
        if (page < maxPage) {
            inv.setItem(53, TextUtil.withActionAndPage(
                    TextUtil.createItem(Material.ARROW, "&eالصفحة التالية"),
                    pageAction,
                    page + 1
            ));
        }
    }
}