package fr.maxlego08.shop.command.commands;

import fr.maxlego08.shop.ShopPlugin;
import fr.maxlego08.shop.command.VCommand;
import fr.maxlego08.shop.save.ShopSettings;
import fr.maxlego08.shop.zcore.enums.Message;
import fr.maxlego08.shop.zcore.enums.Permission;
import fr.maxlego08.shop.zcore.utils.commands.CommandType;

/**
 * {@code /zshoplugin settings} : ouvre l'éditeur de paramètres de zMenu sur les options de
 * {@code config.yml} déclarées dans {@link ShopSettings}.
 */
public class CommandShopSettings extends VCommand {

    public CommandShopSettings(ShopPlugin plugin) {
        super(plugin);
        this.setPermission(Permission.ZSHOP_SETTINGS);
        this.addSubCommand("settings", "config");
        this.setDescription(Message.DESCRIPTION_SETTINGS);
        // L'éditeur est un dialogue : la console passe par /zm settings get|set zshop:config.
        this.setConsoleCanUse(false);
    }

    @Override
    protected CommandType perform(ShopPlugin plugin) {

        try {
            var settingsService = plugin.getMenuService().getPlugin().getSettingsService();
            var settings = settingsService.get(plugin, ShopSettings.SCHEMA_ID);
            if (settings.isEmpty()) {
                message(plugin, this.sender, Message.SETTINGS_UNAVAILABLE);
                return CommandType.SUCCESS;
            }

            // Quand l'éditeur ne peut pas s'ouvrir (client sans dialogues, permission zMenu
            // manquante), zMenu explique lui-même pourquoi au joueur.
            settingsService.openEditor(this.player, settings.get(), null);
        } catch (LinkageError | RuntimeException exception) {
            // zMenu trop ancien (API settings absente) ou éditeur en erreur : la commande ne doit
            // jamais remonter une exception au joueur.
            plugin.getLogger().warning("Unable to open the settings editor: " + exception);
            message(plugin, this.sender, Message.SETTINGS_UNAVAILABLE);
        }

        return CommandType.SUCCESS;
    }
}
