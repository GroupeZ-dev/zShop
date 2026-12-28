package fr.maxlego08.shop;

import fr.maxlego08.menu.api.button.ButtonService;
import fr.maxlego08.menu.api.command.CommandManager;
import fr.maxlego08.menu.api.loader.NoneLoader;
import fr.maxlego08.menu.api.menu.MenuService;
import fr.maxlego08.menu.api.menu.pattern.PatternManager;
import fr.maxlego08.menu.api.registry.Registries;
import fr.maxlego08.menu.api.settings.SettingsUpdate;
import fr.maxlego08.shop.api.ShopManager;
import fr.maxlego08.shop.api.economy.EconomyManager;
import fr.maxlego08.shop.api.history.HistoryManager;
import fr.maxlego08.shop.api.limit.LimiterManager;
import fr.maxlego08.shop.api.utils.TranslationManager;
import fr.maxlego08.shop.buttons.ZConfirmBuyButton;
import fr.maxlego08.shop.buttons.ZConfirmSellButton;
import fr.maxlego08.shop.buttons.ZShowConfirmItemButton;
import fr.maxlego08.shop.command.commands.CommandSell;
import fr.maxlego08.shop.command.commands.CommandSellAll;
import fr.maxlego08.shop.command.commands.CommandSellAllHand;
import fr.maxlego08.shop.command.commands.CommandSellHand;
import fr.maxlego08.shop.command.commands.CommandSellInventory;
import fr.maxlego08.shop.command.commands.CommandShop;
import fr.maxlego08.shop.economy.ZEconomyManager;
import fr.maxlego08.shop.history.ZHistoryManager;
import fr.maxlego08.shop.limit.ZLimitManager;
import fr.maxlego08.shop.listener.MenuListener;
import fr.maxlego08.shop.loader.AddButtonLoader;
import fr.maxlego08.shop.loader.BuyMoreLoader;
import fr.maxlego08.shop.loader.ItemButtonLoader;
import fr.maxlego08.shop.loader.ItemConfirmButtonLoader;
import fr.maxlego08.shop.loader.RemoveButtonLoader;
import fr.maxlego08.shop.loader.ShowItemButtonLoader;
import fr.maxlego08.shop.placeholder.LocalPlaceholder;
import fr.maxlego08.shop.placeholder.Placeholder;
import fr.maxlego08.shop.save.Config;
import fr.maxlego08.shop.save.ShopSettings;
import fr.maxlego08.shop.save.MessageLoader;
import fr.maxlego08.shop.zcore.ZPlugin;
import fr.maxlego08.shop.zcore.logger.Logger;
import fr.maxlego08.shop.zcore.utils.ZTranslationManager;
import fr.maxlego08.shop.zcore.utils.plugins.Metrics;
import fr.maxlego08.shop.zcore.utils.plugins.Plugins;
import org.bukkit.Bukkit;

import java.util.logging.Level;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.ServicesManager;
import dev.faststats.bukkit.BukkitContext;
/**
 * System to create your plugins very simply Projet:
 * <a href="https://github.com/Maxlego08/TemplatePlugin">https://github.com/Maxlego08/TemplatePlugin</a>
 *
 * @author Maxlego08
 */
public class ShopPlugin extends ZPlugin {

    private final EconomyManager economyManager = new ZEconomyManager(this);
    private final ShopManager shopManager = new ZShopManager(this);
    private final ZLimitManager limitManager = new ZLimitManager(this);
    private final TranslationManager translationManager = new ZTranslationManager(this);
    public int minimumVersion = 1200;
    private HistoryManager historyManager;
    private MenuService menuService;
    private CommandManager commandManager;
    private ButtonService buttonService;
    private PatternManager patternManager;
    private boolean isLoad = false;
    private final BukkitContext context = new BukkitContext.Factory(this, "ccfaa9ae0f7e0df979de73a0c8cb61a2")
            .metrics(dev.faststats.Metrics.Factory::create)
            .create();

