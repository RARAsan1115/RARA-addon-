package com.griefkit.modules;

import meteordevelopment.meteorclient.events.packets.PacketEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Categories;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.PigEntity;
import net.minecraft.entity.passive.StriderEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.VehicleMoveC2SPacket;

public class PigFly extends Module {
    public enum Mode {
        Hover,
        Climb_1_21_2_Plus
    }

    private enum Phase {
        DUMMY_STAGE,
        MOVE_STAGE,
        WAIT_ACK_STAGE
    }

    private final SettingGroup sgGeneral = settings.getDefaultGroup();
    private final SettingGroup sgTiming = settings.createGroup("Timing");

    private final Setting<Mode> mode = sgGeneral.add(new EnumSetting.Builder<Mode>()
        .name("mode")
        .description("Target behavior profile.")
        .defaultValue(Mode.Hover)
        .build()
    );

    private final Setting<Boolean> onlyPigAndStrider = sgGeneral.add(new BoolSetting.Builder()
        .name("only-pig-strider")
        .description("Only run when riding a Pig or Strider as controlling passenger.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Integer> dummyTicks = sgTiming.add(new IntSetting.Builder()
        .name("dummy-ticks")
        .description("Ticks spent building consecutive steer/look inputs before VEHICLE_MOVE.")
        .defaultValue(2)
        .min(1)
        .max(20)
        .sliderRange(1, 10)
        .build()
    );

    private final Setting<Integer> waitTrackerTicks = sgTiming.add(new IntSetting.Builder()
        .name("wait-tracker-ticks")
        .description("Extra ticks to wait for tracker update & transaction ack (1.21.2+).")
        .defaultValue(4)
        .min(0)
        .max(20)
        .sliderRange(0, 12)
        .build()
    );

    private final Setting<Integer> maxCycles = sgTiming.add(new IntSetting.Builder()
        .name("max-cycles")
        .description("Auto-disable after N cycles (0 = unlimited).")
        .defaultValue(0)
        .min(0)
        .max(500)
        .sliderRange(0, 100)
        .build()
    );

    private Phase phase = Phase.DUMMY_STAGE;
    private int stageTicks = 0;
    private int completedCycles = 0;

    public PigFly() {
        super(Categories.Movement, "pig-fly", "Manages Pig/Strider dummy input and VEHICLE_MOVE timing.");
    }

    @Override
    public void onActivate() {
        resetState();
    }

    @Override
    public void onDeactivate() {
        resetState();
    }

    private void resetState() {
        phase = Phase.DUMMY_STAGE;
        stageTicks = 0;
        completedCycles = 0;
    }

    @EventHandler
    private void onTick(TickEvent.Pre event) {
        if (mc.player == null || mc.world == null) return;

        Entity vehicle = mc.player.getVehicle();
        if (!isValidTarget(vehicle)) {
            resetState();
            return;
        }

        stageTicks++;

        switch (phase) {
            case DUMMY_STAGE -> {
                if (stageTicks >= dummyTicks.get()) {
                    phase = Phase.MOVE_STAGE;
                    stageTicks = 0;
                }
            }
            case MOVE_STAGE -> {
                sendVehicleMove(vehicle);

                if (mode.get() == Mode.Climb_1_21_2_Plus && waitTrackerTicks.get() > 0) {
                    phase = Phase.WAIT_ACK_STAGE;
                    stageTicks = 0;
                } else {
                    finishCycle();
                }
            }
            case WAIT_ACK_STAGE -> {
                if (stageTicks >= waitTrackerTicks.get()) {
                    phase = Phase.DUMMY_STAGE;
                    stageTicks = 0;
                }
            }
        }
    }

    @EventHandler
    private void onPacketSend(PacketEvent.Send event) {
        if (mc.player == null || !isValidTarget(mc.player.getVehicle())) return;

        Packet<?> packet = event.packet;

        if (packet instanceof VehicleMoveC2SPacket && phase == Phase.DUMMY_STAGE) {
            event.cancel();
        }
    }

    private void sendVehicleMove(Entity vehicle) {
        if (mc.getNetworkHandler() == null) return;

        if (mode.get() == Mode.Hover) {
            vehicle.setVelocity(vehicle.getVelocity().x, 0.0, vehicle.getVelocity().z);
        }

        //? if >=1.21.11 {
        mc.getNetworkHandler().sendPacket(VehicleMoveC2SPacket.fromVehicle(vehicle));
        //?} else {
        /*mc.getNetworkHandler().sendPacket(new VehicleMoveC2SPacket(vehicle));
        *///?}
    }

    private void finishCycle() {
        completedCycles++;
        if (maxCycles.get() > 0 && completedCycles >= maxCycles.get()) {
            toggle();
            return;
        }
        phase = Phase.DUMMY_STAGE;
        stageTicks = 0;
    }

    private boolean isValidTarget(Entity vehicle) {
        if (vehicle == null) return false;
        Entity firstPassenger = vehicle.getFirstPassenger();
        if (firstPassenger != mc.player) return false;

        if (!onlyPigAndStrider.get()) return true;
        return vehicle instanceof PigEntity || vehicle instanceof StriderEntity;
    }
}
