package com.min01.unleashed.shader;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.min01.unleashed.BossesUnleashed;

import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;

public class UnleashedShaders implements SimpleSynchronousResourceReloadListener
{
	protected static final List<ExtendedPostChain> SHADERS = new ArrayList<>();
	
	protected static ExtendedPostChain SHOCKWAVE;
	protected static ExtendedPostChain GALAXY;
	protected static ExtendedPostChain STARFIELD;
	protected static ExtendedPostChain WORMHOLE;
	protected static ExtendedPostChain BLACKHOLE;

	@Override
	public ResourceLocation getFabricId()
	{
		return new ResourceLocation(BossesUnleashed.MODID, "shaders");
	}

	@Override
	public void onResourceManagerReload(ResourceManager manager)
	{
		this.clear();
		try
		{
			init(manager);
		}
		catch (IOException e)
		{
			e.printStackTrace();
		}
	}

	public static void init(ResourceManager manager) throws IOException
	{
		SHOCKWAVE = add(new ExtendedPostChain(BossesUnleashed.MODID, "shockwave"));
		GALAXY = add(new ExtendedPostChain(BossesUnleashed.MODID, "galaxy"));
		STARFIELD = add(new ExtendedPostChain(BossesUnleashed.MODID, "starfield"));
		WORMHOLE = add(new ExtendedPostChain(BossesUnleashed.MODID, "wormhole"));
		BLACKHOLE = add(new ExtendedPostChain(BossesUnleashed.MODID, "blackhole"));
	}

	public void clear()
	{
		SHADERS.forEach(PostChain::close);
		SHADERS.clear();
		SHOCKWAVE = null;
		GALAXY = null;
		STARFIELD = null;
		WORMHOLE = null;
		BLACKHOLE = null;
	}

	public static ExtendedPostChain add(ExtendedPostChain shader)
	{
		SHADERS.add(shader);
		return shader;
	}
	
	public static ExtendedPostChain getShockwave() 
	{
		return SHOCKWAVE;
	}
	
	public static ExtendedPostChain getGalaxy() 
	{
		return GALAXY;
	}
	
	public static ExtendedPostChain getStarfield() 
	{
		return STARFIELD;
	}
	
	public static ExtendedPostChain getWormhole() 
	{
		return WORMHOLE;
	}
	
	public static ExtendedPostChain getBlackhole() 
	{
		return BLACKHOLE;
	}
}
