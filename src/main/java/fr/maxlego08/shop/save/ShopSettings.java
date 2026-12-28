package fr.maxlego08.shop.save;

import fr.maxlego08.menu.api.settings.ApplyMode;
import fr.maxlego08.menu.api.settings.Setting;
import fr.maxlego08.menu.api.settings.SettingCategory;
import fr.maxlego08.menu.api.settings.SettingMessage;
import fr.maxlego08.menu.api.settings.SettingsSchema;
import org.bukkit.Material;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

/**
 * Options scalaires de {@code config.yml} modifiables en jeu avec {@code /zshoplugin settings}
 * (éditeur de paramètres de zMenu 1.2).
 * <p>
 * Le chemin ({@code path}) de chaque paramètre EST la clé YAML existante : aucune clé n'est
 * renommée, le fichier des serveurs existants reste valide. Les identifiants sont en minuscules
 * car zMenu l'impose. Les valeurs par défaut sont celles du {@code config.yml} livré. Les
 * sections structurées ({@code defaultLore}, {@code pricesModifier}) restent éditées dans le
 * fichier.
 * <p>
 * Le plugin ne lit pas ces constantes pour fonctionner : après chaque changement,
 * {@code ShopPlugin} relit {@code config.yml} et recharge {@link Config}, qui reste l'unique
 * source des valeurs en mémoire.
 */
public final class ShopSettings {

    /**
     * Identifiant du schéma : les paramètres sont enregistrés sous {@code zshop:config}.
     */
    public static final String SCHEMA_ID = "config";

    public static final SettingCategory GENERAL = SettingCategory.builder("general").label("General")
            .description("Debug, economy and gameplay options").icon(Material.COMPARATOR).build();
    public static final SettingCategory INVENTORIES = SettingCategory.builder("inventories").label("Inventories")
            .description("Inventories opened to buy, sell and confirm").icon(Material.CHEST).build();
    public static final SettingCategory LOGS = SettingCategory.builder("logs").label("Logs")
            .description("Transaction logs").icon(Material.WRITABLE_BOOK).build();
    public static final SettingCategory PRICE_FORMAT = SettingCategory.builder("price-format").label("Price format")
            .description("How prices are displayed").icon(Material.GOLD_INGOT).build();
    public static final SettingCategory REASONS = SettingCategory.builder("reasons").label("Transaction reasons")
            .description("Reasons sent to the economy plugin").icon(Material.PAPER).build();

    private static final List<Setting<?>> ALL = new ArrayList<>();

    // ------------------------------------------------------------------ General

