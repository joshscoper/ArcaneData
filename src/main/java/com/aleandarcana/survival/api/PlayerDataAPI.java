package com.aleandarcana.survival.api;

import com.aleandarcana.survival.core.PlayerDataService;

/**
 * Exposed through Bukkit ServicesManager.
 * Usage from another plugin:
 *   PlayerDataAPI api = Bukkit.getServicesManager().load(PlayerDataAPI.class);
 *   PlayerDataService data = api.data();
 */
public interface PlayerDataAPI {
    PlayerDataService data();
}
