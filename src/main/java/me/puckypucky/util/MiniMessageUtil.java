package me.puckypucky.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;


public class MiniMessageUtil {
    private static final MiniMessage miniMessage = MiniMessage.miniMessage();

    /**
     * Serializes the specified MiniMessage string, converting it to an Adventure API component.
     *
     * @param mm MiniMessage string | <red>This is an <white>example for MiniMessage string.
     */
    public static Component deserialize(String mm) {
        return miniMessage.deserialize(mm);
    }
}