    public static final Setting<Boolean> ENABLE_DEBUG = toggle("enable-debug", "enableDebug", true, GENERAL,
            "Debug", "Displays more information in the console");
    public static final Setting<Boolean> ENABLE_DEBUG_TIME = toggle("enable-debug-time", "enableDebugTime", false, GENERAL,
            "Execution time debug", "Logs the execution time of the plugin operations");
    public static final Setting<String> DEFAULT_ECONOMY = add(Setting.text("default-economy").path("defaultEconomy").defaultValue("VAULT")
            .category(GENERAL).label("Default economy").description("Economy of the items that do not set one, applied by /zshoplugin reload")
            .notBlank().maxLength(64).apply(ApplyMode.RELOAD).build());
    public static final Setting<String> DATE_FORMAT = add(Setting.text("date-format").path("dateFormat").defaultValue("EEEE, d MMM yyyy HH:mm:ss")
            .category(GENERAL).label("Date format").description("Java SimpleDateFormat pattern of the limit placeholders")
            .notBlank().maxLength(64).validate(ShopSettings::checkDateFormat).build());
    public static final Setting<Boolean> DISABLE_ITEM_FLAG = toggle("disable-item-flag", "disableItemFlag", true, GENERAL,
            "Disable item flags", "Hides every item flag of the displayed items");
    public static final Setting<Boolean> ENABLE_INVENTORY_FULL_BUY = toggle("enable-inventory-full-buy", "enableInventoryFullBuy", true, GENERAL,
            "Check full inventory", "Refuses a purchase when the inventory is full; when disabled the items are dropped on the ground");
    public static final Setting<ConfirmAction> PURCHASE_ACTION = add(Setting.enumeration("purchase-action", ConfirmAction.class).path("purchaseAction")
            .defaultValue(ConfirmAction.NONE).category(GENERAL).label("Purchase action").description("Action performed after a player purchases an item").build());
    public static final Setting<ConfirmAction> SELL_ACTION = add(Setting.enumeration("sell-action", ConfirmAction.class).path("sellAction")
            .defaultValue(ConfirmAction.NONE).category(GENERAL).label("Sell action").description("Action performed after a player sells an item").build());
    public static final Setting<Boolean> ENABLE_SELL_COMMAND = add(Setting.bool("enable-sell-command").path("enableSellCommand").defaultValue(false)
            .category(GENERAL).label("Sell command").description("Enables /sell all, /sell hand and /sell handall").apply(ApplyMode.RESTART).build());
    public static final Setting<Boolean> ENABLE_SELL_INVENTORY_COMMAND = add(Setting.bool("enable-sell-inventory-command").path("enableSellInventoryCommand").defaultValue(false)
            .category(GENERAL).label("Sell inventory command").description("Enables /sellinventory").apply(ApplyMode.RESTART).build());
    public static final Setting<String> LANGUAGE = add(Setting.text("language").defaultValue("en-us")
            .category(GENERAL).label("Language").description("Language of the item names (see the langs folder), applied by /zshoplugin reload")
            .notBlank().maxLength(32).apply(ApplyMode.RELOAD).build());

    // -------------------------------------------------------------- Inventories

    public static final Setting<String> SELL_INVENTORY_NAME = name("sell-inventory-name", "sellInventoryName", "shop_sell",
            "Sell inventory", "Name of the inventory for the sale of items");
    public static final Setting<String> BUY_INVENTORY_NAME = name("buy-inventory-name", "buyInventoryName", "shop_buy",
            "Buy inventory", "Name of the inventory for the purchase of items");
    public static final Setting<String> CONFIRM_INVENTORY_NAME = name("confirm-inventory-name", "confirmInventoryName", "confirm",
            "Confirm inventory", "Name of the inventory that confirms a purchase");
    public static final Setting<String> SELL_INVENTORY_TITLE = text("sell-inventory-title", "sellInventoryTitle", "&8Sell Inventory", INVENTORIES,
            "Sell inventory title", "Title of the inventory of /sellinventory");

    // --------------------------------------------------------------------- Logs

    public static final Setting<Boolean> LOG_ENABLE = toggle("log.enable-log", "log.enableLog", true, LOGS,
            "Enable logs", "Logs the transactions of the players");
    public static final Setting<Boolean> LOG_IN_FILE = toggle("log.enable-log-in-file", "log.enableLogInFile", true, LOGS,
            "Log in file", "Saves the transactions in a file per player");
    public static final Setting<Boolean> LOG_IN_CONSOLE = toggle("log.enable-log-in-console", "log.enableLogInConsole", true, LOGS,
            "Log in console", "Displays the transactions in the console");
    public static final Setting<String> LOG_DATE_FORMAT = add(Setting.text("log.date-format-log").path("log.dateFormatLog").defaultValue("d/M/yyyy HH:mm:ss")
            .category(LOGS).label("Date format").description("Java SimpleDateFormat pattern of the transactions")
            .notBlank().maxLength(64).validate(ShopSettings::checkDateFormat).build());
    public static final Setting<Integer> LOG_EXPIRE_DAY = add(Setting.integer("log.expire-log-day").path("log.expireLogDay").defaultValue(14).min(0)
            .category(LOGS).label("Expiration (days)").description("Number of days before the logs saved in files are deleted").build());
    public static final Setting<String> LOG_BUY_MESSAGE = text("log.buy-message", "log.buyMessage", "%player% has purchased x%amount% %item% for %price%.", LOGS,
            "Buy message", "Log message for bought items");
    public static final Setting<String> LOG_BUY_CONFIRM_MESSAGE = text("log.buy-confirm-message", "log.buyConfirmMessage", "%player% has purchased %name% for %price%.", LOGS,
            "Buy confirm message", "Log message for confirmed purchases");
    public static final Setting<String> LOG_SELL_MESSAGE = text("log.sell-message", "log.sellMessage", "%player% has just sold x%amount% %item% for %price%.", LOGS,
            "Sell message", "Log message for sold items");
    public static final Setting<String> LOG_SELL_ALL_MESSAGE = text("log.sell-all-message", "log.sellAllMessage", "%player% sold all %amount% x %item% for %price% to %shop% shop", LOGS,
            "Sell all message", "Log message for sell all");

