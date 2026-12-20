package de.linus.skyboost;

import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import de.linus.skyboost.compat.RngDropFxCompat;
import de.linus.skyboost.config.SkyBoostConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.List;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal;

public final class SkyBoostClient implements ClientModInitializer {
	public static final Logger LOGGER = LoggerFactory.getLogger("SkyBoost");

	/** Names of all numeric settings, usable with /skyboost set. */
	private static final List<String> INT_SETTINGS = Arrays.stream(SkyBoostConfig.class.getFields())
			.filter(f -> f.getType() == int.class && !Modifier.isStatic(f.getModifiers()))
			.map(Field::getName)
			.toList();

	/** Names of all on/off settings except the master switch, usable with /skyboost option. */
	private static final List<String> BOOL_SETTINGS = Arrays.stream(SkyBoostConfig.class.getFields())
			.filter(f -> f.getType() == boolean.class && !Modifier.isStatic(f.getModifiers()) && !f.getName().equals("enabled"))
			.map(Field::getName)
			.toList();

	private static final List<String> PRESETS = List.of("sanft", "ausgewogen", "maximal");

	@Override
	public void onInitializeClient() {
		SkyBoostConfig.load();
		RngDropFxCompat.init();
		ClientTickEvents.END_CLIENT_TICK.register(client -> RngDropFxCompat.tick());
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, context) -> dispatcher.register(
				literal("skyboost")
						.executes(SkyBoostClient::status)
						.then(literal("toggle").executes(ctx -> {
							SkyBoostConfig.INSTANCE.enabled = !SkyBoostConfig.INSTANCE.enabled;
							SkyBoostConfig.save();
							ctx.getSource().sendFeedback(Component.literal("§bSkyBoost §7" + (SkyBoostConfig.INSTANCE.enabled ? "§aan" : "§caus")));
							return 1;
						}))
						.then(literal("reload").executes(ctx -> {
							SkyBoostConfig.load();
		RngDropFxCompat.init();
		ClientTickEvents.END_CLIENT_TICK.register(client -> RngDropFxCompat.tick());
							ctx.getSource().sendFeedback(Component.literal("§bSkyBoost §7Config neu geladen."));
							return 1;
						}))
						.then(literal("reset").executes(ctx -> {
							SkyBoostConfig.INSTANCE = new SkyBoostConfig();
							SkyBoostConfig.save();
							ctx.getSource().sendFeedback(Component.literal("§bSkyBoost §7Standardwerte wiederhergestellt."));
							return 1;
						}))
						.then(literal("preset")
								.then(argument("name", StringArgumentType.word())
										.suggests((ctx, builder) -> SharedSuggestionProvider.suggest(PRESETS, builder))
										.executes(SkyBoostClient::preset)))
						.then(literal("option")
								.then(argument("option", StringArgumentType.word())
										.suggests((ctx, builder) -> SharedSuggestionProvider.suggest(BOOL_SETTINGS, builder))
										.then(argument("on", BoolArgumentType.bool())
												.executes(SkyBoostClient::option))))
						.then(literal("set")
								.then(argument("setting", StringArgumentType.word())
										.suggests((ctx, builder) -> SharedSuggestionProvider.suggest(INT_SETTINGS, builder))
										.then(argument("value", IntegerArgumentType.integer(0, 1000))
												.executes(SkyBoostClient::set))))));
		LOGGER.info("SkyBoost loaded");
	}

	private static int status(CommandContext<FabricClientCommandSource> ctx) {
		SkyBoostConfig cfg = SkyBoostConfig.INSTANCE;
		StringBuilder sb = new StringBuilder("§bSkyBoost §7(" + (cfg.enabled ? "§aan" : "§caus") + "§7) – 0 = kein Limit");
		for (String name : BOOL_SETTINGS) {
			sb.append("\n§7").append(name).append(": ").append(readBool(name) ? "§aan" : "§caus");
		}
		for (String name : INT_SETTINGS) {
			sb.append("\n§7").append(name).append(": §f").append(read(name));
		}
		sb.append("\n§7RNG Drop FX: ").append(RngDropFxCompat.isLoaded() ? "§aerkannt" : "§8nicht geladen");
		sb.append("\n§8/skyboost preset <sanft|ausgewogen|maximal> | set <einstellung> <wert> | option <name> <true|false> | toggle | reload | reset");
		ctx.getSource().sendFeedback(Component.literal(sb.toString()));
		return 1;
	}

	private static int set(CommandContext<FabricClientCommandSource> ctx) {
		String name = StringArgumentType.getString(ctx, "setting");
		int value = IntegerArgumentType.getInteger(ctx, "value");
		if (!INT_SETTINGS.contains(name)) {
			ctx.getSource().sendError(Component.literal("Unbekannte Einstellung: " + name));
			return 0;
		}
		try {
			SkyBoostConfig.class.getField(name).setInt(SkyBoostConfig.INSTANCE, value);
		} catch (ReflectiveOperationException e) {
			ctx.getSource().sendError(Component.literal("Fehler: " + e.getMessage()));
			return 0;
		}
		SkyBoostConfig.INSTANCE.clamp();
		SkyBoostConfig.save();
		ctx.getSource().sendFeedback(Component.literal("§bSkyBoost §7" + name + " = §f" + read(name)));
		return 1;
	}

	private static int preset(CommandContext<FabricClientCommandSource> ctx) {
		String name = StringArgumentType.getString(ctx, "name");
		if (!SkyBoostConfig.applyPreset(name)) {
			ctx.getSource().sendError(Component.literal("Unbekanntes Preset: " + name + " (sanft, ausgewogen, maximal)"));
			return 0;
		}
		ctx.getSource().sendFeedback(Component.literal("§bSkyBoost §7Preset §f" + name + " §7aktiv."));
		return 1;
	}

	private static int option(CommandContext<FabricClientCommandSource> ctx) {
		String name = StringArgumentType.getString(ctx, "option");
		boolean on = BoolArgumentType.getBool(ctx, "on");
		if (!BOOL_SETTINGS.contains(name)) {
			ctx.getSource().sendError(Component.literal("Unbekannte Option: " + name));
			return 0;
		}
		try {
			SkyBoostConfig.class.getField(name).setBoolean(SkyBoostConfig.INSTANCE, on);
		} catch (ReflectiveOperationException e) {
			ctx.getSource().sendError(Component.literal("Fehler: " + e.getMessage()));
			return 0;
		}
		SkyBoostConfig.save();
		ctx.getSource().sendFeedback(Component.literal("§bSkyBoost §7" + name + " " + (on ? "§aan" : "§caus")));
		return 1;
	}

	private static boolean readBool(String name) {
		try {
			return SkyBoostConfig.class.getField(name).getBoolean(SkyBoostConfig.INSTANCE);
		} catch (ReflectiveOperationException e) {
			return false;
		}
	}

	private static int read(String name) {
		try {
			return SkyBoostConfig.class.getField(name).getInt(SkyBoostConfig.INSTANCE);
		} catch (ReflectiveOperationException e) {
			return -1;
		}
	}
}
