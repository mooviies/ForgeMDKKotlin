package com.example.examplemod

import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.Item
import net.minecraftforge.common.ForgeConfigSpec
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod
import net.minecraftforge.fml.event.config.ModConfigEvent
import net.minecraftforge.registries.ForgeRegistries

@Mod.EventBusSubscriber(modid = ExampleMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
object Config {
    private val BUILDER: ForgeConfigSpec.Builder = ForgeConfigSpec.Builder()

    private val LOG_DIRT_BLOCK: ForgeConfigSpec.BooleanValue = BUILDER
        .comment("Whether to log the dirt block on common setup")
        .define("logDirtBlock", true)

    private val MAGIC_NUMBER: ForgeConfigSpec.IntValue = BUILDER
        .comment("A magic number")
        .defineInRange("magicNumber", 42, 0, Int.MAX_VALUE)

    val MAGIC_NUMBER_INTRODUCTION: ForgeConfigSpec.ConfigValue<String> = BUILDER
        .comment("What you want the introduction message to be for the magic number")
        .define("magicNumberIntroduction", "The magic number is... ")

    // a list of strings that are treated as resource locations for items
    private val ITEM_STRINGS: ForgeConfigSpec.ConfigValue<List<out String>> = BUILDER
        .comment("A list of items to log on common setup.")
        .defineListAllowEmpty("items", listOf("minecraft:iron_ingot")) { validateItemName(it) }

    @JvmField
    val SPEC: ForgeConfigSpec = BUILDER.build()

    @JvmField
    var logDirtBlock: Boolean = true

    @JvmField
    var magicNumber: Int = 42

    @JvmField
    var magicNumberIntroduction: String = "The magic number is... "

    @JvmField
    var items: Set<Item> = emptySet()

    private fun validateItemName(obj: Any?): Boolean {
        return obj is String && ForgeRegistries.ITEMS.containsKey(ResourceLocation.parse(obj))
    }

    @SubscribeEvent
    @JvmStatic
    fun onLoad(event: ModConfigEvent) {
        logDirtBlock = LOG_DIRT_BLOCK.get()
        magicNumber = MAGIC_NUMBER.get()
        magicNumberIntroduction = MAGIC_NUMBER_INTRODUCTION.get()

        // convert the list of strings into a set of items
        items = ITEM_STRINGS.get().mapNotNull { name ->
            ForgeRegistries.ITEMS.getValue(ResourceLocation.parse(name))
        }.toSet()
    }
}
