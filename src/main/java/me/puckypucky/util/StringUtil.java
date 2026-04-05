package me.puckypucky.util;

import java.util.List;

public class StringUtil {
    public static <T> String stringifyList(List<T> list, boolean indexed) {
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < list.size(); i++) {
            sb.append(indexed ? i : "")
                .append(" ")
                .append(list.get(i));
        }

        return sb.toString();
    }
}
