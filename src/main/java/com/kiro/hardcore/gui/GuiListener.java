package com.kiro.hardcore.gui;

import com.kiro.hardcore.KiroHardcoreCore;
import com.kiro.hardcore.model.Rank;
import com.kiro.hardcore.model.Team;
import com.kiro.hardcore.util.TextUtil;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.ItemStack;

import java.util.UUID;

public class GuiListener implements Listener {

    private final KiroHardcoreCore plugin;

    public GuiListener(KiroHardcoreCore plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onInventoryDrag(InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof KiroMenuHolder) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getView().getTopInventory().getHolder() instanceof KiroMenuHolder)) {
            return;
        }
        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || !clicked.hasItemMeta()) {
            return;
        }

        String action = TextUtil.getStringTag(clicked, TextUtil.KEY_ACTION);
        if (action == null) {
            return;
        }

        player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.5f, 1.2f);

        switch (action) {
            case "OPEN_ADMIN_MAIN" -> {
                if (requireStaff(player)) plugin.getAdminGui().openMainMenu(player);
            }
            case "OPEN_RANK_PLAYERS" -> {
                if (requireStaff(player)) plugin.getRankGui().openPlayersList(player, 0);
            }
            case "RANK_PAGE" -> {
                if (requireStaff(player)) {
                    Integer page = TextUtil.getIntTag(clicked, TextUtil.KEY_PAGE);
                    plugin.getRankGui().openPlayersList(player, page != null ? page : 0);
                }
            }
            case "RANK_SELECT_PLAYER" -> {
                if (requireStaff(player)) {
                    UUID targetUuid = parseUuid(TextUtil.getStringTag(clicked, TextUtil.KEY_TARGET));
                    if (targetUuid != null) {
                        plugin.getRankGui().openAssignRank(player, targetUuid);
                    }
                }
            }
            case "RANK_SET" -> {
                if (requireStaff(player)) {
                    handleRankSet(player, clicked);
                }
            }
            case "OPEN_WORLDS" -> {
                if (requireStaff(player)) plugin.getAdminGui().openWorldsControl(player);
            }
            case "TOGGLE_WORLD" -> {
                if (requireStaff(player)) {
                    String worldName = TextUtil.getStringTag(clicked, TextUtil.KEY_VALUE);
                    if (worldName != null) {
                        boolean open = plugin.getWorldManager().toggleWorld(worldName);
                        player.sendMessage(TextUtil.prefixed(
                                plugin.getWorldManager().getWorldDisplayName(worldName) +
                                (open ? " &aأصبح مفتوحاً الآن." : " &cتم إغلاقه الآن.")
                        ));
                        plugin.getAdminGui().openWorldsControl(player);
                    }
                }
            }
            case "OPEN_SPAWN" -> {
                if (requireStaff(player)) plugin.getAdminGui().openSpawnControl(player);
            }
            case "SPAWN_SET_HERE" -> {
                if (requireStaff(player)) {
                    plugin.getSpawnManager().setSpawnLocation(player.getLocation());
                    player.sendMessage(TextUtil.prefixed("&aتم تحديد موقع السبون وحفظه بنجاح!"));
                    plugin.getAdminGui().openSpawnControl(player);
                }
            }
            case "SPAWN_RADIUS" -> {
                if (requireStaff(player)) {
                    String deltaStr = TextUtil.getStringTag(clicked, TextUtil.KEY_VALUE);
                    if (deltaStr != null) {
                        int delta = Integer.parseInt(deltaStr);
                        plugin.getSpawnManager().adjustRadius(delta);
                        player.sendMessage(TextUtil.prefixed("&aمساحة حماية السبون الحالية: &f" + plugin.getSpawnManager().getRadius() + " بلوك"));
                        plugin.getAdminGui().openSpawnControl(player);
                    }
                }
            }
            case "SPAWN_TP" -> {
                if (requireStaff(player)) {
                    player.closeInventory();
                    player.teleport(plugin.getSpawnManager().getSpawnLocation());
                    player.sendMessage(TextUtil.prefixed("&aتم نقلك إلى السبون."));
                }
            }
            case "OPEN_DEATHBANS" -> {
                if (requireStaff(player)) plugin.getAdminGui().openDeathbansList(player, 0);
            }
            case "DEATHBAN_PAGE" -> {
                if (requireStaff(player)) {
                    Integer page = TextUtil.getIntTag(clicked, TextUtil.KEY_PAGE);
                    plugin.getAdminGui().openDeathbansList(player, page != null ? page : 0);
                }
            }
            case "DEATHBAN_UNBAN" -> {
                if (requireStaff(player)) {
                    UUID targetUuid = parseUuid(TextUtil.getStringTag(clicked, TextUtil.KEY_TARGET));
                    if (targetUuid != null && plugin.getDeathbanManager().unban(targetUuid)) {
                        player.sendMessage(TextUtil.prefixed("&aتم فك حظر الموت عن اللاعب بنجاح."));
                    }
                    plugin.getAdminGui().openDeathbansList(player, 0);
                }
            }
            case "DEATHBAN_ANVIL_SEARCH" -> {
                if (requireStaff(player)) {
                    plugin.getAnvilInputManager().openAnvilInput(
                            player,
                            "Unban Player Name",
                            "اكتب اسم اللاعب",
                            input -> {
                                if (input.isBlank()) {
                                    player.sendMessage(TextUtil.prefixed("&cلم يتم إدخال اسم لاعب."));
                                    return;
                                }
                                boolean success = plugin.getDeathbanManager().unbanByName(input);
                                if (success) {
                                    player.sendMessage(TextUtil.prefixed("&aتم فك حظر الموت عن &f" + input + " &aبنجاح!"));
                                } else {
                                    player.sendMessage(TextUtil.prefixed("&cاللاعب &f" + input + " &cغير محظور بالموت حالياً."));
                                }
                                plugin.getAdminGui().openDeathbansList(player, 0);
                            }
                    );
                }
            }
            case "OPEN_INSPECTOR_PLAYERS" -> {
                if (requireStaff(player)) plugin.getAdminGui().openInspectorPlayers(player, 0);
            }
            case "INSPECTOR_PAGE" -> {
                if (requireStaff(player)) {
                    Integer page = TextUtil.getIntTag(clicked, TextUtil.KEY_PAGE);
                    plugin.getAdminGui().openInspectorPlayers(player, page != null ? page : 0);
                }
            }
            case "INSPECT_TARGET" -> {
                if (requireStaff(player)) {
                    UUID targetUuid = parseUuid(TextUtil.getStringTag(clicked, TextUtil.KEY_TARGET));
                    if (targetUuid != null) {
                        plugin.getAdminGui().openInspectTarget(player, targetUuid);
                    }
                }
            }
            case "INSPECT_TP" -> {
                if (requireStaff(player)) {
                    Player target = getOnlineTarget(clicked);
                    if (target != null) {
                        player.closeInventory();
                        player.teleport(target.getLocation());
                        player.sendMessage(TextUtil.prefixed("&aتم نقلك إلى &f" + target.getName()));
                    }
                }
            }
            case "INSPECT_TP_HERE" -> {
                if (requireStaff(player)) {
                    Player target = getOnlineTarget(clicked);
                    if (target != null) {
                        target.teleport(player.getLocation());
                        player.sendMessage(TextUtil.prefixed("&aتم سحب &f" + target.getName() + " &aإليك."));
                    }
                }
            }
            case "INSPECT_INVENTORY" -> {
                if (requireStaff(player)) {
                    Player target = getOnlineTarget(clicked);
                    if (target != null) {
                        player.openInventory(target.getInventory());
                    }
                }
            }
            case "INSPECT_ENDERCHEST" -> {
                if (requireStaff(player)) {
                    Player target = getOnlineTarget(clicked);
                    if (target != null) {
                        player.openInventory(target.getEnderChest());
                    }
                }
            }
            case "INSPECT_GAMEMODE" -> {
                if (requireStaff(player)) {
                    handleInspectGamemode(player, clicked);
                }
            }
            case "OPEN_TEAM_MAIN" -> plugin.getTeamGui().openTeamMain(player);
            case "TEAM_CREATE_ANVIL" -> plugin.getAnvilInputManager().openAnvilInput(
                    player,
                    "Create Team Name",
                    "اكتب اسم التيم",
                    input -> {
                        if (plugin.getTeamManager().getTeamByPlayer(player.getUniqueId()) != null) {
                            player.sendMessage(TextUtil.prefixed("&cأنت بالفعل عضو في تيم."));
                            return;
                        }
                        if (plugin.getTeamManager().createTeam(player, input)) {
                            player.sendMessage(TextUtil.prefixed("&aتم إنشاء التيم &e" + input.trim() + " &aبنجاح!"));
                            plugin.getTeamGui().openTeamMain(player);
                        } else {
                            player.sendMessage(TextUtil.prefixed("&cالاسم غير صالح أو مستخدم بالفعل (استخدم حروفاً وأرقاماً حتى 16 حرفاً)."));
                        }
                    }
            );
            case "TEAM_OPEN_INVITE_PLAYERS" -> plugin.getTeamGui().openInvitePlayers(player, 0);
            case "TEAM_INVITE_PAGE" -> {
                Integer page = TextUtil.getIntTag(clicked, TextUtil.KEY_PAGE);
                plugin.getTeamGui().openInvitePlayers(player, page != null ? page : 0);
            }
            case "TEAM_SEND_INVITE" -> {
                Team team = plugin.getTeamManager().getTeamByPlayer(player.getUniqueId());
                if (team == null || !team.isLeader(player.getUniqueId())) {
                    player.sendMessage(TextUtil.prefixed("&cفقط قائد التيم يمكنه إرسال الدعوات."));
                    return;
                }
                Player target = getOnlineTarget(clicked);
                if (target == null) {
                    player.sendMessage(TextUtil.prefixed("&cاللاعب غير متصل."));
                    plugin.getTeamGui().openInvitePlayers(player, 0);
                    return;
                }
                plugin.getTeamManager().sendInvite(target.getUniqueId(), team);
                player.sendMessage(TextUtil.prefixed("&aتم إرسال دعوة إلى &f" + target.getName()));
                target.sendMessage(TextUtil.prefixed("&eتلقيت دعوة للانضمام إلى تيم &a" + team.getName() + " &7(افتح &f/team &7للقبول)."));
                plugin.getTeamGui().openInvitePlayers(player, 0);
            }
            case "TEAM_OPEN_INVITES" -> plugin.getTeamGui().openIncomingInvites(player);
            case "TEAM_HANDLE_INVITE" -> {
                String teamName = TextUtil.getStringTag(clicked, TextUtil.KEY_VALUE);
                if (teamName == null) {
                    return;
                }
                if (event.getClick() == ClickType.RIGHT) {
                    plugin.getTeamManager().declineInvite(player.getUniqueId(), teamName);
                    player.sendMessage(TextUtil.prefixed("&cتم رفض دعوة تيم &e" + teamName));
                    plugin.getTeamGui().openIncomingInvites(player);
                } else {
                    if (plugin.getTeamManager().getTeamByPlayer(player.getUniqueId()) != null) {
                        player.sendMessage(TextUtil.prefixed("&cيجب عليك مغادرة تيمك الحالي أولاً قبل قبول دعوة جديدة."));
                        return;
                    }
                    if (plugin.getTeamManager().acceptInvite(player, teamName)) {
                        player.sendMessage(TextUtil.prefixed("&aانضممت إلى تيم &e" + teamName + " &aبنجاح!"));
                        plugin.getTeamGui().openTeamMain(player);
                    } else {
                        player.sendMessage(TextUtil.prefixed("&cانتهت صلاحية الدعوة أو لم يعد التيم موجوداً."));
                        plugin.getTeamGui().openIncomingInvites(player);
                    }
                }
            }
            case "TEAM_LEAVE_OR_DISBAND" -> {
                Team team = plugin.getTeamManager().getTeamByPlayer(player.getUniqueId());
                if (team != null) {
                    boolean leader = team.isLeader(player.getUniqueId());
                    String name = team.getName();
                    plugin.getTeamManager().leaveOrDisband(player);
                    player.sendMessage(TextUtil.prefixed(
                            leader ? "&cتم حذف تيم &e" + name : "&cلقد غادرت تيم &e" + name
                    ));
                }
                plugin.getTeamGui().openTeamMain(player);
            }
            default -> {
            }
        }
    }

    private void handleRankSet(Player viewer, ItemStack clicked) {
        UUID targetUuid = parseUuid(TextUtil.getStringTag(clicked, TextUtil.KEY_TARGET));
        String rankRaw = TextUtil.getStringTag(clicked, TextUtil.KEY_VALUE);
        if (targetUuid == null || rankRaw == null) {
            return;
        }
        Rank newRank = Rank.fromString(rankRaw);
        Rank currentTargetRank = plugin.getRankManager().getRank(targetUuid);

        if ((newRank == Rank.OWNER || currentTargetRank == Rank.OWNER) && !plugin.getRankManager().canUseCreative(viewer)) {
            viewer.sendMessage(TextUtil.prefixed("&cفقط الأونر أو الـ OP يملك صلاحية منح أو تعديل رتبة OWNER!"));
            return;
        }

        plugin.getRankManager().setRank(targetUuid, newRank);
        viewer.sendMessage(TextUtil.prefixed("&aتم تغيير رتبة اللاعب إلى " + newRank.getDisplay()));
        plugin.getRankGui().openAssignRank(viewer, targetUuid);
    }

    private void handleInspectGamemode(Player viewer, ItemStack clicked) {
        Player target = getOnlineTarget(clicked);
        String gmRaw = TextUtil.getStringTag(clicked, TextUtil.KEY_VALUE);
        if (target == null || gmRaw == null) {
            return;
        }
        GameMode mode = GameMode.valueOf(gmRaw);
        if (mode == GameMode.CREATIVE) {
            if (!plugin.getRankManager().canUseCreative(viewer)) {
                viewer.sendMessage(TextUtil.prefixed("&cوضع Creative محصور للأونر والـ OP فقط!"));
                return;
            }
            if (!plugin.getRankManager().canUseCreative(target)) {
                viewer.sendMessage(TextUtil.prefixed("&cلا يمكن إعطاء Creative للاعب لا يملك رتبة OWNER أو OP!"));
                return;
            }
        }
        target.setGameMode(mode);
        viewer.sendMessage(TextUtil.prefixed("&aتم تغيير وضع لعب &f" + target.getName() + " &aإلى &e" + mode.name()));
        plugin.getAdminGui().openInspectTarget(viewer, target.getUniqueId());
    }

    private boolean requireStaff(Player player) {
        if (!plugin.getRankManager().isStaff(player)) {
            player.closeInventory();
            player.sendMessage(TextUtil.prefixed("&cهذه القائمة مخصصة للإدارة فقط."));
            return false;
        }
        return true;
    }

    private UUID parseUuid(String raw) {
        if (raw == null) {
            return null;
        }
        try {
            return UUID.fromString(raw);
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    private Player getOnlineTarget(ItemStack clicked) {
        UUID uuid = parseUuid(TextUtil.getStringTag(clicked, TextUtil.KEY_TARGET));
        return uuid != null ? Bukkit.getPlayer(uuid) : null;
    }
}