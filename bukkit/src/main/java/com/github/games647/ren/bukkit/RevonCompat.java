/*
 * SPDX-License-Identifier: MIT
 *
 * The MIT License (MIT)
 *
 * Copyright (c) 2015-2024 games647 and contributors
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */
package com.github.games647.ren.bukkit;

import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * RevonAPI addition: checks at startup that the server version and the packet library fit together.
 * <p>
 * The login packet handling of this plugin is done by ProtocolLib. Minecraft 1.21.9 and newer
 * (including 1.21.11) need ProtocolLib 5.4.0+ or a dev build that lists the version as supported.
 */
public final class RevonCompat {

    private static final Pattern VERSION = Pattern.compile("(\\d+)\\.(\\d+)(?:\\.(\\d+))?");

    private RevonCompat() {
    }

    public static void check(RenBukkit plugin) {
        int[] mc = parse(Bukkit.getBukkitVersion());
        plugin.getLog().info("RevonAPI is running on Minecraft {}.{}.{}", mc[0], mc[1], mc[2]);

        if (mc[0] != 1 || mc[1] != 21) {
            plugin.getLog().warn("RevonAPI targets Minecraft 1.21.x. This version was not tested.");
        }

        Plugin protocolLib = Bukkit.getPluginManager().getPlugin("ProtocolLib");
        Plugin protocolSupport = Bukkit.getPluginManager().getPlugin("ProtocolSupport");
        if (protocolLib == null && protocolSupport == null) {
            plugin.getLog().warn("Neither ProtocolLib nor ProtocolSupport is installed. "
                    + "Premium verification cannot work without one of them.");
            return;
        }

        if (protocolLib != null) {
            String libVersion = protocolLib.getDescription().getVersion();
            int[] pl = parse(libVersion);
            boolean newMinecraft = mc[0] == 1 && mc[1] == 21 && mc[2] >= 9;
            boolean oldLib = pl[0] < 5 || pl[0] == 5 && pl[1] < 4;
            if (newMinecraft && oldLib) {
                plugin.getLog().warn("ProtocolLib {} is too old for Minecraft {}.{}.{}. "
                        + "Install ProtocolLib 5.4.0+ or a dev build that supports it.",
                        libVersion, mc[0], mc[1], mc[2]);
            } else {
                plugin.getLog().info("ProtocolLib {} found", libVersion);
            }
        }
    }

    private static int[] parse(String text) {
        int[] result = new int[3];
        Matcher matcher = VERSION.matcher(text == null ? "" : text);
        if (matcher.find()) {
            for (int i = 0; i < 3; i++) {
                String group = matcher.group(i + 1);
                result[i] = group == null ? 0 : Integer.parseInt(group);
            }
        }

        return result;
    }
}
