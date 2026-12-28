package fr.maxlego08.shop.listener;

import fr.maxlego08.menu.api.event.ButtonLoadEvent;
import fr.maxlego08.shop.api.ShopManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class MenuListener implements Listener {

    private final ShopManager shopManager;

    public MenuListener(ShopManager shopManager) {
        this.shopManager = shopManager;
    }

    @EventHandler
    public void onLoad(ButtonLoadEvent event) {
        shopManager.onButtonLoad(event);
    }
}
