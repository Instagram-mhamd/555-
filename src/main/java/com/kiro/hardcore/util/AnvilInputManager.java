package com.kiro.hardcore.util;

import com.kiro.hardcore.KiroHardcoreCore;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.view.AnvilView;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

public class AnvilInputManager implements Listener {

    private final KiroHardcoreCore plugin;
    private final Map<UUID, AnvilSession> activeSessions = new ConcurrentHashMap<>();

    public AnvilInputManager(KiroHardcoreCore plugin) {
        this.plugin = plugin;
    }

    public void openAnvilInput(Player player, String title, String placeholderText, Consumer<String> onSubmit) {
        player.closeInventory();

        Bukkit.getScheduler().runTask(plugin, () -> {
            if (!player.isOnline()) {
                return;
            }
            InventoryView view = player.openAnvil(null, true);
            if (view == null) {
                return;
            }
            view.setTitle(title);

            AnvilSession session = new AnvilSession(placeholderText, onSubmit);
            activeSessions.put(player.getUniqueId(), session);

            ItemStack inputPaper = TextUtil.createItem(
                    Material.NAME_TAG,
                    placeholderText,
                    "&7اكتب النص في الأعلى ثم اضغط على الناتج",
                    "&eاضغط هنا للتأكيد"
            );
            Inventory top = view.getTopInventory();
            top.setItem(0, inputPaper);
            top.setItem(1, TextUtil.createItem(Material.LIME_DYE, "&a&lتأكيد الإدخال", "&7اضغط على السهم أو الناتج للحفظ"));
        });
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPrepareAnvil(PrepareAnvilEvent event) {
        if (!(event.getView().getPlayer() instanceof Player player)) {
            return;
        }
        AnvilSession session = activeSessions.get(player.getUniqueId());
        if (session == null) {
            return;
        }

        AnvilView anvilView = event.getView();
        anvilView.setRepairCost(0);

        String typed = anvilView.getRenameText();
        if (typed != null && !typed.isBlank()) {
            session.lastInput = typed.trim();
        }

        String displayInput = (typed == null || typed.isBlank()) ? session.placeholder : typed.trim();
        ItemStack result = TextUtil.createItem(
                Material.EMERALD,
                "&a&lتأكيد: &f" + displayInput,
                "&7اضغط هنا لتنفيذ العملية"
        );
        event.setResult(result);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onAnvilClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        AnvilSession session = activeSessions.get(player.getUniqueId());
        if (session == null) {
            return;
        }
        if (event.getView().getTopInventory().getType() != InventoryType.ANVIL) {
            return;
        }

        event.setCancelled(true);

        if (event.getRawSlot() == 2) {
            String inputText = null;
            if (event.getView() instanceof AnvilView anvilView) {
                inputText = anvilView.getRenameText();
            }
            if (inputText == null || inputText.isBlank()) {
                inputText = session.lastInput;
            }

            final String finalText = (inputText == null) ? "" : inputText.trim();
            activeSessions.remove(player.getUniqueId());
            event.getView().getTopInventory().clear();

            Bukkit.getScheduler().runTask(plugin, () -> {
                player.closeInventory();
                session.onSubmit.accept(finalText);
            });
        }
    }

    @EventHandler
    public void onAnvilClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player player)) {
            return;
        }
        AnvilSession removed = activeSessions.remove(player.getUniqueId());
        if (removed != null && event.getInventory().getType() == InventoryType.ANVIL) {
            event.getInventory().clear();
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        activeSessions.remove(event.getPlayer().getUniqueId());
    }

    private static final class AnvilSession {
        private final String placeholder;
        private final Consumer<String> onSubmit;
        private String lastInput;

        private AnvilSession(String placeholder, Consumer<String> onSubmit) {
            this.placeholder = placeholder;
            this.onSubmit = onSubmit;
            this.lastInput = "";
        }
    }
}