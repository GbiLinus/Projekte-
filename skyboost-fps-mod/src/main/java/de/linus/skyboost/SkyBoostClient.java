package de.linus.skyboost;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import de.linus.skyboost.config.SkyBoostConfig;
import net.fabricmc.api.ClientModInitializer;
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

	@Override
	public void onInitializeClient() {
		SkyBoostConfig.load();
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
							ctx.getSource().sendFeedback(Component.literal("§bSkyBoost §7Config neu geladen."));
							return 1;
						}))
						.then(literal("reset").executes(ctx -> {
							SkyBoostConfig.INSTANCE = new SkyBoostConfig();
							SkyBoostConfig.save();
							ctx.getSource().sendFeedback(Component.literal("§bSkyBoost §7Standardwerte wiederhergestellt."));
							return 1;
						}))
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
		for (String name : INT_SETTINGS) {
			sb.append("\n§7").append(name).append(": §f").append(read(name));
		}
		sb.append("\n§8/skyboost set <einstellung> <wert> | toggle | reload | reset");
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

	private static int read(String name) {
		try {
			return SkyBoostConfig.class.getField(name).getInt(SkyBoostConfig.INSTANCE);
		} catch (ReflectiveOperationException e) {
			return -1;
		}
	}
}
