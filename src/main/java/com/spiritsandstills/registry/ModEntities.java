package com.spiritsandstills.registry;

import com.spiritsandstills.SpiritsAndStillsMod;
import com.spiritsandstills.entity.CaskWardenEntity;
import com.spiritsandstills.entity.FermentSlimeEntity;
import com.spiritsandstills.entity.MolotovProjectileEntity;
import com.spiritsandstills.entity.SpiritWraithEntity;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Vex;

public final class ModEntities {
	public static final EntityType<FermentSlimeEntity> FERMENT_SLIME = register(
			"ferment_slime",
			EntityType.Builder.of(FermentSlimeEntity::new, MobCategory.MONSTER)
					.sized(0.52f, 0.52f)
					.eyeHeight(0.325f)
					.clientTrackingRange(10)
	);

	public static final EntityType<SpiritWraithEntity> SPIRIT_WRAITH = register(
			"spirit_wraith",
			EntityType.Builder.of(SpiritWraithEntity::new, MobCategory.MONSTER)
					.fireImmune()
					.sized(0.4f, 0.8f)
					.eyeHeight(0.52f)
					.clientTrackingRange(8)
	);

	public static final EntityType<CaskWardenEntity> CASK_WARDEN = register(
			"cask_warden",
			EntityType.Builder.of(CaskWardenEntity::new, MobCategory.MONSTER)
					.fireImmune()
					.sized(1.4f, 2.7f)
					.clientTrackingRange(12)
	);

	public static final EntityType<MolotovProjectileEntity> MOLOTOV = register(
			"molotov_cocktail",
			EntityType.Builder.<MolotovProjectileEntity>of(MolotovProjectileEntity::new, MobCategory.MISC)
					.sized(0.25f, 0.25f)
					.clientTrackingRange(4)
					.updateInterval(10)
	);

	private ModEntities() {
	}

	private static <T extends Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
		Identifier id = Identifier.fromNamespaceAndPath(SpiritsAndStillsMod.MOD_ID, name);
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, id);
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
	}

	public static void register() {
		FabricDefaultAttributeRegistry.register(FERMENT_SLIME, Monster.createMonsterAttributes());
		FabricDefaultAttributeRegistry.register(SPIRIT_WRAITH, Vex.createAttributes());
		FabricDefaultAttributeRegistry.register(CASK_WARDEN, CaskWardenEntity.createWardenAttributes());
	}
}