    // ------------------------------------------------------------- Price format

    public static final Setting<String> PRICE_FORMAT_FORMAT = add(Setting.text("price-format.format").path("priceFormat.format").defaultValue("#.##")
            .category(PRICE_FORMAT).label("Format").description("Java DecimalFormat pattern of the prices")
            .notBlank().maxLength(64).validate(ShopSettings::checkDecimalFormat).build());
    public static final Setting<String> PRICE_DECIMAL_SEPARATOR = character("price-format.decimal-separator", "priceFormat.decimalSeparator", ",",
            "Decimal separator", "Character before the decimals of a price");
    public static final Setting<String> PRICE_GROUPING_SEPARATOR = character("price-format.grouping-separator", "priceFormat.groupingSeparator", ".",
            "Grouping separator", "Character between the thousands of a price");
    public static final Setting<Integer> PRICE_MINIMUM_INTEGER_DIGITS = digits("price-format.minimum-integer-digits", "priceFormat.minimumIntegerDigits", 1,
            "Minimum integer digits", "Minimum number of digits of the integer part");
    public static final Setting<Integer> PRICE_MAXIMUM_INTEGER_DIGITS = digits("price-format.maximum-integer-digits", "priceFormat.maximumIntegerDigits", 16,
            "Maximum integer digits", "Maximum number of digits of the integer part");
    public static final Setting<Integer> PRICE_MINIMUM_FRACTION_DIGITS = digits("price-format.minimum-fraction-digits", "priceFormat.minimumFractionDigits", 0,
            "Minimum fraction digits", "Minimum number of digits of the fraction part");
    public static final Setting<Integer> PRICE_MAXIMUM_FRACTION_DIGITS = digits("price-format.maximum-fraction-digits", "priceFormat.maximumFractionDigits", 2,
            "Maximum fraction digits", "Maximum number of digits of the fraction part");
    public static final Setting<Boolean> ABBREVIATED_ENABLE = toggle("price-format.abbreviated-number.enable", "priceFormat.abbreviatedNumber.enable", false, PRICE_FORMAT,
            "Abbreviate numbers", "Displays 1.000 as 1k, 1.000.000 as 1m...");
    public static final Setting<String> ABBREVIATED_THOUSAND = suffix("thousand", "k");
    public static final Setting<String> ABBREVIATED_MILLIONS = suffix("millions", "m");
    public static final Setting<String> ABBREVIATED_BILLION = suffix("billion", "b");
    public static final Setting<String> ABBREVIATED_TRILLION = suffix("trillion", "t");
    public static final Setting<String> ABBREVIATED_QUADRILLION = suffix("quadrillion", "q");
    public static final Setting<String> ABBREVIATED_QUINTILLION = suffix("quintillion", "Q");

    // ------------------------------------------------------------------ Reasons

