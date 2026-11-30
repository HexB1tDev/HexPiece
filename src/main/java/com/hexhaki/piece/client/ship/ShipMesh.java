package com.hexhaki.piece.client.ship;

import com.hexhaki.piece.ship.ShipEntity;
import com.hexhaki.piece.ship.ShipGrid;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.RenderTypeHelper;
import net.minecraftforge.client.model.data.ModelData;

/**
 * 4.4.5 (the owner: "THe whole goal of this ship mod, is to avoid as much lag as possible"): a ship's faces, found once each time her
 * blocks change and drawn from that every frame. 4.3.8 drew every block of hers whole every frame (BlockRenderDispatcher.renderSingleBlock:
 * its model looked up, all six sides drawn, the faces between two of her blocks too): a big ship cost thousands of blocks' models a
 * frame. Now each block's faces are taken from its model once, a face against a neighbour of hers that hides it left out (the world's
 * own culling: a side's quads are only drawn when the block beside that side, a whole opaque cube, does not hide it: ShipGrid.exposed;
 * the side-less quads always), grouped by
 * the render type the game draws such blocks with (solid, cut-out, translucent: the entity sheets renderSingleBlock uses) and by cell
 * (one pose step a cell); her block entities (chests: drawn by their own renderer) still go through renderSingleBlock.
 */
final class ShipMesh {
    /** Her faces by render type: each cell's (x, y, z) and its quads, with their tint (r, g, b) when tinted. */
    final Map<RenderType, List<Cell>> faces = new IdentityHashMap<>();
    /** Her cells drawn by their own renderer (block entities: RenderShape.ENTITYBLOCK_ANIMATED). */
    final List<int[]> special = new ArrayList<>();
    /** 4.5.7: her cells no one outside sees into (ShipGrid.hidden: a closed hold), whose sea this client leaves as it is (ShipHold). */
    boolean[] hidden = new boolean[0];
    /** Her cells with any face drawn (whose light is kept: client/ship/ShipClient.light). */
    int[] lit = new int[0];
    /** Which of her grids it was built for (ShipEntity.gridVersion) and her grid itself. */
    int version = Integer.MIN_VALUE;
    ShipGrid grid;
    int quads;
    /** Whether her light was found for all of her cells since it was built; which quarter of them is found next. */
    boolean litOnce;
    int lightTurn;

    static final class Cell {
        final int x;
        final int y;
        final int z;
        final int index;
        final List<BakedQuad> quads = new ArrayList<>();
        final List<float[]> tints = new ArrayList<>();