    private String transformNumberToString(int number) {
        String numberStr = String.valueOf(number);
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < numberStr.length(); i++) {
            result.append(numberStr.charAt(i));
            if (i < numberStr.length() - 1) {
                result.append('.');
            }
        }
        return result.toString();
    }

    @Override
    public void onEnable() {

        Plugin plugin = getPlugin(Plugins.ZMENU);
        int version = Integer.parseInt(plugin.getDescription().getVersion().replace(".", ""));
        if (version < this.minimumVersion) {
            Logger.info("");
            Logger.info("");
            Logger.info("You must use a newer version of zMenu. Minimum version: " + transformNumberToString(this.minimumVersion), Logger.LogType.ERROR);
            Logger.info("");
            Logger.info("");
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }

        LocalPlaceholder placeholder = LocalPlaceholder.getInstance();
        placeholder.setPrefix("zshop");

        this.preEnable();

        if (isEnable(Plugins.PLACEHOLDER)) Placeholder.getPlaceholder();

        this.historyManager = new ZHistoryManager(this, this.getPersist());

        ServicesManager manager = this.getServer().getServicesManager();
        manager.register(EconomyManager.class, economyManager, this, ServicePriority.Normal);
        manager.register(ShopManager.class, shopManager, this, ServicePriority.Normal);
        manager.register(LimiterManager.class, limitManager, this, ServicePriority.Normal);
        manager.register(HistoryManager.class, historyManager, this, ServicePriority.Normal);

        this.menuService = this.getProvider(MenuService.class);
        this.commandManager = this.getProvider(CommandManager.class);
        this.patternManager = this.getProvider(PatternManager.class);
        this.buttonService = this.getProvider(ButtonService.class);

        var menuListener = new MenuListener(this.shopManager);
        this.addListener(menuListener);

        this.registerCommand("zshoplugin", new CommandShop(this), "zpl");
        this.registerCommand("sell-all", new CommandSellAll(this), "zshop-sell-all");
        this.registerCommand("sell-hand", new CommandSellHand(this), "zshop-hand");
        this.registerCommand("sell-handall", new CommandSellAllHand(this), "zshop-handall");

        this.addSave(new MessageLoader(this));
        Config.load((YamlConfiguration) getConfig());

        Bukkit.getPluginManager().registerEvents(this.limitManager, this);
        Bukkit.getPluginManager().registerEvents(this.historyManager, this);
        this.addListener(this.shopManager);

        // Load limiter before
        this.limitManager.load(this.getPersist());

        this.saveDefaultConfig();
        this.registerSettings();
        this.economyManager.loadEconomies();
        this.loadButtons();

        this.loadFiles();
        this.shopManager.loadConfig();

        new Metrics(this, 5881);
        context.ready();

        this.limitManager.registerPlaceholders();
        this.shopManager.registerPlaceholders();

        this.limitManager.deletes();
        this.limitManager.verifyPlayersLimit();

        this.translationManager.loadTranslations();

        this.isLoad = true;

        if (Config.enableSellCommand) {
            this.registerCommand("sell", new CommandSell(this), "zsell");
        }

        if (Config.enableSellInventoryCommand) {
            this.registerCommand("sellinventory", new CommandSellInventory(this), "zsellinventory", "zsi", "si");
        }

        this.postEnable();
    }

    @Override
    public void onDisable() {

        this.preDisable();

        if (this.isLoad) {
            this.limitManager.save(this.getPersist());
            this.saveFiles();
        }

        context.shutdown();
        this.postDisable();
    }

    /**
     * Déclare les options de config.yml auprès de zMenu pour /zshoplugin settings. Un échec ne
     * doit jamais empêcher le plugin de démarrer : seule la commande est alors indisponible.
     */
    private void registerSettings() {
        try {
            var settings = this.menuService.getPlugin().getSettingsService().register(this, ShopSettings.SCHEMA);
            settings.listen(this::applySettings);
        } catch (LinkageError | RuntimeException exception) {
            getLogger().log(Level.WARNING, "Unable to register the in-game settings, /zshoplugin settings is disabled", exception);
        }
    }

    /**
     * Appelé par zMenu après l'écriture de config.yml (éditeur en jeu, {@code /zm settings set},
     * rechargement des paramètres). Le fichier est la source de vérité : on le relit et on
     * recharge {@link Config}, sans recharger les boutiques ni les inventaires.
     */
    private void applySettings(SettingsUpdate update) {
        if (!this.isEnabled() || update.changes().isEmpty()) return;

        this.reloadConfig();
        Config.load((YamlConfiguration) getConfig());
    }

    @Override
    public void reloadFiles() {

        this.limitManager.invalid();

        reloadConfig();
        Config.load((YamlConfiguration) getConfig());

        super.reloadFiles();
        this.reloadConfig();
        this.economyManager.loadEconomies();
        this.shopManager.loadConfig();

        this.limitManager.deletes();
        this.limitManager.verifyPlayersLimit();

        this.translationManager.loadTranslations();
    }

    public EconomyManager getEconomyManager() {
        return economyManager;
    }

    public MenuService getMenuService() {
        return menuService;
    }

    public ShopManager getShopManager() {
        return shopManager;
    }

    public CommandManager getCManager() {
        return commandManager;
    }

    public PatternManager getPatternManager() {
        return patternManager;
    }

    private void loadButtons() {

        var buttons = this.menuService.getRegistries().writable(Registries.BUTTON);
        buttons.unregisterAll(this);
        buttons.register(this, new ItemButtonLoader(this));
        buttons.register(this, new ItemConfirmButtonLoader(this));
        buttons.register(this, new ShowItemButtonLoader(this));
        buttons.register(this, new AddButtonLoader(this));
        buttons.register(this, new BuyMoreLoader(this));
        buttons.register(this, new RemoveButtonLoader(this));
        buttons.register(this, new NoneLoader(this, ZConfirmBuyButton.class, "zshop_confirm_buy"));
        buttons.register(this, new NoneLoader(this, ZConfirmSellButton.class, "zshop_confirm_sell"));
        buttons.register(this, new NoneLoader(this, ZShowConfirmItemButton.class, "zshop_show_confirm"));

    }

    public LimiterManager getLimiterManager() {
        return limitManager;
    }

    public HistoryManager getHistoryManager() {
        return historyManager;
    }

    public ButtonService getButtonService() {
        return buttonService;
    }

    public TranslationManager getTranslationManager() {
        return translationManager;
    }
}
