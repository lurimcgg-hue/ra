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
package com.github.games647.ren.bukkit.hook;

import com.github.games647.ren.bukkit.RenBukkit;
import com.github.games647.ren.core.hooks.AuthPlugin;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * RevonAPI addition: hook for the free RevonLogin plugin (by RevonMC).
 * <p>
 * RevonLogin is accessed through reflection, so RevonAPI has no compile time dependency on it.
 * Ren only calls {@link #forceLogin(Player)} for players that were verified by Mojang,
 * so RevonLogin can trust that call as the proof of a genuine premium account.
 */
public class RevonLoginHook implements AuthPlugin<Player> {

    private final RenBukkit plugin;
    private final Plugin revonLogin;
    private final Method verifiedMethod;
    private final Method verifiedUuidMethod; // RevonLogin 1.1.0+: also receives the Mojang UUID
    private final Map<String, UUID> verifiedUuids = new ConcurrentHashMap<>();
    private final Method registeredMethod;

    public RevonLoginHook(RenBukkit plugin) throws ReflectiveOperationException {
        this.plugin = plugin;
        this.revonLogin = Bukkit.getPluginManager().getPlugin("RevonLogin");
        if (revonLogin == null) {
            throw new ClassNotFoundException("RevonLogin is not installed");
        }

        Class<?> clazz = revonLogin.getClass();
        // Both methods are public API of RevonLogin 1.0.1+
        this.verifiedMethod = clazz.getMethod("apiVerifiedPremium", Player.class);
        Method uuidMethod = null;
        try {
            uuidMethod = clazz.getMethod("apiVerifiedPremium", Player.class, UUID.class);
        } catch (NoSuchMethodException ignored) {
            // older RevonLogin: only the name based protection is available
        }
        this.verifiedUuidMethod = uuidMethod;
        this.registeredMethod = clazz.getMethod("apiIsRegistered", String.class);
    }

    @Override
    public boolean forceLogin(Player player) {
        return notifyVerified(player);
    }

    @Override
    public boolean forceRegister(Player player, String password) {
        // The random password is not needed: premium accounts never use a password in RevonLogin
        return notifyVerified(player);
    }

    @Override
    public boolean isRegistered(String playerName) throws Exception {
        return (Boolean) registeredMethod.invoke(revonLogin, playerName);
    }

    /**
     * Remembers the Mojang UUID that the verified session returned, so the next forceLogin/forceRegister call
     * for this player can hand it to RevonLogin (it binds the premium name to that UUID).
     */
    public void rememberVerifiedUuid(String playerName, UUID mojangUuid) {
        if (playerName != null && mojangUuid != null) {
            verifiedUuids.put(playerName.toLowerCase(java.util.Locale.ROOT), mojangUuid);
        }
    }

    private boolean notifyVerified(Player player) {
        try {
            UUID mojangUuid = verifiedUuids.remove(player.getName().toLowerCase(java.util.Locale.ROOT));
            if (verifiedUuidMethod != null) {
                verifiedUuidMethod.invoke(revonLogin, player, mojangUuid);
            } else {
                verifiedMethod.invoke(revonLogin, player);
            }
            return true;
        } catch (ReflectiveOperationException ex) {
            plugin.getLog().error("Couldn't notify RevonLogin about {}", player, ex);
            return false;
        }
    }
}
