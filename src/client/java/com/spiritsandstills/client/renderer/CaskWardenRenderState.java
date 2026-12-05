package com.spiritsandstills.client.renderer;

import net.minecraft.client.renderer.entity.state.EnderDragonRenderState;
import net.minecraft.client.renderer.entity.state.IronGolemRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.state.WardenRenderState;
import net.minecraft.client.renderer.entity.state.WitherRenderState;

public class CaskWardenRenderState extends LivingEntityRenderState {
	public int form = 0;
	public int glitchTicks = 0;
	public final IronGolemRenderState golemState = new IronGolemRenderState();
	public final WitherRenderState witherState = new WitherRenderState();
	public final EnderDragonRenderState dragonState = new EnderDragonRenderState();
	public final WardenRenderState wardenState = new WardenRenderState();
}
