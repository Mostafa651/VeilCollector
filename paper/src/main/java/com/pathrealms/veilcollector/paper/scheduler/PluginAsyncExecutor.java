// SPDX-License-Identifier: AGPL-3.0-only
package com.pathrealms.veilcollector.paper.scheduler;

import java.util.concurrent.Phaser;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;

/**
 * Dispatches async tasks using Paper/Folia's {@code AsyncScheduler} when present,
 * falling back to Bukkit's async scheduler on Spigot/CraftBukkit.
 */
public final class PluginAsyncExecutor {
    private final Plugin plugin;
    private final Phaser inFlightTasks = new Phaser(1);

    public PluginAsyncExecutor(Plugin plugin) {
        this.plugin = plugin;
    }

    public void runAsync(Runnable task) {
        if (!plugin.isEnabled()) {
            task.run();
            return;
        }
        inFlightTasks.register();
        try {
            if (!scheduleViaAsyncScheduler(task)) {
                scheduleViaBukkitScheduler(task);
            }
        } catch (RuntimeException | Error throwable) {
            inFlightTasks.arriveAndDeregister();
            throw throwable;
        }
    }

    /**
     * Waits briefly during plugin shutdown so pending async writes finish cleanly.
     */
    public void awaitPending(long timeoutMillis) {
        int phase = inFlightTasks.arrive();
        try {
            inFlightTasks.awaitAdvanceInterruptibly(phase, timeoutMillis, TimeUnit.MILLISECONDS);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        } catch (TimeoutException ignored) {
            // Allow shutdown to proceed if disk I/O exceeded timeout.
        }
    }

    private boolean scheduleViaAsyncScheduler(Runnable task) {
        try {
            Bukkit.getAsyncScheduler().runNow(plugin, scheduledTask -> executeTracked(task));
            return true;
        } catch (LinkageError | UnsupportedOperationException ignored) {
            return false;
        }
    }

    @SuppressWarnings("deprecation")
    private void scheduleViaBukkitScheduler(Runnable task) {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> executeTracked(task));
    }

    private void executeTracked(Runnable task) {
        try {
            task.run();
        } finally {
            inFlightTasks.arriveAndDeregister();
        }
    }
}
