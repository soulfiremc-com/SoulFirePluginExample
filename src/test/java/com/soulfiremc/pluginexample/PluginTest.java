/*
 * SoulFire
 * Copyright (C) 2024  AlexProgrammerDE
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package com.soulfiremc.pluginexample;

import com.google.gson.JsonParser;
import com.soulfiremc.grpc.generated.SettingsPageEntryScopeType;
import com.soulfiremc.server.api.SoulFireAPI;
import com.soulfiremc.server.api.event.lifecycle.InstanceSettingsRegistryInitEvent;
import com.soulfiremc.server.settings.lib.SettingsPageRegistry;
import org.junit.jupiter.api.Test;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.jar.JarFile;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PluginTest {
    @Test
    void matchesTheMinecraftAndLoaderVersionsUsedBySoulFire() throws Exception {
        try (var plugin = jarOf(Main.class); var server = jarOf(SoulFireAPI.class)) {
            for (var key : new String[]{"Fabric-Minecraft-Version", "Fabric-Loader-Version"}) {
                var target = server.getManifest().getMainAttributes().getValue(key);
                assertNotNull(target, key);
                assertEquals(target, plugin.getManifest().getMainAttributes().getValue(key), key);
            }
        }
    }

    private static JarFile jarOf(Class<?> type) throws Exception {
        return new JarFile(Path.of(type.getProtectionDomain().getCodeSource().getLocation().toURI()).toFile());
    }

    @Test
    void exportsTheDocumentedSettingsUnderThePackagedPlugin() throws Exception {
        try (var plugin = jarOf(Main.class);
             var input = plugin.getInputStream(plugin.getJarEntry("fabric.mod.json"));
             var reader = new InputStreamReader(input, StandardCharsets.UTF_8)) {
            var metadata = JsonParser.parseReader(reader).getAsJsonObject();
            var minecraft = plugin.getManifest().getMainAttributes().getValue("Fabric-Minecraft-Version");
            assertEquals(minecraft, metadata.getAsJsonObject("depends").get("minecraft").getAsString());
            var entrypoint = metadata.getAsJsonObject("entrypoints").getAsJsonArray("main").get(0);
            assertEquals(Main.class.getName(), entrypoint.getAsString());

            var registry = new SettingsPageRegistry();
            var version = metadata.get("version").getAsString();
            var license = metadata.get("license").getAsString();
            SoulFireAPI.loadPlugin(new ExampleServerExtension(version, license));
            SoulFireAPI.postEvent(new InstanceSettingsRegistryInitEvent(null, registry));
            var owner = registry.exportRegisteredPlugins().getFirst();
            assertEquals(metadata.get("id").getAsString(), owner.getId());
            assertEquals(version, owner.getVersion());
            assertEquals(license, owner.getLicense());

            var page = registry.exportSettingsPages().getFirst();
            assertEquals("Hack Jump Boost", page.getPageName());
            assertEquals(owner.getId(), page.getOwningPluginId());
            assertEquals("enabled", page.getEnabledIdentifier().getKey());
            assertEquals(2, page.getEntriesCount());
            var settings = registry.exportSettingsDefinitions();
            assertEquals(2, settings.size());
            assertEquals(2, settings.stream().map(setting -> setting.getId().getKey()).distinct().count());
            for (var setting : settings) {
                assertTrue(page.getEntriesList().contains(setting.getId()));
                assertEquals("hack-jump-boost", setting.getId().getNamespace());
                assertEquals(SettingsPageEntryScopeType.BOT, setting.getScope());
                if (setting.getId().equals(page.getEnabledIdentifier())) {
                    assertTrue(setting.getBool().getDef());
                } else {
                    assertEquals("jump-boost-level", setting.getId().getKey());
                    assertEquals("Jump Boost Level", setting.getInt().getUiName());
                    assertEquals(2, setting.getInt().getDef());
                }
            }
        }
    }
}
