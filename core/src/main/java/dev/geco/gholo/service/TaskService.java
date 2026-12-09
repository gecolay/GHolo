package dev.geco.gholo.service;

import dev.geco.gholo.GHoloMain;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.scheduler.BukkitRunnable;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

public class TaskService {

    private final GHoloMain gHoloMain;
    private final HashMap<UUID, Object> tasks = new HashMap<>();

    public TaskService(GHoloMain gHoloMain) {
        this.gHoloMain = gHoloMain;
    }

    public List<UUID> getTasks() { return new ArrayList<>(tasks.keySet()); }

    public void run(@NotNull Runnable runnable) { run(runnable, true, null, null); }

    public void run(@NotNull Runnable runnable, boolean sync) { run(runnable, sync, null, null); }

    public void run(@NotNull Runnable runnable, @Nullable Entity entity) { run(runnable, true, entity, null); }

    public void run(@NotNull Runnable runnable, boolean sync, @Nullable Entity entity) { run(runnable, sync, entity, null); }

    public void run(@NotNull Runnable runnable, @Nullable Location location) { run(runnable, true, null, location); }

    public void run(@NotNull Runnable runnable, boolean sync, @Nullable Location location) { run(runnable, sync, null, location); }

    private void run(@NotNull Runnable runnable, boolean sync, @Nullable Entity entity, @Nullable Location location) {
        if(!gHoloMain.isEnabled()) return;
        if(gHoloMain.supportsTaskFeature()) {
            if(entity != null) entity.getScheduler().run(gHoloMain, scheduledTask -> runnable.run(), null);
            else if(location != null) Bukkit.getRegionScheduler().run(gHoloMain, location, scheduledTask -> runnable.run());
            else if(sync) Bukkit.getGlobalRegionScheduler().run(gHoloMain, scheduledTask -> runnable.run());
            else Bukkit.getAsyncScheduler().runNow(gHoloMain, scheduledTask -> runnable.run());
        } else {
            if(sync) new BukkitRunnable() { public void run() { runnable.run(); } }.runTask(gHoloMain);
            else new BukkitRunnable() { public void run() { runnable.run(); } }.runTaskAsynchronously(gHoloMain);
        }
    }

    public void runDelayed(@NotNull Runnable runnable, long ticks) { runDelayed(runnable, true, null, null, ticks); }

    public void runDelayed(@NotNull Runnable runnable, boolean sync, long ticks) { runDelayed(runnable, sync, null, null, ticks); }

    public void runDelayed(@NotNull Runnable runnable, @Nullable Entity entity, long ticks) { runDelayed(runnable, true, entity, null, ticks); }

    public void runDelayed(@NotNull Runnable runnable, boolean sync, @Nullable Entity entity, long ticks) { runDelayed(runnable, sync, entity, null, ticks); }

    public void runDelayed(@NotNull Runnable runnable, @Nullable Location location, long ticks) { runDelayed(runnable, true, null, location, ticks); }

    public void runDelayed(@NotNull Runnable runnable, boolean sync, @Nullable Location location, long ticks) { runDelayed(runnable, sync, null, location, ticks); }

    private void runDelayed(@NotNull Runnable runnable, boolean sync, @Nullable Entity entity, @Nullable Location location, long ticks) {
        if(!gHoloMain.isEnabled()) return;
        if(gHoloMain.supportsTaskFeature()) {
            if(ticks <= 0) {
                run(runnable, sync, entity, location);
                return;
            }
            if(entity != null) entity.getScheduler().runDelayed(gHoloMain, scheduledTask -> runnable.run(), null, ticks);
            else if(location != null) Bukkit.getRegionScheduler().runDelayed(gHoloMain, location, scheduledTask -> runnable.run(), ticks);
            else if(sync) Bukkit.getGlobalRegionScheduler().runDelayed(gHoloMain, scheduledTask -> runnable.run(), ticks);
            else Bukkit.getAsyncScheduler().runDelayed(gHoloMain, scheduledTask -> runnable.run(), ticks * 50, TimeUnit.MILLISECONDS);
        } else {
            if(sync) new BukkitRunnable() { public void run() { runnable.run(); } }.runTaskLater(gHoloMain, ticks);
            else new BukkitRunnable() { public void run() { runnable.run(); } }.runTaskLaterAsynchronously(gHoloMain, ticks);
        }
    }

