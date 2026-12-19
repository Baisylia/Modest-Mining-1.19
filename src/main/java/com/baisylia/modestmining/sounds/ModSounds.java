package com.baisylia.modestmining.sounds;

import com.baisylia.modestmining.ModestMining;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(Registries.SOUND_EVENT, ModestMining.MOD_ID);

    public static final DeferredHolder<SoundEvent, SoundEvent> FORGE_CRACKLE = SOUND_EVENTS.register("oven_crackle",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(ModestMining.MOD_ID, "block.forge.crackle")));

    public static final DeferredHolder<SoundEvent, SoundEvent> JAVELIN_THROW = SOUND_EVENTS.register("javelin_throw",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(ModestMining.MOD_ID, "item.javelin.throw")));

    public static final DeferredHolder<SoundEvent, SoundEvent> JAVELIN_THROW_CRUDE = SOUND_EVENTS.register("javelin_throw_crude",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(ModestMining.MOD_ID, "item.javelin.throw_crude")));

    public static final DeferredHolder<SoundEvent, SoundEvent> JAVELIN_HIT_GROUND = SOUND_EVENTS.register("javelin_hit_ground",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(ModestMining.MOD_ID, "item.javelin.hit_ground")));

    public static final DeferredHolder<SoundEvent, SoundEvent> JAVELIN_HIT_GROUND_CRUDE = SOUND_EVENTS.register("javelin_hit_ground_crude",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(ModestMining.MOD_ID, "item.javelin.hit_ground_crude")));

    public static final DeferredHolder<SoundEvent, SoundEvent> JAVELIN_HIT = SOUND_EVENTS.register("javelin_hit",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(ModestMining.MOD_ID, "item.javelin.hit")));

    public static final DeferredHolder<SoundEvent, SoundEvent> JAVELIN_RETURN = SOUND_EVENTS.register("javelin_return",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(ModestMining.MOD_ID, "item.javelin.return")));

    public static final DeferredHolder<SoundEvent, SoundEvent> CRITICAL_PIERCE = SOUND_EVENTS.register("critical_pierce",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(ModestMining.MOD_ID, "item.critical_pierce")));

    public static final DeferredHolder<SoundEvent, SoundEvent> LEAD_GOLEM_AMBIENT = SOUND_EVENTS.register("lead_golem_ambient",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(ModestMining.MOD_ID, "entity.lead_golem.ambient")));

    public static final DeferredHolder<SoundEvent, SoundEvent> LEAD_GOLEM_HURT = SOUND_EVENTS.register("lead_golem_hurt",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(ModestMining.MOD_ID, "entity.lead_golem.hurt")));

    public static final DeferredHolder<SoundEvent, SoundEvent> LEAD_GOLEM_DEATH = SOUND_EVENTS.register("lead_golem_death",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(ModestMining.MOD_ID, "entity.lead_golem.death")));

    public static final DeferredHolder<SoundEvent, SoundEvent> LEAD_GOLEM_STEP = SOUND_EVENTS.register("lead_golem_step",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(ModestMining.MOD_ID, "entity.lead_golem.step")));

    public static final DeferredHolder<SoundEvent, SoundEvent> LEAD_GOLEM_DAMAGE = SOUND_EVENTS.register("lead_golem_damage",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(ModestMining.MOD_ID, "entity.lead_golem.damage")));

    public static final DeferredHolder<SoundEvent, SoundEvent> LEAD_GOLEM_REPAIR = SOUND_EVENTS.register("lead_golem_repair",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(ModestMining.MOD_ID, "entity.lead_golem.repair")));

    public static void register(IEventBus eventBus) {
        SOUND_EVENTS.register(eventBus);
    }
}