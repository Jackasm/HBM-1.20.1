package com.hbm.render.tileentity;

import com.hbm.tileentity.network.TileEntityCraneExtractor;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/** Матрица граней extractor из 1.7.10: семейство текстур crane_out*. */
public class RenderCraneExtractor extends RenderCraneDirectional<TileEntityCraneExtractor> {

    public RenderCraneExtractor(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override protected String top() { return "crane_top"; }
    @Override protected String side() { return "crane_side"; }
    @Override protected String in() { return "crane_out"; }
    @Override protected String sideIn() { return "crane_side_out"; }
    @Override protected String out() { return "crane_in"; }
    @Override protected String sideOut() { return "crane_side_in"; }
    @Override protected String directional() { return "crane_out_top"; }
    @Override protected String directionalUp() { return "crane_out_side_up"; }
    @Override protected String directionalDown() { return "crane_out_side_down"; }
    @Override protected String directionalTurnLeft() { return "crane_out_top_left"; }
    @Override protected String directionalTurnRight() { return "crane_out_top_right"; }
    @Override protected String sideLeftTurnUp() { return "crane_out_side_left_turn_up"; }
    @Override protected String sideRightTurnUp() { return "crane_out_side_right_turn_up"; }
    @Override protected String sideLeftTurnDown() { return "crane_out_side_left_turn_down"; }
    @Override protected String sideRightTurnDown() { return "crane_out_side_right_turn_down"; }
    @Override protected String sideUpTurnLeft() { return "crane_out_side_up_turn_left"; }
    @Override protected String sideUpTurnRight() { return "crane_out_side_up_turn_right"; }
    @Override protected String sideDownTurnLeft() { return "crane_out_side_down_turn_left"; }
    @Override protected String sideDownTurnRight() { return "crane_out_side_down_turn_right"; }
}
