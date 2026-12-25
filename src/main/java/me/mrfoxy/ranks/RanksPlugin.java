package me.mrfoxy.ranks;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.util.HashMap;
import java.util.Map;

public class RanksPlugin extends JavaPlugin implements Listener {

    private final Map<String, ChatColor> colors = new HashMap<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        Bukkit.getPluginManager().registerEvents(this, this);
        setupColors();

        for (Player player : Bukkit.getOnlinePlayers()) {
            applyRank(player);
        }
    }

    private void setupColors() {
        colors.put("red", ChatColor.RED);
        colors.put("красный", ChatColor.RED);
        colors.put("dark_red", ChatColor.DARK_RED);
        colors.put("темно_красный", ChatColor.DARK_RED);
        colors.put("blue", ChatColor.BLUE);
        colors.put("синий", ChatColor.BLUE);
        colors.put("aqua", ChatColor.AQUA);
        colors.put("голубой", ChatColor.AQUA);
        colors.put("green", ChatColor.GREEN);
        colors.put("зеленый", ChatColor.GREEN);
        colors.put("dark_green", ChatColor.DARK_GREEN);
        colors.put("yellow", ChatColor.YELLOW);
        colors.put("желтый", ChatColor.YELLOW);
        colors.put("gold", ChatColor.GOLD);
        colors.put("золотой", ChatColor.GOLD);
        colors.put("оранжевый", ChatColor.GOLD);
        colors.put("purple", ChatColor.DARK_PURPLE);
        colors.put("фиолетовый", ChatColor.DARK_PURPLE);
        colors.put("pink", ChatColor.LIGHT_PURPLE);
        colors.put("розовый", ChatColor.LIGHT_PURPLE);
        colors.put("white", ChatColor.WHITE);
        colors.put("белый", ChatColor.WHITE);
        colors.put("gray", ChatColor.GRAY);
        colors.put("серый", ChatColor.GRAY);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!cmd.getName().equalsIgnoreCase("setrank")) return false;

        if (!sender.hasPermission("ranks.setrank") && !sender.isOp()) {
            sender.sendMessage(ChatColor.RED + "У вас нет прав на эту команду!");
            return true;
        }

        if (args.length < 3) {
            sender.sendMessage(ChatColor.YELLOW + "Использование: /setrank <ник> <привилегия> <цвет>");
            sender.sendMessage(ChatColor.GRAY + "Цвета: red/красный, gold/золотой, aqua/голубой, green/зеленый, purple/фиолетовый, pink/розовый, blue/синий, yellow/желтый, white/белый");
            return true;
        }

        String targetName = args[0];
        String rankName = args[1];
        String colorInput = args[2].toLowerCase();

        ChatColor color = colors.getOrDefault(colorInput, ChatColor.WHITE);
        String formattedPrefix = color + "" + ChatColor.BOLD + "[" + rankName + "] " + ChatColor.RESET + color;

        getConfig().set("players." + targetName.toLowerCase(), formattedPrefix);
        saveConfig();

        Player target = Bukkit.getPlayerExact(targetName);
        if (target != null) {
            applyRank(target);
        }

        sender.sendMessage(ChatColor.GREEN + "Игроку " + targetName + " установлен префикс: " + formattedPrefix + targetName);
        return true;
    }

    private void applyRank(Player player) {
        String prefix = getConfig().getString("players." + player.getName().toLowerCase());
        if (prefix == null) return;

        // Префикс в табе
        player.setPlayerListName(prefix + player.getName() + ChatColor.RESET);
        player.setDisplayName(prefix + player.getName() + ChatColor.RESET);

        // Префикс над головой через Scoreboard Team
        Scoreboard board = Bukkit.getScoreboardManager().getMainScoreboard();
        String teamName = "rank_" + player.getName();
        if (teamName.length() > 16) {
            teamName = teamName.substring(0, 16);
        }

        Team team = board.getTeam(teamName);
        if (team == null) {
            team = board.registerNewTeam(teamName);
        }

        team.setPrefix(prefix);
        if (!team.hasEntry(player.getName())) {
            team.addEntry(player.getName());
        }
        player.setScoreboard(board);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        applyRank(event.getPlayer());
    }

    @EventHandler
    public void onChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        String prefix = getConfig().getString("players." + player.getName().toLowerCase());
        if (prefix != null) {
            event.setFormat(prefix + "%1$s" + ChatColor.GRAY + " » " + ChatColor.WHITE + "%2$s");
        }
    }
}