    public static final Setting<String> WITHDRAW_REASON = add(Setting.text("withdraw-reason").defaultValue("Sale of x%amount% %item%")
            .category(REASONS).label("Withdraw reason").description("Default withdraw reason of the items, applied by /zshoplugin reload")
            .maxLength(256).apply(ApplyMode.RELOAD).build());
    public static final Setting<String> DEPOSIT_REASON = add(Setting.text("deposit-reason").defaultValue("Purchase of x%amount% %item%")
            .category(REASONS).label("Deposit reason").description("Default deposit reason of the items, applied by /zshoplugin reload")
            .maxLength(256).apply(ApplyMode.RELOAD).build());
    public static final Setting<String> DEPOSIT_ALL_REASON = text("deposit-all-reason", "deposit-all-reason", "Sale of %items%", REASONS,
            "Deposit all reason", "Deposit reason of sell all");
    public static final Setting<String> DEPOSIT_ALL_LINE = text("deposit-all-line", "deposit-all-line", "x%amount% %item% for %price%", REASONS,
            "Deposit all line", "Text of one item in %items%");

    public static final SettingsSchema SCHEMA = SettingsSchema.builder(SCHEMA_ID).title("zShop")
            .categories(GENERAL, INVENTORIES, LOGS, PRICE_FORMAT, REASONS).settings(ALL).build();

    private ShopSettings() {
    }

    private static <T> Setting<T> add(Setting<T> setting) {
        ALL.add(setting);
        return setting;
    }

    private static Setting<Boolean> toggle(String id, String path, boolean defaultValue, SettingCategory category, String label, String description) {
        return add(Setting.bool(id).path(path).defaultValue(defaultValue).category(category).label(label).description(description).build());
    }

    private static Setting<String> text(String id, String path, String defaultValue, SettingCategory category, String label, String description) {
        return add(Setting.text(id).path(path).defaultValue(defaultValue).category(category).label(label).description(description).maxLength(256).build());
    }

    private static Setting<String> name(String id, String path, String defaultValue, String label, String description) {
        return add(Setting.text(id).path(path).defaultValue(defaultValue).category(INVENTORIES).label(label).description(description)
                .notBlank().maxLength(64).build());
    }

    /**
     * {@link PriceFormatConfig} lit le premier caractère du texte : un texte vide ferait échouer le chargement.
     */
    private static Setting<String> character(String id, String path, String defaultValue, String label, String description) {
        return add(Setting.text(id).path(path).defaultValue(defaultValue).category(PRICE_FORMAT).label(label).description(description)
                .validate(value -> value.length() == 1 ? null : SettingMessage.of("Exactly one character is expected")).build());
    }

    private static Setting<Integer> digits(String id, String path, int defaultValue, String label, String description) {
        return add(Setting.integer(id).path(path).defaultValue(defaultValue).min(0)
                .category(PRICE_FORMAT).label(label).description(description).build());
    }

    private static Setting<String> suffix(String name, String defaultValue) {
        return add(Setting.text("price-format.abbreviated-number." + name).path("priceFormat.abbreviatedNumber." + name).defaultValue(defaultValue)
                .category(PRICE_FORMAT).label("Suffix: " + name).description("Suffix of the abbreviated numbers (" + name + ")").maxLength(16).build());
    }

    /**
     * Un format refusé par {@link SimpleDateFormat} ferait échouer l'affichage des dates.
     */
    private static SettingMessage checkDateFormat(String value) {
        try {
            new SimpleDateFormat(value);
            return null;
        } catch (IllegalArgumentException exception) {
            return SettingMessage.of("Invalid date format: " + exception.getMessage());
        }
    }

    private static SettingMessage checkDecimalFormat(String value) {
        try {
            new DecimalFormat(value);
            return null;
        } catch (IllegalArgumentException exception) {
            return SettingMessage.of("Invalid decimal format: " + exception.getMessage());
        }
    }
}