        Cell(int x, int y, int z, int index) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.index = index;
        }
    }

    /** Each ship's mesh (by entity id). */
    static final Map<Integer, ShipMesh> MESHES = new java.util.HashMap<>();

    /** Her mesh, built again if her blocks changed since. */
    static ShipMesh of(ShipEntity ship) {
        ShipMesh m = MESHES.get(ship.m_19879_());
        if (m == null || m.version != ship.gridVersion || m.grid != ship.grid) {
            m = build(ship);
            MESHES.put(ship.m_19879_(), m);
        }
        return m;
    }

    /** Forgets the meshes of ships no longer near. */
    static void forget(java.util.Set<Integer> near) {
        MESHES.keySet().retainAll(near);
    }

    static ShipMesh build(ShipEntity ship) {
        ShipMesh m = new ShipMesh();
        m.version = ship.gridVersion;
        ShipGrid g = ship.grid;
        m.grid = g;
        m.hidden = ship.occludes.length == ship.palette.length ? g.hidden(ship.occludes) : new boolean[0];
        BlockRenderDispatcher blocks = Minecraft.m_91087_().m_91289_();
        RandomSource random = RandomSource.m_216335_(42L);
        Direction[] sides = Direction.values();
        List<Integer> lit = new ArrayList<>();
        for (int y = 0; y < g.sy; y++) {
            for (int z = 0; z < g.sz; z++) {
                for (int x = 0; x < g.sx; x++) {
                    int i = g.index(x, y, z);
                    int p = g.cells[i];
                    if (p == 0) {
                        continue;
                    }
                    BlockState state = ship.palette[p];
                    RenderShape shape = state.m_60799_();
                    if (shape == RenderShape.INVISIBLE) {
                        continue;
                    }
                    if (shape != RenderShape.MODEL) {
                        m.special.add(new int[] {x, y, z, i});
                        lit.add(i);
                        continue;
                    }
                    int open = g.exposed(x, y, z, ship.occludes);
                    BakedModel model = blocks.m_110910_(state);
                    // as the game draws a single block (BlockRenderDispatcher.renderSingleBlock, Forge's): each of its model's render
                    // types into the entity sheet that stands for it, every side's quads drawn with the random seeded 42
                    Cell cell = null;
                    for (RenderType rt : model.getRenderTypes(state, RandomSource.m_216335_(42L), ModelData.EMPTY)) {
                        RenderType type = RenderTypeHelper.getEntityRenderType(rt, false);
                        Cell into = null;
                        for (Direction side : sides) {
                            if ((open & 1 << side.ordinal()) == 0) {
                                continue; // against a whole opaque cube of hers
                            }
                            random.m_188584_(42L);
                            into = add(m, type, into, x, y, z, i, state, model.getQuads(state, side, random, ModelData.EMPTY, rt));
                        }
                        random.m_188584_(42L);
                        into = add(m, type, into, x, y, z, i, state, model.getQuads(state, null, random, ModelData.EMPTY, rt));
                        cell = cell != null ? cell : into;
                    }
                    if (cell != null) {
                        lit.add(i);
                    }
                }
            }
        }
        m.lit = lit.stream().mapToInt(Integer::intValue).toArray();
        return m;
    }

    /** A block's quads for one side into its cell's list (made on its first quad). */
    static Cell add(ShipMesh m, RenderType type, Cell cell, int x, int y, int z, int index, BlockState state,
        List<BakedQuad> quads) {
        if (quads == null || quads.isEmpty()) {
            return cell;
        }
        if (cell == null) {
            cell = new Cell(x, y, z, index);
            m.faces.computeIfAbsent(type, t -> new ArrayList<>()).add(cell);
        }
        float[] tint = null;
        for (BakedQuad q : quads) {
            if (q.m_111304_() && tint == null) {
                // the block's one colour, as renderSingleBlock gives every tinted quad of it (its tint 0, no world: grass's own green)
                int c = Minecraft.m_91087_().m_91298_().m_92577_(state, null, null, 0);
                tint = new float[] {(c >> 16 & 255) / 255.0F, (c >> 8 & 255) / 255.0F, (c & 255) / 255.0F};
            }
            cell.quads.add(q);
            cell.tints.add(q.m_111304_() ? tint : null);
            m.quads++;
        }
        return cell;
    }

    /** Drawn: every cached face in her frame (the pose at her grid's corner), each cell lit by the world's light at its place. */
    void draw(ShipEntity ship, PoseStack pose, MultiBufferSource buffers, int light) {
        for (Map.Entry<RenderType, List<Cell>> e : this.faces.entrySet()) {
            VertexConsumer out = buffers.m_6299_(e.getKey());
            for (Cell c : e.getValue()) {
                int lit = ship.light.length > c.index && ship.light[c.index] != 0 ? ship.light[c.index] : light;
                pose.m_85836_();
                pose.m_85837_(c.x, c.y, c.z);
                PoseStack.Pose last = pose.m_85850_();
                for (int k = 0; k < c.quads.size(); k++) {
                    float[] t = c.tints.get(k);
                    if (t == null) {
                        out.m_85987_(last, c.quads.get(k), 1.0F, 1.0F, 1.0F, lit, OverlayTexture.f_118083_);
                    } else {
                        out.m_85987_(last, c.quads.get(k), t[0], t[1], t[2], lit, OverlayTexture.f_118083_);
                    }
                }
                pose.m_85849_();
            }
        }
        BlockRenderDispatcher blocks = Minecraft.m_91087_().m_91289_();
        for (int[] c : this.special) {
            int lit = ship.light.length > c[3] && ship.light[c[3]] != 0 ? ship.light[c[3]] : light;
            pose.m_85836_();
            pose.m_85837_(c[0], c[1], c[2]);
            blocks.m_110912_(ship.palette[ship.grid.cells[c[3]]], pose, buffers, lit, OverlayTexture.f_118083_);
            pose.m_85849_();
        }
    }
}
