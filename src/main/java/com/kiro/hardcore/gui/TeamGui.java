package com.kiro.hardcore.gui;

import com.kiro.hardcore.KiroHardcoreCore;
import com.kiro.hardcore.model.Team;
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

public class TeamGui {

    private static final int PAGE_SIZE = 36;
    private final KiroHardcoreCore plugin;

    public TeamGui(KiroHardcoreCore plugin) {
        this.plugin = plugin;
    }

    public void openTeamMain(Player viewer) {
        Team team = plugin.getTeamManager().getTeamByPlayer(viewer.getUniqueId());
        List<Team> invites = plugin.getTeamManager().getPendingInvites(viewer.getUniqueId());

        KiroMenuHolder holder = new KiroMenuHolder(KiroMenuHolder.MenuType.TEAM_MAIN);
        if (team == null) {
            Inventory inv = Bukkit.createInventory(holder, 27, TextUtil.color(TextUtil.SERVER_NAME + " &8- &eTeams"));
            holder.setInventory(inv);

            for (int i = 0; i < 27; i++) {
                inv.setItem(i, TextUtil.fillerPane());
            }

            inv.setItem(11, TextUtil.withAction(
                    TextUtil.createItem(
                            Material.ANVIL,
                            "&a&lإنشاء تيم جديد (Create Team)",
                            "&7اضغط لفتح السندان وكتابة اسم التيم",
                            "&cملاحظة: الضرر بين أعضاء التيم مفعل (Friendly Fire)"
                    ),
                    "TEAM_CREATE_ANVIL"
            ));

            inv.setItem(15, TextUtil.withAction(
                    TextUtil.createItem(
                            Material.PAPER,
                            "&e&lقبول دعوات التيم",
                            "&7الدعوات الواردة حالياً: &a" + invites.size(),
                            "&7اضغط لعرض الدعوات وقبولها"
                    ),
                    "TEAM_OPEN_INVITES"
            ));

            viewer.openInventory(inv);
            return;
        }

        Inventory inv = Bukkit.createInventory(holder, 54, TextUtil.color(TextUtil.SERVER_NAME + " &8- &eTeam: " + team.getName()));
        holder.setInventory(inv);

        for (int i = 36; i < 54; i++) {
            inv.setItem(i, TextUtil.fillerPane());
        }

        int slot = 0;
        for (UUID memberUuid : team.getMembers()) {
            if (slot >= 36) {
                break;
            }
            OfflinePlayer member = Bukkit.getOfflinePlayer(memberUuid);
            String name = member.getName() != null ? member.getName() : memberUuid.toString().substring(0, 8);
            boolean isLeader = team.isLeader(memberUuid);
            boolean online = member.isOnline();

            List<String> lore = new ArrayList<>();
            lore.add(isLeader ? "&6★ قائد التيم (Leader)" : "&7عضو في التيم");
            lore.add(online ? "&a● متصل" : "&c● غير متصل");
            lore.add("&c⚔ القتال الحر مفعل بين الأعضاء");

            inv.setItem(slot++, TextUtil.createHead(
                    memberUuid,
                    (isLeader ? "&6&l" : "&f") + name,
                    lore
            ));
        }

        if (team.isLeader(viewer.getUniqueId())) {
            inv.setItem(46, TextUtil.withAction(
                    TextUtil.createItem(
                            Material.PLAYER_HEAD,
                            "&a&lدعوة لاعب (Invite Player)",
                            "&7عرض رؤوس اللاعبين المتصلين لإرسال دعوة"
                    ),
                    "TEAM_OPEN_INVITE_PLAYERS"
            ));
        } else {
            inv.setItem(46, TextUtil.createItem(
                    Material.GRAY_DYE,
                    "&7دعوة لاعب (للقائد فقط)",
                    "&7فقط قائد التيم يستطيع إرسال الدعوات"
            ));
        }

        inv.setItem(49, TextUtil.withAction(
                TextUtil.createItem(
                        Material.PAPER,
                        "&e&lقبول دعوات التيم",
                        "&7الدعوات الواردة: &a" + invites.size()
                ),
                "TEAM_OPEN_INVITES"
        ));

        boolean isLeader = team.isLeader(viewer.getUniqueId());
        inv.setItem(52, TextUtil.withAction(
                TextUtil.createItem(
                        Material.REDSTONE_BLOCK,
                        isLeader ? "&c&lحذف التيم (Disband)" : "&c&lمغادرة التيم (Leave)",
                        isLeader ? "&7سيتم حذف التيم بالكامل" : "&7ستخرج من هذا التيم فوراً"
                ),
                "TEAM_LEAVE_OR_DISBAND"
        ));

        viewer.openInventory(inv);
    }

