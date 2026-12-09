package net.coreprotect.consumer;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLongArray;

public final class QueueCounts {

    private static final String[] NAMES = {
            "Block break", "Block place", "Sign text", "Container break", "Player interaction",
            "Container transaction", "Structure growth", "Rollback update", "Container rollback update",
            "World insert", "Sign update", "Skull update", "Player chat", "Player command",
            "Player login", "Player logout", "Entity kill", "Entity spawn", "Unknown (18)", "Unknown (19)",
            "Natural block break", "Material insert", "Art insert", "Entity insert", "Player kill",
            "Block data insert", "Item transaction", "Inventory rollback update",
            "Inventory container rollback update", "Block inventory rollback update", "Entity spawn log",
            "Entity spawn update", "Entity container transaction", "Entity container rollback update",
            "Entity container transition update", "Entity interaction", "Sign rollback update"
    };
    private static final int OTHER = NAMES.length;
    private static final AtomicLongArray COUNTS = new AtomicLongArray(OTHER + 1);

    private QueueCounts() {
    }

    static void reset() {
        for (int i = 0; i < COUNTS.length(); i++) {
            COUNTS.set(i, 0);
        }
    }

    static void add(int action, long count) {
        COUNTS.addAndGet(action >= 0 && action < OTHER ? action : OTHER, count);
    }

    public static void remove(Object[] data) {
        int action = data.length > 1 && data[1] instanceof Integer ? (int) data[1] : -1;
        add(action, -1);
    }

    public static Map<String, Long> snapshot() {
        Map<String, Long> result = new LinkedHashMap<>();
        for (int i = 0; i < COUNTS.length(); i++) {
            long count = COUNTS.get(i);
            if (count != 0) {
                result.put(i == OTHER ? "Other / unknown" : NAMES[i], count);
            }
        }
        return result;
    }
}
