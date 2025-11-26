package com.example.examplemod

import com.mojang.logging.LogUtils
import net.minecraft.client.Minecraft
import net.minecraft.core.registries.Registries
import net.minecraft.world.food.FoodProperties
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.CreativeModeTab
import net.minecraft.world.item.CreativeModeTabs
import net.minecraft.world.item.Item
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockBehaviour
import net.minecraft.world.level.material.MapColor
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.common.MinecraftForge
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent
import net.minecraftforge.event.server.ServerStartingEvent
import net.minecraftforge.eventbus.api.IEventBus
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod
import net.minecraftforge.fml.config.ModConfig
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext
import net.minecraftforge.registries.DeferredRegister
import net.minecraftforge.registries.ForgeRegistries
import net.minecraftforge.registries.RegistryObject

@Mod(ExampleMod.MODID)
class ExampleMod(context: FMLJavaModLoadingContext) {

    init {
        val modEventBus: IEventBus = context.modEventBus

        // Register the commonSetup method for modloading
        modEventBus.addListener(this::commonSetup)

        // Register the Deferred Registers to the mod event bus
        BLOCKS.register(modEventBus)
        ITEMS.register(modEventBus)
        CREATIVE_MODE_TABS.register(modEventBus)

        // Register ourselves for server and other game events we are interested in
        MinecraftForge.EVENT_BUS.register(this)

        // Register the item to a creative tab
        modEventBus.addListener(this::addCreative)

        // Register our mod's ForgeConfigSpec so that Forge can create and load the config file for us
        context.registerConfig(ModConfig.Type.COMMON, Config.SPEC)
    }

    private fun commonSetup(event: FMLCommonSetupEvent) {
        LOGGER.info("HELLO FROM COMMON SETUP")

        if (Config.logDirtBlock)
            LOGGER.info("DIRT BLOCK >> {}", ForgeRegistries.BLOCKS.getKey(Blocks.DIRT))

        LOGGER.info(Config.magicNumberIntroduction + Config.magicNumber)

        Config.items.forEach { item -> LOGGER.info("ITEM >> {}", item.toString()) }
    }

    // Add the example block item to the building blocks tab
    private fun addCreative(event: BuildCreativeModeTabContentsEvent) {
        if (event.tabKey === CreativeModeTabs.BUILDING_BLOCKS) {
            event.accept(EXAMPLE_BLOCK_ITEM)
        }
    }

    // You can use SubscribeEvent and let the Event Bus discover methods to call
    @SubscribeEvent
    fun onServerStarting(event: ServerStartingEvent) {
        // Do something when the server starts
        LOGGER.info("HELLO from server starting")
    }

    companion object {
        // Define mod id in a common place for everything to reference
        const val MODID: String = "examplemod"

        // Directly reference a slf4j logger
        @JvmField
        val LOGGER = LogUtils.getLogger()

        // Create a Deferred Register to hold Blocks which will all be registered under the "examplemod" namespace
        @JvmField
        val BLOCKS: DeferredRegister<Block> = DeferredRegister.create(ForgeRegistries.BLOCKS, MODID)

        // Create a Deferred Register to hold Items which will all be registered under the "examplemod" namespace
        @JvmField
        val ITEMS: DeferredRegister<Item> = DeferredRegister.create(ForgeRegistries.ITEMS, MODID)

        // Create a Deferred Register to hold CreativeModeTabs which will all be registered under the "examplemod" namespace
        @JvmField
        val CREATIVE_MODE_TABS: DeferredRegister<CreativeModeTab> = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID)

        // Creates a new Block with the id "examplemod:example_block", combining the namespace and path
        @JvmField
        val EXAMPLE_BLOCK: RegistryObject<Block> = BLOCKS.register("example_block") {
            Block(BlockBehaviour.Properties.of().mapColor(MapColor.STONE))
        }

        // Creates a new BlockItem with the id "examplemod:example_block", combining the namespace and path
        @JvmField
        val EXAMPLE_BLOCK_ITEM: RegistryObject<Item> = ITEMS.register("example_block") {
            BlockItem(EXAMPLE_BLOCK.get(), Item.Properties())
        }

        // Creates a new food item with the id "examplemod:example_item", nutrition 1 and saturation 2
        @JvmField
        val EXAMPLE_ITEM: RegistryObject<Item> = ITEMS.register("example_item") {
            Item(Item.Properties().food(FoodProperties.Builder().alwaysEat().nutrition(1).saturationMod(2f).build()))
        }
    }
}

@Mod.EventBusSubscriber(modid = ExampleMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = [Dist.CLIENT])
object ClientModEvents {
    @SubscribeEvent
    @JvmStatic
    fun onClientSetup(event: FMLClientSetupEvent) {
        ExampleMod.LOGGER.info("HELLO FROM CLIENT SETUP")
        ExampleMod.LOGGER.info("MINECRAFT NAME >> {}", Minecraft.getInstance().user.name)
    }
}