    public void openInvitePlayers(Player viewer, int page) {
        Team team = plugin.getTeamManager().getTeamByPlayer(viewer.getUniqueId());
        if (team == null || !team.isLeader(viewer.getUniqueId())) {
            openTeamMain(viewer);
            return;
        }

        List<Player> candidates = new ArrayList<>();
        for (Player online : Bukkit.getOnlinePlayers()) {
            if (!online.getUniqueId().equals(viewer.getUniqueId())
                    && plugin.getTeamManager().getTeamByPlayer(online.getUniqueId()) == null) {
                candidates.add(online);
            }
        }

        int maxPage = Math.max(0, (candidates.size() - 1) / PAGE_SIZE);
        int safePage = Math.max(0, Math.min(page, maxPage));

        KiroMenuHolder holder = new KiroMenuHolder(KiroMenuHolder.MenuType.TEAM_INVITE_PLAYERS, null, safePage);
        Inventory inv = Bukkit.createInventory(holder, 54, TextUtil.color(TextUtil.SERVER_NAME + " &8- &aInvite Player"));
        holder.setInventory(inv);

        int start = safePage * PAGE_SIZE;
        int end = Math.min(candidates.size(), start + PAGE_SIZE);
        for (int i = start; i < end; i++) {
            Player target = candidates.get(i);
            ItemStack head = TextUtil.createHead(
                    target.getUniqueId(),
                    "&a" + target.getName(),
                    List.of("&7اضغط لدعوته إلى تيم &e" + team.getName())
            );
            inv.setItem(i - start, TextUtil.withActionAndTarget(head, "TEAM_SEND_INVITE", target.getUniqueId().toString()));
        }

        for (int i = 36; i < 54; i++) {
            inv.setItem(i, TextUtil.fillerPane());
        }
        if (safePage > 0) {
            inv.setItem(45, TextUtil.withActionAndPage(
                    TextUtil.createItem(Material.ARROW, "&eالصفحة السابقة"),
                    "TEAM_INVITE_PAGE",
                    safePage - 1
            ));
        }
        inv.setItem(49, TextUtil.withAction(
                TextUtil.createItem(Material.ARROW, "&cرجوع لواجهة التيم"),
                "OPEN_TEAM_MAIN"
        ));
        if (safePage < maxPage) {
            inv.setItem(53, TextUtil.withActionAndPage(
                    TextUtil.createItem(Material.ARROW, "&eالصفحة التالية"),
                    "TEAM_INVITE_PAGE",
                    safePage + 1
            ));
        }

        viewer.openInventory(inv);
    }

    public void openIncomingInvites(Player viewer) {
        List<Team> invites = plugin.getTeamManager().getPendingInvites(viewer.getUniqueId());

        KiroMenuHolder holder = new KiroMenuHolder(KiroMenuHolder.MenuType.TEAM_INCOMING_INVITES);
        Inventory inv = Bukkit.createInventory(holder, 36, TextUtil.color(TextUtil.SERVER_NAME + " &8- &eTeam Invites"));
        holder.setInventory(inv);

        for (int i = 27; i < 36; i++) {
            inv.setItem(i, TextUtil.fillerPane());
        }

        if (invites.isEmpty()) {
            inv.setItem(13, TextUtil.createItem(
                    Material.BARRIER,
                    "&7لا توجد دعوات تيم حالياً",
                    "&7عندما يدعوك أحد القادة ستظهر الدعوة هنا"
            ));
        } else {
            int slot = 0;
            for (Team inviteTeam : invites) {
                if (slot >= 27) {
                    break;
                }
                OfflinePlayer leader = Bukkit.getOfflinePlayer(inviteTeam.getLeader());
                String leaderName = leader.getName() != null ? leader.getName() : "Leader";
                ItemStack item = TextUtil.createItem(
                        Material.EMERALD,
                        "&a&lدعوة من تيم: &e" + inviteTeam.getName(),
                        "&7القائد: &f" + leaderName,
                        "&7الأعضاء: &a" + inviteTeam.size(),
                        "&aاضغط بالزر الأيسر للقبول",
                        "&cاضغط بالزر الأيمن للرفض"
                );
                inv.setItem(slot++, TextUtil.withActionValue(item, "TEAM_HANDLE_INVITE", inviteTeam.getName()));
            }
        }

        inv.setItem(31, TextUtil.withAction(
                TextUtil.createItem(Material.ARROW, "&cرجوع لواجهة التيم"),
                "OPEN_TEAM_MAIN"
        ));

        viewer.openInventory(inv);
    }
}