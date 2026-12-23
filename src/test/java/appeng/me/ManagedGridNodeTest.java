package appeng.me;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;

class ManagedGridNodeTest extends AbstractGridNodeTest {
    private final Object owner = new Object();

    /**
     * Minecraft may save a block entity between loading its data and creating its grid node (i.e. when promoting
     * proto-chunks). The data read earlier must not get lost in that case (PR #8782).
     */
    @Test
    void testDataSurvivesSaveBeforeNodeCreation() {
        var precursorNode = new ManagedGridNode(owner, listener);
        precursorNode.create(level, BlockPos.ZERO);
        ((GridNode) precursorNode.getNode()).setOwningPlayerId(42);
        var savedNode = new CompoundTag();
        precursorNode.saveToNBT(savedNode);
        precursorNode.destroy();

        // Load, then save again before the node exists
        var mgn1 = new ManagedGridNode(owner, listener);
        mgn1.loadFromNBT(savedNode);
        var intermediate = new CompoundTag();
        mgn1.saveToNBT(intermediate);

        // Load the intermediate save into a fresh node
        var mgn2 = new ManagedGridNode(owner, listener);
        mgn2.loadFromNBT(intermediate);
        mgn2.create(level, BlockPos.ZERO);

        assertThat(mgn2.getNode().getOwningPlayerId()).isEqualTo(42);
    }
}
