package com.ProyekPermainanOOP.blockblast.tray;

import com.ProyekPermainanOOP.blockblast.factory.BlockFactory;
import com.ProyekPermainanOOP.blockblast.model.Block;
import com.ProyekPermainanOOP.blockblast.model.Board;
import com.ProyekPermainanOOP.blockblast.model.GameMode;
import com.ProyekPermainanOOP.blockblast.model.SpecialTileType;
import com.badlogic.gdx.math.MathUtils;
import java.util.ArrayList;
import java.util.List;

public class BlockTray {
    public static final int TRAY_SIZE = 3;

    private final Block[] slots;
    private GameMode currentMode = GameMode.CLASSIC;

    public BlockTray() {
        this.slots = new Block[TRAY_SIZE];
        refillTray(null);
    }

    public BlockTray(Board board) {
        this.slots = new Block[TRAY_SIZE];
        refillTray(board);
    }

    public void setGameMode(GameMode mode) {
        this.currentMode = (mode != null) ? mode : GameMode.CLASSIC;
    }

    public GameMode getGameMode() {
        return currentMode;
    }

    private Block createCandidateBlock() {
        if (currentMode == GameMode.MIXED) {
            return BlockFactory.createMixedTileRandomBlock();
        }
        return BlockFactory.createRandomBlock();
    }

    public void refillTray() {
        refillTray(null);
    }

    public void refillTray(Board board) {
        float specialChance = (currentMode == GameMode.MIXED) ? 0.55f : 0.32f;

        for (int i = 0; i < TRAY_SIZE; i++) {
            Block chosen = createCandidateBlock();
            if (chosen != null && MathUtils.randomBoolean(specialChance)) {
                infuseSpecialTile(chosen);
            }
            slots[i] = chosen;
        }
    }

    private void infuseSpecialTile(Block block) {
        int[][] shape = block.getShape();
        int[][] tileGrid = block.getTileGrid();
        List<int[]> activeCells = new ArrayList<>();

        for (int r = 0; r < block.getRows(); r++) {
            for (int c = 0; c < block.getCols(); c++) {
                if (shape[r][c] == 1) {
                    activeCells.add(new int[]{r, c});
                }
            }
        }

        if (activeCells.isEmpty()) {
            return;
        }

        int[] target = activeCells.get(MathUtils.random(activeCells.size() - 1));
        int currentVal = (tileGrid[target[0]][target[1]] > 0) ? tileGrid[target[0]][target[1]] : block.getTileId();
        SpecialTileType[] specials = {
                SpecialTileType.DRAGON_VEIN,
                SpecialTileType.JADE_WILDCARD,
                SpecialTileType.TALISMAN_BOMB
        };
        SpecialTileType chosenType = specials[MathUtils.random(specials.length - 1)];
        tileGrid[target[0]][target[1]] = SpecialTileType.encode(currentVal, chosenType);
    }

    public Block[] createSlotSnapshot() {
        Block[] snapshot = new Block[TRAY_SIZE];
        for (int i = 0; i < TRAY_SIZE; i++) {
            snapshot[i] = slots[i];
        }
        return snapshot;
    }

    public void restoreSlotSnapshot(Block[] snapshot) {
        if (snapshot == null || snapshot.length != TRAY_SIZE) {
            return;
        }
        for (int i = 0; i < TRAY_SIZE; i++) {
            slots[i] = snapshot[i];
            if (slots[i] != null) {
                slots[i].setActive(true);
            }
        }
    }

    public int getSlotCount() {
        return TRAY_SIZE;
    }

    public Block getBlock(int slotIndex) {
        validateSlotIndex(slotIndex);
        return slots[slotIndex];
    }

    public boolean hasBlockAt(int slotIndex) {
        validateSlotIndex(slotIndex);
        return slots[slotIndex] != null && slots[slotIndex].isActive();
    }

    public Block takeBlock(int slotIndex) {
        validateSlotIndex(slotIndex);
        Block selected = slots[slotIndex];
        slots[slotIndex] = null;
        return selected;
    }

    public boolean consumeBlock(int slotIndex) {
        return consumeBlock(slotIndex, null);
    }

    public boolean consumeBlock(int slotIndex, Board board) {
        validateSlotIndex(slotIndex);
        if (slots[slotIndex] == null) {
            return false;
        }
        slots[slotIndex].setActive(false);
        slots[slotIndex] = null;

        if (isTrayEmpty()) {
            refillTray(board);
        }
        return true;
    }

    public boolean isTrayEmpty() {
        for (int i = 0; i < TRAY_SIZE; i++) {
            if (slots[i] != null && slots[i].isActive()) {
                return false;
            }
        }
        return true;
    }

    public boolean hasAnyValidPlacement(Board board) {
        if (board == null) {
            return false;
        }
        for (int i = 0; i < TRAY_SIZE; i++) {
            Block block = slots[i];
            if (block != null && block.isActive() && board.hasValidMove(block)) {
                return true;
            }
        }
        return false;
    }

    public void resetTray() {
        refillTray(null);
    }

    public void resetTray(Board board) {
        refillTray(board);
    }

    private void validateSlotIndex(int slotIndex) {
        if (slotIndex < 0 || slotIndex >= TRAY_SIZE) {
            throw new IllegalArgumentException("Indeks slot tray tidak valid: " + slotIndex + ". Harus antara 0 dan " + (TRAY_SIZE - 1));
        }
    }
}