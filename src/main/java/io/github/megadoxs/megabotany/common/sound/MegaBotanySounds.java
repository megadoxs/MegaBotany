package io.github.megadoxs.megabotany.common.sound;

import io.github.megadoxs.megabotany.common.MegaBotany;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class MegaBotanySounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, MegaBotany.MOD_ID);

    public static final RegistryObject<SoundEvent> MANA_REFINER_FORMS = registerSoundEvents("mana_refiner_forms");
    public static final RegistryObject<SoundEvent> MANA_REFINER_FADES = registerSoundEvents("mana_refiner_fades");
    public static final RegistryObject<SoundEvent> RUNIC_UPGRADE_ADDED = registerSoundEvents("runic_upgrade_added");
    public static final RegistryObject<SoundEvent> RUNIC_UPGRADE_MAXED = registerSoundEvents("runic_upgrade_maxed");

    private static RegistryObject<SoundEvent> registerSoundEvents(String name) {
        return SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(MegaBotany.MOD_ID, name)));
    }

    public static void register(IEventBus eventBus) {
        SOUND_EVENTS.register(eventBus);
    }
}
