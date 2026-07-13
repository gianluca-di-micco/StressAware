package it.uniba.stressaware.service;

import java.util.HashMap;
import java.util.Map;

public class MessageUtils {

    public static String buildMessage(int score,
                                      String level,
                                      String text) {

        return "score=" + score +
                "|level=" + level +
                "|text=" + text;

    }

    public static Map<String, String> parseMessage(String message) {

        Map<String, String> map = new HashMap<>();

        if (message == null || message.isBlank()) {
            return map;
        }

        String[] fields = message.split("\\|");

        for (String field : fields) {

            String[] pair = field.split("=", 2);

            if (pair.length == 2) {

                map.put(pair[0], pair[1]);

            }

        }

        return map;

    }

}