    public @Nullable UUID runAtFixedRate(@NotNull Runnable runnable, long delayTicks, long ticks) { return runAtFixedRate(runnable, true, null, null, delayTicks, ticks); }

    public @Nullable UUID runAtFixedRate(@NotNull Runnable runnable, boolean sync, long delayTicks, long ticks) { return runAtFixedRate(runnable, sync, null, null, delayTicks, ticks); }

    public @Nullable UUID runAtFixedRate(@NotNull Runnable runnable, @Nullable Entity entity, long delayTicks, long ticks) { return runAtFixedRate(runnable, true, entity, null, delayTicks, ticks); }

    public @Nullable UUID runAtFixedRate(@NotNull Runnable runnable, boolean sync, @Nullable Entity entity, long delayTicks, long ticks) { return runAtFixedRate(runnable, sync, entity, null, delayTicks, ticks); }

    public @Nullable UUID runAtFixedRate(@NotNull Runnable runnable, @Nullable Location location, long delayTicks, long ticks) { return runAtFixedRate(runnable, true, null, location, delayTicks, ticks); }

    public @Nullable UUID runAtFixedRate(@NotNull Runnable runnable, boolean sync, @Nullable Location location, long delayTicks, long ticks) { return runAtFixedRate(runnable, sync, null, location, delayTicks, ticks); }

    private @Nullable UUID runAtFixedRate(@NotNull Runnable runnable, boolean sync, @Nullable Entity entity, @Nullable Location location, long delayTicks, long ticks) {
        if(!gHoloMain.isEnabled()) return null;
        UUID taskId = UUID.randomUUID();
        if(gHoloMain.supportsTaskFeature()) {
            ScheduledTask task;
            if(entity != null) {
                task = entity.getScheduler().runAtFixedRate(gHoloMain, scheduledTask -> runnable.run(), null, delayTicks <= 0 ? 1 : delayTicks, ticks <= 0 ? 1 : ticks);
                if(task == null) return null;
            }
            else if(location != null) task = Bukkit.getRegionScheduler().runAtFixedRate(gHoloMain, location, scheduledTask -> runnable.run(), delayTicks <= 0 ? 1 : delayTicks, ticks <= 0 ? 1 : ticks);
            else if(sync) task = Bukkit.getGlobalRegionScheduler().runAtFixedRate(gHoloMain, scheduledTask -> runnable.run(), delayTicks <= 0 ? 1 : delayTicks, ticks <= 0 ? 1 : ticks);
            else task = Bukkit.getAsyncScheduler().runAtFixedRate(gHoloMain, scheduledTask -> runnable.run(), delayTicks <= 0 ? 1 : delayTicks * 50, (ticks <= 0 ? 1 : ticks) * 50, TimeUnit.MILLISECONDS);
            tasks.put(taskId, task);
        } else {
            BukkitRunnable task = new BukkitRunnable() { public void run() { runnable.run(); } };
            tasks.put(taskId, task);
            if(sync) task.runTaskTimer(gHoloMain, delayTicks, ticks);
            else task.runTaskTimerAsynchronously(gHoloMain, delayTicks, ticks);
        }
        return taskId;
    }

    public void cancel(@Nullable UUID taskId) {
        if(!tasks.containsKey(taskId)) return;
        Object task = tasks.get(taskId);
        if(task instanceof BukkitRunnable) ((BukkitRunnable) task).cancel();
        else ((ScheduledTask) task).cancel();
        tasks.remove(taskId);
    }

}
