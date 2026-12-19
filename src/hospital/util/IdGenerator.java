package hospital.util;

import java.util.Collection;

/** Builds the next ID, such as P-1002, from the IDs that already exist. */
public final class IdGenerator {

    private IdGenerator() { }

    public static String next(String prefix, int firstNumber, int width, Collection<String> existingIds) {
        int highest = firstNumber - 1;

        for (String id : existingIds) {
            if (id.startsWith(prefix + "-")) {
                int number = Integer.parseInt(id.substring(prefix.length() + 1));
                if (number > highest) {
                    highest = number;
                }
            }
        }
        return prefix + "-" + String.format("%0" + width + "d", highest + 1);
    }
}