package baritone.api.process;
import net.minecraft.world.level.block.Block;
public interface IMineProcess {
    boolean isActive();
    void mine(Block... blocks);
    void cancel();
}
