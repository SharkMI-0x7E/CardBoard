/**
 * CardboardPowered - Bukkit/Spigot for Fabric
 * Copyright (C) 2020-2026 CardboardPowered.org and contributors
 *
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; either version 3 of the License, or (at your
 * option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU Lesser
 * General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License along with
 * this program; if not, write to the Free Software Foundation, Inc., 51 Franklin
 * Street, Fifth Floor, Boston, MA 02110-1301, USA.
 */
package org.cardboardpowered.egg;

import java.util.Random;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.core.Appender;
import org.apache.logging.log4j.core.appender.AbstractAppender;
import org.apache.logging.log4j.core.Filter;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.LoggerContext;
import org.apache.logging.log4j.core.config.Configuration;
import org.apache.logging.log4j.core.config.LoggerConfig;
import org.apache.logging.log4j.core.config.Property;
import org.cardboardpowered.CardboardConfig;
import org.cardboardpowered.CardboardMod;

/**
 * Easter egg 2: a small (10-15%) quip appended after a real ERROR-level log,
 * so a genuine failure is never hidden or softened (design doc 5.2).
 *
 * <p>The quip is emitted at INFO level through the normal logger, which means
 * it cannot re-trigger this appender (we only react to ERROR+). The whole
 * reaction is wrapped so it can never throw and mask the original error.
 */
public class EggErrorAppender extends AbstractAppender {

    // 15% (upper bound of the 10-15% design range).
    private static final int PROBABILITY = 15;
    private static final Random RANDOM = new Random();
    private static final String[][] QUIPS = {
        {"[cardboard]\uff08\u4e0a\u9762\u7684\u62a5\u9519\u662f\u771f\u7684\uff0c\u8fd9\u53e5\u7eaf\u5c5e\u6211\u5634\u8d26\uff09",
            "[cardboard] (the error above is real; this line is just me being annoying)"},
        {"[cardboard] \u62a5\u9519\u662f\u771f\u7684\u3002\u6211\u53ea\u662f\u60f3\u5728\u4f60\u4fee\u5b83\u7684\u65f6\u5019\u966a\u4f60\u804a\u4e24\u53e5\u3002",
            "[cardboard] The error is real. I just wanted to keep you company while you fix it."},
        {"[cardboard] \u522b\u5173\u65e5\u5fd7\u3002\u4e0a\u9762\u90a3\u4e2a\u662f\u771f\u7684\u3002\u8fd9\u53e5\u4e0d\u662f\u3002",
            "[cardboard] Don't close the log. That one above is real. This line isn't."},
        {"[cardboard] \u9519\u8bef\u5806\u6808\u662f\u771f\u7684\uff0c\u6211\u7684\u5b58\u5728\u662f\u5047\u7684\u3002\u8bf7\u4ee5\u771f\u9519\u8bef\u4e3a\u51c6\u3002",
            "[cardboard] The stack trace is real. My existence is not. Please refer to the real error."},
        {"[cardboard] \u4e0a\u9762\u662f\u771f\u7684\u5d29\u4e86\u3002\u6211\u53ea\u662f\u5d29\u5f97\u6bd4\u8f83\u6709\u9ed1\u8c6a\u611f\u3002",
            "[cardboard] Something above genuinely broke. I just broke with more humor."},
        {"[cardboard] \u8bf7\u4fee\u4e0a\u9762\u7684\u3002\u6211\u8fd9\u53e5\u8bdd\u4e0d\u4fee\u4e5f\u884c\u3002",
            "[cardboard] Please fix the one above. This line is optional."},
        {"[cardboard] \u4e0a\u9762\u90a3\u6bb5\u662f\u771f\u9519\u8bef\u3002\u8fd9\u6bb5\u662f Cardboard \u5728\u6478\u9c7c\u3002",
            "[cardboard] That block above is a real error. This line is Cardboard slacking off."},
        {"[cardboard] \u6211\u53d1\u8a93\u4e0a\u9762\u7684\u62a5\u9519\u662f\u771f\u7684\u3002\u8fd9\u53e5\u6211\u53d1\u8a93\u662f\u5047\u7684\u3002",
            "[cardboard] I swear the error above is real. This line, I swear, is fake."}
    };
    private static final ThreadLocal<Boolean> IN_APPEND = ThreadLocal.withInitial(() -> Boolean.FALSE);

    protected EggErrorAppender(String name, Filter filter) {
        super(name, filter, null, true, Property.EMPTY_ARRAY);
    }

    @Override
    public void append(LogEvent event) {
        if (!event.getLevel().isMoreSpecificThan(Level.ERROR)) {
            return;
        }
        if (IN_APPEND.get()) {
            return; // re-entrancy guard
        }
        IN_APPEND.set(Boolean.TRUE);
        try {
            if (RANDOM.nextInt(100) < PROBABILITY) {
                String[] q = QUIPS[RANDOM.nextInt(QUIPS.length)];
                // INFO level: never re-triggers this appender, and never hides the error.
                CardboardMod.LOGGER.info(q[0]);
                CardboardMod.LOGGER.info(q[1]);
            }
        } catch (Throwable ignored) {
            // Must never throw; must never mask the original error.
        } finally {
            IN_APPEND.set(Boolean.FALSE);
        }
    }

    /** Idempotently register this appender on the root logger. Safe to call repeatedly. */
    public static synchronized void register() {
        if (!CardboardConfig.EASTER_EGGS) {
            return; // eggs disabled; do not attach the error-quip appender
        }
        try {
            LoggerContext ctx = (LoggerContext) LogManager.getContext(false);
            Configuration conf = ctx.getConfiguration();
            if (conf.getAppender("CardboardEggErrorAppender") != null) {
                return; // already present (survives reconfiguration)
            }
            EggErrorAppender appender = new EggErrorAppender("CardboardEggErrorAppender", null);
            appender.start();
            conf.addAppender(appender);
            LoggerConfig root = conf.getLoggerConfig(LogManager.ROOT_LOGGER_NAME);
            root.addAppender(appender, null, null);
            ctx.updateLoggers(conf);
        } catch (Throwable ignored) {
            // Registration failure must not break the server.
        }
    }
}
