package net.coreprotect.command;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import org.bukkit.command.CommandSender;

import net.coreprotect.consumer.QueueCounts;
import net.coreprotect.language.Phrase;
import net.coreprotect.utility.Chat;
import net.coreprotect.utility.Color;

public class QueueCommand {

    private static final int PAGE_SIZE = 8;

    private QueueCommand() {
        throw new IllegalStateException("Command class");
    }

    protected static void runCommand(CommandSender sender, boolean permission, String[] args) {
        if (!permission) {
            Chat.sendMessage(sender, Color.DARK_AQUA + "CoreProtect " + Color.WHITE + "- " + Phrase.build(Phrase.NO_PERMISSION));
            return;
        }
        int page = 1;
        if (args.length > 2) {
            Chat.sendMessage(sender, Color.DARK_AQUA + "CoreProtect " + Color.WHITE + "- " + Phrase.build(Phrase.INVALID_PARAMETER, args[2]));
            return;
        }
        if (args.length == 2) {
            try {
                page = Integer.parseInt(args[1]);
            }
            catch (NumberFormatException e) {
                Chat.sendMessage(sender, Color.DARK_AQUA + "CoreProtect " + Color.WHITE + "- " + Phrase.build(Phrase.INVALID_PARAMETER, args[1]));
                return;
            }
        }

        List<Map.Entry<String, Long>> entries = new ArrayList<>(QueueCounts.snapshot().entrySet());
        entries.sort(Map.Entry.<String, Long>comparingByValue(Comparator.reverseOrder()).thenComparing(Map.Entry.comparingByKey()));
        int pages = Math.max(1, (entries.size() + PAGE_SIZE - 1) / PAGE_SIZE);
        if (page < 1 || page > pages) {
            Chat.sendMessage(sender, Color.DARK_AQUA + "CoreProtect " + Color.WHITE + "- " + Phrase.build(Phrase.INVALID_PARAMETER, args[1]));
            return;
        }
        long total = 0;
        for (Map.Entry<String, Long> entry : entries) {
            total += entry.getValue();
        }
        Chat.sendMessage(sender, Color.WHITE + "----- " + Color.DARK_AQUA + Phrase.build(Phrase.QUEUE_HEADER, String.valueOf(page), String.valueOf(pages)) + Color.WHITE + " -----");
        Chat.sendMessage(sender, Color.DARK_AQUA + Phrase.build(Phrase.QUEUE_PENDING, Color.WHITE, String.format("%,d", total)));
        if (entries.isEmpty()) {
            Chat.sendMessage(sender, Color.WHITE + Phrase.build(Phrase.QUEUE_EMPTY));
        }
        int start = (page - 1) * PAGE_SIZE;
        for (int i = start; i < Math.min(start + PAGE_SIZE, entries.size()); i++) {
            Map.Entry<String, Long> entry = entries.get(i);
            Chat.sendMessage(sender, Color.DARK_AQUA + entry.getKey() + ": " + Color.WHITE + String.format("%,d", entry.getValue()));
        }
        if (pages > 1) {
            Chat.sendMessage(sender, Color.GREY + Phrase.build(Phrase.QUEUE_MORE, "/co queue <page>"));
        }
    }
}
