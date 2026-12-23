package appeng.hooks;

import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

/**
 * Forge sends the packet for destroying a block to the server in creative mode even if the left-click event was
 * canceled on the client. This remembers attacks that were already handled as a click on a part or facade by
 * {@link appeng.core.sync.packets.PartLeftClickPacket} to not have the block destroyed right after.
 */
public final class HandledBlockAttackHook {

    private static final int TIMEOUT_TICKS = 5;

    private static final Map<Player, HandledAttack> HANDLED_ATTACKS = new WeakHashMap<>();

    private record HandledAttack(BlockPos pos, long gameTime) {
    }

    private HandledBlockAttackHook() {
    }

    public static void install() {
        MinecraftForge.EVENT_BUS.addListener(HandledBlockAttackHook::onLeftClickBlock);
    }

    /**
     * Must only be called on the server.
     */
    public static void markHandled(Player player, BlockPos pos) {
        if (player.getAbilities().instabuild) {
            HANDLED_ATTACKS.put(player, new HandledAttack(pos, player.level.getGameTime()));
        }
    }

    private static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        var level = event.getLevel();
        if (level.isClientSide()) {
            return;
        }

        var handled = HANDLED_ATTACKS.remove(event.getEntity());
        if (handled != null && handled.pos().equals(event.getPos())
                && level.getGameTime() - handled.gameTime() <= TIMEOUT_TICKS) {
            event.setCanceled(true);
        }
    }
}
