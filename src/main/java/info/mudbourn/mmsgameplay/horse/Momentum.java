package info.mudbourn.mmsgameplay.horse;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Input;

public final class Momentum {

    private static final double LOSS = 1.0D / 20.0D;

    private final double gain;

    private final double taper;

    private double amount;

    public Momentum(int rampTicks, double taper) {
        this.gain = 1.0D / rampTicks;
        this.taper = taper;
    }

    public static boolean isUrged(ServerPlayer rider) {
        Input input = rider.getLastClientInput();
        boolean moving = input.forward()
            || input.backward()
            || input.left()
            || input.right();

        return input.sprint() && moving;
    }

    public void update(boolean urged) {
        amount = Mth.clamp(
            urged ? raised() : amount - LOSS,
            0.0D,
            1.0D
        );
    }

    public void reset() {
        amount = 0.0D;
    }

    public double between(double slow, double fast) {
        return Mth.lerp(
            amount,
            slow,
            fast
        );
    }

    private double raised() {
        double remaining = Math.pow(
            1.0D - amount,
            1.0D / taper
        );

        return 1.0D - Math.pow(
            Math.max(0.0D, remaining - gain),
            taper
        );
    }
}
