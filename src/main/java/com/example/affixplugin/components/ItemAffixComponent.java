package com.example.affixplugin.components;

import com.example.affixplugin.enums.AffixType;
import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.component.Component;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

public class ItemAffixComponent implements Component<EntityStore> {
    public static final BuilderCodec<ItemAffixComponent> CODEC = BuilderCodec
        .builder(ItemAffixComponent.class, ItemAffixComponent::new)
        .append(new KeyedCodec<>("AffixType", Codec.STRING),
            (c, v) -> c.affixType = v,
            c -> c.affixType)
        .add()
        .append(new KeyedCodec<>("DamageMultiplier", Codec.FLOAT),
            (c, v) -> c.damageMultiplier = v,
            c -> c.damageMultiplier)
        .add()
        .append(new KeyedCodec<>("MiningSpeedMultiplier", Codec.FLOAT),
            (c, v) -> c.miningSpeedMultiplier = v,
            c -> c.miningSpeedMultiplier)
        .add()
        .append(new KeyedCodec<>("DurabilityMultiplier", Codec.FLOAT),
            (c, v) -> c.durabilityMultiplier = v,
            c -> c.durabilityMultiplier)
        .add()
        .append(new KeyedCodec<>("DamageTakenMultiplier", Codec.FLOAT),
            (c, v) -> c.damageTakenMultiplier = v,
            c -> c.damageTakenMultiplier)
        .add()
        .append(new KeyedCodec<>("StaminaDrainMultiplier", Codec.FLOAT),
            (c, v) -> c.staminaDrainMultiplier = v,
            c -> c.staminaDrainMultiplier)
        .add()
        .append(new KeyedCodec<>("AppliedTimestamp", Codec.LONG),
            (c, v) -> c.appliedTimestamp = v,
            c -> c.appliedTimestamp)
        .add()
        .build();

    private String affixType = AffixType.SHARP.name();
    private float damageMultiplier = 1.0f;
    private float miningSpeedMultiplier = 1.0f;
    private float durabilityMultiplier = 1.0f;
    private float damageTakenMultiplier = 1.0f;
    private float staminaDrainMultiplier = 1.0f;
    private long appliedTimestamp = 0L;

    public static ItemAffixComponent fromAffixType(AffixType affixType) {
        ItemAffixComponent component = new ItemAffixComponent();
        component.affixType = affixType.name();
        component.damageMultiplier = affixType.getDamageMultiplier();
        component.miningSpeedMultiplier = affixType.getMiningSpeedMultiplier();
        component.durabilityMultiplier = affixType.getDurabilityMultiplier();
        component.damageTakenMultiplier = affixType.getDamageTakenMultiplier();
        component.staminaDrainMultiplier = affixType.getStaminaDrainMultiplier();
        component.appliedTimestamp = System.currentTimeMillis();
        return component;
    }

    public AffixType getAffixTypeEnum() {
        return AffixType.valueOf(affixType);
    }

    public String getAffixType() {
        return affixType;
    }

    public float getDamageMultiplier() {
        return damageMultiplier;
    }

    public float getDurabilityMultiplier() {
        return durabilityMultiplier;
    }

    public float getMiningSpeedMultiplier() {
        return miningSpeedMultiplier;
    }

    public long getAppliedTimestamp() {
        return appliedTimestamp;
    }

    public float getDamageTakenMultiplier() {
        return damageTakenMultiplier;
    }

    public float getStaminaDrainMultiplier() {
        return staminaDrainMultiplier;
    }

    @Override
    public ItemAffixComponent clone() {
        ItemAffixComponent copy = new ItemAffixComponent();
        copy.affixType = this.affixType;
        copy.damageMultiplier = this.damageMultiplier;
        copy.miningSpeedMultiplier = this.miningSpeedMultiplier;
        copy.durabilityMultiplier = this.durabilityMultiplier;
        copy.damageTakenMultiplier = this.damageTakenMultiplier;
        copy.staminaDrainMultiplier = this.staminaDrainMultiplier;
        copy.appliedTimestamp = this.appliedTimestamp;
        return copy;
    }
}
