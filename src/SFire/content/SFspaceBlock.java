package SFire.content;

import SFire.expand.blocks.power.*;
import SFire.expand.blocks.produce.*;
import SFire.expand.blocks.transportation.*;
import SFire.expand.blocks.units.*;
import arc.graphics.Color;
import arc.math.Interp;
import arc.math.Mathf;
import arc.struct.EnumSet;
import arc.struct.Seq;
import mindustry.content.*;
import mindustry.entities.effect.*;
import mindustry.gen.Sounds;
import mindustry.graphics.Layer;
import mindustry.graphics.Pal;
import mindustry.type.*;
import mindustry.world.Block;
import mindustry.world.blocks.distribution.*;
import mindustry.world.blocks.liquid.*;
import mindustry.world.blocks.power.*;
import mindustry.world.blocks.production.*;
import mindustry.world.blocks.units.UnitAssemblerModule;
import mindustry.world.blocks.units.UnitFactory;
import mindustry.world.consumers.*;
import mindustry.world.draw.*;
import mindustry.world.meta.Attribute;
import mindustry.world.meta.BlockFlag;
import mindustry.world.modules.ItemModule;

import static mindustry.type.ItemStack.with;

public class SFspaceBlock {
    public static Block
    //storage两个核心+两种容器
    core1, core2,
    //transport
    tiDuct, tiRouter, tiUnloader,
    spBridge, spBridgeLong,
    tiConduit, tiLiquidRouter, tiLiquidJunction,
    spLquidBridge, spLquidBridgeLong, gasTank,
    //drill大小离子钻、万向离子钻、墙钻
    ozoDrill, ionDrill, wallCrusher, metalCrusher,
    //crafter
    vacuumFurnace, inductionMelter, irradiatedRefiner, arcSynthesizer, phasesConverter,
    electrolyzer, chargerSyn, gravityAssembler, ionPlanter, spectrumWaver,
    //power
    oxiGenerator, chemGenerator, solarArray, rtgChamber,
    fusionReactor,
    //turret
    //defense

    //unit
    engineCabin,
    spaceFactory, dockingStation, dockingStation2
    ;

    public static void load() {
        core1 = new SpaceCore("flight-core"){{
            size = 3;
            health = 6000;
            armor = 20;
            requirements(Category.effect, with(Items.titanium,800, Items.silicon,600, SFItems.chromium,350));

            itemCapacity = 4000;
            powerProduction = 360 /60f;
            unitCapModifier = 5;
            unitType = SFSpaceUnits.rat;
        }};
        core2 = new SpaceCore("space-core"){{
            size = 5;
            health = 24000;
            armor = 50;
            requirements(Category.effect, with(SFItems.waveSteel,2500, SFItems.nanoCore,1600, SFItems.fermium,1000));

            itemCapacity = 13000;
            powerProduction = 2500 /60f;
            unitCapModifier = 15;
            unitType = SFSpaceUnits.cox;
        }};

        //region transport
        tiDuct = new Duct("space-duct") {{
            health = 250;
            requirements(Category.distribution, with(Items.titanium, 1));
            speed = 60 / 20f;
        }};
        tiRouter = new DuctRouter("space-router") {{
            requirements(Category.distribution, with(Items.titanium, 3, Items.graphite, 1));
            health = 250;
            speed = 60 / 20f;
            regionRotated1 = 1;
            solid = false;
        }};
        tiUnloader = new DirectionalUnloader("space-unloader") {{
            requirements(Category.distribution, with(SFItems.waveSteel, 10, Items.silicon, 10));
            health = 250;
            speed = 60 / 20f;
            regionRotated1 = 1;
            squareSprite = false;
            solid = false;
            underBullets = true;
            allowCoreUnload = true;
        }};
        spBridge = new OmniBridge("space-bridge") {{
            health = 500;
            requirements(Category.distribution, with(Items.lead, 3, SFItems.waveSteel, 3));
            itemCapacity = 15;
            //envRequired = Env.space;
            hasPower = false;
            range = 13;
            transportTime = 60 / 20f;
            bridgeWidth = 8f;
            arrowSpacing = 6f;
            ((Duct) tiDuct).bridgeReplacement = this;
            unloadable = true;
        }};
        spBridgeLong = new OmniBridge("space-bridge-long") {{
            health = 1100;
            armor = 8;
            requirements(Category.distribution, with(SFItems.siliSteel, 3, SFItems.waveSteel, 6, SFItems.discFabric, 3));
            itemCapacity = 30;
            //envRequired = Env.space;
            hasPower = false;
            pulse = true;
            consumePower(3 / 60f);
            range = 33;
            transportTime = 60 / 40f;
            bridgeWidth = 8f;
            arrowSpacing = 8;
            arrowOffset = 4;
            arrowTimeScl = 12;
            //((Duct) tiDuct).bridgeReplacement = this;
            unloadable = true;
        }};

        tiConduit = new ArmoredConduit("space-conduit") {{
            requirements(Category.liquid, with(Items.graphite, 1, Items.titanium, 1));
            health = 250;
            liquidCapacity = 100;
            liquidPressure = 3f;
            explosivenessScale = flammabilityScale = 0;
            botColor = Color.valueOf("3C3E45");
            underBullets = true;
        }};
        tiLiquidRouter = new LiquidRouter("space-liquid-router") {{
            requirements(Category.liquid, with(Items.graphite, 4, Items.titanium, 4));
            health = 250;
            liquidCapacity = 200;
            explosivenessScale = flammabilityScale = 0;
            underBullets = true;
            solid = false;
        }};
        tiLiquidJunction = new LiquidJunction("space-liquid-junction") {{
            requirements(Category.liquid, with(Items.graphite, 6, Items.titanium, 4));
            health = 250;
            solid = false;
            ((Conduit) tiConduit).junctionReplacement = this;
        }};
        spLquidBridge = new OmniLiquidBridge("space-liquid-bridge") {{
            health = 500;
            requirements(Category.liquid, with(Items.lead, 3, SFItems.siliSteel, 3));
            //envRequired = Env.space;
            range = 13;
            hasPower = false;

            liquidCapacity = 100f;
            explosivenessScale = flammabilityScale = 0;

            bridgeWidth = 8f;
            arrowSpacing = 6f;
            ((Conduit) tiConduit).bridgeReplacement = this;
        }};
        spLquidBridgeLong = new OmniLiquidBridge("space-liquid-bridge-long") {{
            health = 1100;
            armor = 8;
            requirements(Category.liquid, with(SFItems.siliSteel, 6, SFItems.waveSteel, 3, SFItems.discFabric, 3));
            //envRequired = Env.space;
            range = 33;
            consumePower(3 / 60f);

            liquidCapacity = 200f;
            explosivenessScale = flammabilityScale = 0;

            bridgeWidth = 8f;
            arrowSpacing = 8;
            arrowOffset = 4;
            arrowTimeScl = 12;
            fadeIn = moveArrows = false;
            //((Conduit) tiConduit).bridgeReplacement = this;
        }};
        gasTank = new GasTank("gas-tank") {{
            health = 1200;
            size = 2;
            armor = 8;
            requirements(Category.liquid, with(Items.titanium,80, SFItems.chromium,30, SFItems.siliSteel,50));
            liquidPadding = 6 / 4f;
            liquidCapacity = 4000f;
            squareSprite = false;
            explosivenessScale = flammabilityScale = 1.25f;
        }};
        //endregion
        //region power
        oxiGenerator = new ConsumeGenerator("oixden-generator") {{
            health = 500;
            size = 2;
            requirements(Category.power, with(Items.titanium, 60, Items.silicon, 80, SFItems.rubidium, 25));
            flags = EnumSet.of(BlockFlag.battery);
            liquidCapacity = 60;

            powerProduction = 3;
            consume(new ConsumeLiquidFlammable(0.3f));
            drawer = new DrawMulti(new DrawDefault(), new DrawWarmupRegion());
        }};
        chemGenerator = new GasTurbineGenerator("chemcal-generator") {{
            size = 3;
            health = 1500;
            hasLiquids = true;
            liquidCapacity = 20;
            hasItems = false;
            canOverdrive = false;
            requirements(Category.power, with(SFItems.rubidium, 60, SFItems.crystalGallium, 80, SFItems.waveSteel, 35));

            powerProduction = 10f;
            extraPower = 1.75f;
            warmupSpeed = 0.002f;
            powerUpSpeed = 0.005f;
            consumeLiquid(Liquids.ozone, 0.1f);
            consume(new ConsumeLiquidFlammable(0.3f) {{
                minFlammability = 1.1f;
            }});

            drawer = new DrawMulti(
                    new DrawRegion("-bottom"),
                    new DrawLiquidTile(Liquids.ozone) {{
                        alpha = 0.3f;
                    }},
                    new DrawRegion("-rot2", 8f) {{
                        rotation = 20;
                        spinSprite = true;
                    }},
                    new DrawRegion("-rot1", -8f) {{
                        rotation = -10;
                        spinSprite = true;
                    }},
                    new DrawDefault()
            );
        }};
        solarArray = new SolarArray("solar-array") {{
            health = 250;
            armor = 8;
            size = 1;
            requirements(Category.power, with(SFItems.chromium, 20, SFItems.crystalGallium, 35));
            baseExplosiveness = 1.5f;
            powerProduction = 1;
        }};
        rtgChamber = new ConsumeGenerator("rtg-chamber"){{
            health = 600;
            size = 2;
            requirements(Category.power, with( Items.graphite,60, Items.silicon,50, SFItems.waveSteel,60));
            hasItems = hasLiquids = true;
            liquidCapacity = 60;
            itemCapacity = 5;

            powerProduction = 160/60f;
            itemDuration = 220;
            consume(new ConsumeItemRadioactive(1));
            itemDurationMultipliers.put(SFItems.fermium, 2);
            outputLiquid = new LiquidStack(Liquids.nitrogen,0.2f);
            drawer = new DrawMulti(new DrawDefault(),new DrawWarmupRegion());
        }};
        fusionReactor = new FusionGenerator("fusion-reactor"){{
            health = 16000;
            armor = 20;
            size = 6;
            requirements(Category.power, with(Items.graphite,600, Items.silicon,550, SFItems.chromium,500, SFItems.nanoCore,500, SFItems.tayrAlloy,360));

            hasPower = hasLiquids = true;
            hasItems = false;
            liquidCapacity = 500;

            warmupSpeed = 0.005f;
            consumePower(1800/60f);
            powerProduction = (3000+1800)/60f;
            extraGen = 4000/60f;
            consumeLiquid(Liquids.hydrogen, 140 /60f);
            outputLiquid = new LiquidStack(Liquids.nitrogen, 48 /60f);

            drawer = new DrawMulti(new DrawRegion("-bottom"),
                    new DrawLiquidTile(Liquids.hydrogen){{alpha=0.7f;}},
                    new DrawCrucibleFlame() {{
                        midColor = Color.sky;
                        flameColor = Color.sky.cpy().a(0.6f);
                        flameRad = 3.5f;
                        circleSpace = 6;
                        circleStroke = 1.5f;
                        flameRadiusScl = 10;
                        flameRadiusMag = 6;
                        particles = 45;
                        particleLife = 50;
                        particleRad = 20;
                        particleSize = 1.5f;
                        rotateScl = 10f;
                    }},
                    new DrawLiquidTile(Liquids.nitrogen){{alpha=0.3f;}},
                    new DrawDefault(),
                    new FusionDrawer()
            );
        }};
        //endregion
        //region drill
        ozoDrill = new BeamDrill("ozone-drill") {{
            size = 2;
            health = 600;
            itemCapacity = 20;
            requirements(Category.production, with(Items.lead, 15, SFItems.rubidium, 20));

            tier = 4;
            drillTime = 90f;
            range = 5;
            consumeLiquid(Liquids.ozone, 0.02f);
            optionalBoostIntensity = 2f;
            consumeLiquid(Liquids.hydrogen, 0.3f / 60f).boost();

            sparkLife = 12;
            sparkRange = 20;

            glowColor = Liquids.ozone.color;
            boostHeatColor = Pal.techBlue;
        }};
        ionDrill = new IonDrill("ion-drill") {{
            size = 3;
            health = 2000;
            itemCapacity = 80;
            requirements(Category.production, with(Items.graphite, 160, SFItems.waveSteel, 160, SFItems.tayrAlloy, 80, SFItems.lens, 100));

            tier = 6;
            drillTime = 120f;
            consumePower(4f);
            consumeLiquid(Liquids.water, 0.3f);
            itemConsumer = consumeItem(SFItems.lens, 1).boost();
            boostItemUseTime = 300f;
            itemSpeedBoost = 0.75f;
            range = 8;
            itemRangeBoost = 5f;

            laserWidth = 0.2f;
            glowColor = SFColor.tayrDark.cpy().a(0.1f);
        }};
        wallCrusher = new BeamCrusher("wall-crusher") {{
            size = 2;
            requirements(Category.production, with(Items.titanium, 15, Items.graphite, 15, SFItems.chromium, 25));
            itemCapacity = 20;
            liquidCapacity = 50;

            drillTime = 90f;
            consumePower(20 / 60f);
            itemConsumer = consumeItem(Items.silicon, 1).boost();
            boostItemUseTime = 120f;
            itemBoostIntensity = 2f;

            attribute = Attribute.sand;
            output = Items.sand;
        }};
        metalCrusher = new BeamCrusher("metal-crusher") {{
            size = 3;
            health = 2000;
            requirements(Category.production, with(Items.thorium, 110, SFItems.waveSteel, 80, SFItems.tayrAlloy, 50, SFItems.nanoCore, 80));
            itemCapacity = 50;
            liquidCapacity = 50;

            drillTime = 15f;
            consumePower(2f);
            consumeLiquid(Liquids.ozone, 0.2f);
            liquidBoostIntensity = optionalBoostIntensity = 3f;
            consumeLiquid(Liquids.hydrogen, 0.3f).boost();

            attribute = SFAttribute.scrap;
            output = Items.scrap;

            laserWidth = 0.7f;
            glowColor = Liquids.ozone.color;
            boostHeatColor = Pal.techBlue;
        }};
        //endregion
        //region crafter
        vacuumFurnace = new MutilCrafter("vacuum-furnace") {{
            size = 3;
            health = 600;
            requirements(Category.crafting, with(Items.lead, 160, Items.titanium, 80, Items.silicon, 50));
            itemCapacity = 30;
            liquidCapacity = 100;

            formulas.add(
                    new Formula() {{
                        inputs.add(
                                new ConsumeItems(with(Items.silicon, 5, Items.titanium, 5)),
                                new ConsumePower(3f, 0, false),
                                new ConsumeLiquid(Liquids.ozone, 10 / 60f)
                        );
                        outputItems = Seq.with(new ItemStack(SFItems.siliSteel, 7));
                        craftTime = 2 * 100f;
                        craftEffect = new WrapEffect(Fx.smeltsmoke, outputItems.get(0).item.color);
                    }},
                    new Formula() {{
                        inputs.add(
                                new ConsumeItems(with(Items.lead, 5, SFItems.chromium, 7)),
                                new ConsumePower(3f, 0, false),
                                new ConsumeLiquid(Liquids.ozone, 10 / 60f)
                        );
                        outputItems = Seq.with(new ItemStack(SFItems.waveSteel, 10));
                        craftTime = 2 * 110f;
                        craftEffect = new WrapEffect(Fx.smeltsmoke, outputItems.get(0).item.color);
                    }},
                    new Formula() {{
                        inputs.add(
                                new ConsumeItems(with(Items.scrap, 9)),
                                new ConsumePower(6f, 0, false),
                                new ConsumeLiquid(Liquids.water, 20 / 60f)
                        );
                        //outputLiquids = Seq.with(new LiquidStack(Liquids.slag,0.6f));
                        outputItems = Seq.with(new ItemStack(SFItems.crystalGallium, 3));
                        craftTime = 3 * 15f;
                        craftEffect = Fx.smeltsmoke;
                    }}
            );

            ambientSound = Sounds.loopHum;
            drawer = new DrawMulti(new DrawRegion("-bottom"),
                    new DrawLiquidTile(Liquids.water),
                    new DrawLiquidTile(Liquids.ozone),
                    new DrawFlame(),
                    new DrawDefault(),
                    new DrawGlowRegion() {{layer = Layer.block + 0.01f;}}
            );
        }};
        inductionMelter = new MutilCrafter("induction-melter") {{
            size = 4;
            health = 1400;
            requirements(Category.crafting, with(Items.graphite,200, SFItems.chromium,300, SFItems.tayrAlloy,260, SFItems.nanoCore,150));
            itemCapacity = 30;
            hasLiquids = false;

            formulas.add(
                    new Formula() {{
                        inputs.add(
                                new ConsumeItems(with(SFItems.chromium, 3, SFItems.rubidium, 4)),
                                new ConsumePower(11f, 0, false)
                        );
                        outputItems = Seq.with(new ItemStack(SFItems.siliSteel, 6));
                        craftTime = 80f;
                        craftEffect = new WrapEffect(Fx.smeltsmoke, outputItems.get(0).item.color);
                    }},
                    new Formula() {{
                        inputs.add(
                                new ConsumeItems(with(Items.titanium, 5, SFItems.chromium, 5)),
                                new ConsumePower(13f, 0, false)
                        );
                        outputItems = Seq.with(new ItemStack(SFItems.waveSteel, 12));
                        craftTime = 180f;
                        craftEffect = new WrapEffect(Fx.smeltsmoke, outputItems.get(0).item.color);
                    }},
                    new Formula() {{
                        inputs.add(
                                new ConsumeItems(with(SFItems.waveSteel, 2, SFItems.fermium, 3)),
                                new ConsumePower(20f, 0, false)
                        );
                        outputItems = Seq.with(new ItemStack(SFItems.leipAlloy, 5));
                        craftTime = 160f;
                        craftEffect = new WrapEffect(Fx.smeltsmoke, outputItems.get(0).item.color);
                    }}
            );
            ambientSound = Sounds.loopElectricHum;
            drawer = new DrawMulti(
                    new DrawDefault(),
                    new DrawFlame() {{
                        flameRadius = 2.5f;
                        flameRadiusIn = 1.5f;
                        flameRadiusMag = 1;
                        flameRadiusInMag = 0.2f;
                        flameColor = Color.valueOf("a8baf2A8");
                    }}
            );
        }};
        irradiatedRefiner = new GenericCrafter("irradiated-refiner") {{
            size = 2;
            health = 500;
            requirements(Category.crafting, with(Items.graphite, 30, SFItems.chromium, 30));
            hasPower = false;
            hasItems = hasLiquids = true;
            itemCapacity = 20;
            liquidCapacity = 50;

            craftTime = 70;
            consumeItem(Items.sand, 3);
            outputItem = new ItemStack(Items.silicon, 3);
            outputLiquid = new LiquidStack(Liquids.ozone, 0.2f);

            lightLiquid = Liquids.ozone;
            drawer = new DrawMulti(new DrawDefault(), new DrawLiquidRegion(Liquids.ozone) {{
                drawLiquidLight = true;
            }},
                    new DrawWarmupRegion() {{
                        color = Color.yellow.cpy().a(0.2f);
                    }});
        }};
        arcSynthesizer = new GenericCrafter("arc-synthesizer") {{
            size = 3;
            health = 660;
            requirements(Category.crafting, with(SFItems.chromium, 80, SFItems.siliSteel, 60));
            hasPower = hasItems = hasLiquids = true;
            itemCapacity = 15;
            liquidCapacity = 80;

            craftTime = 30;
            consumePower(4.5f);
            consumeItem(Items.graphite, 1);
            consumeLiquid(Liquids.hydrogen, 20f / 60f);
            outputLiquid = new LiquidStack(SFLiquids.mixGas, 10f / 60f);

            drawer = new DrawMulti(new DrawRegion("-bottom"),
                    new DrawLiquidTile(Liquids.hydrogen),
                    new DrawLiquidTile(SFLiquids.mixGas),
                    new DrawArcSmelt() {{
                        midColor = Pal.lighterOrange;
                        flameColor = SFLiquids.mixGas.color;
                    }},
                    new DrawDefault());
        }};
        phasesConverter = new GenericCrafter("phases-converter") {{
            size = 3;
            requirements(Category.crafting, with(Items.titanium, 60, SFItems.rubidium, 80, SFItems.chromium, 150));
            hasPower = false;
            hasItems = hasLiquids = true;
            itemCapacity = 20;
            liquidCapacity = 60;
            rotate = true;
            invertFlip = true;

            craftTime = 90;
            consumeItem(SFItems.solidFuel, 2);
            outputLiquids = LiquidStack.with(Liquids.water, 20 / 60f, SFLiquids.mixGas, 9 / 60f);

            regionRotated1 = 3;
            liquidOutputDirections = new int[]{1, 3};
            drawer = new DrawMulti(
                    new DrawRegion("-bottom"),
                    new DrawPistons() {{
                        sinMag = 2.75f;
                        sinScl = 5f;
                        sides = 8;
                        sideOffset = Mathf.PI / 2f;
                    }},
                    new DrawLiquidTile(SFLiquids.mixGas),
                    new DrawRegion(),
                    new DrawLiquidRegion(Liquids.water),
                    new DrawLiquidOutputs()
            );
        }};
        electrolyzer = new GenericCrafter("electrolyzer") {{
            size = 3;
            requirements(Category.crafting, with(Items.graphite, 75, SFItems.siliSteel, 110, SFItems.waveSteel, 80));
            hasPower = hasItems = hasLiquids = true;
            itemCapacity = 15;
            liquidCapacity = 100;
            rotate = true;
            invertFlip = true;

            craftTime = 60;
            consumeLiquid(Liquids.water, 30f / 60f);
            consumePower(400 / 60f);
            outputLiquids = LiquidStack.with(Liquids.ozone, 10f / 60, Liquids.hydrogen, 30f / 60);

            regionRotated1 = 3;
            liquidOutputDirections = new int[]{1, 3};
            drawer = new DrawMulti(
                    new DrawRegion("-bottom"),
                    new DrawLiquidTile(Liquids.water),
                    new DrawBubbles(Color.valueOf("7693e3")) {{
                        sides = 10;
                        recurrence = 3f;
                        spread = 6;
                        radius = 1.5f;
                        amount = 20;
                    }},
                    new DrawRegion(),
                    new DrawLiquidOutputs(),
                    new DrawGlowRegion() {{
                        alpha = 0.7f;
                        color = Pal.techBlue;
                        glowIntensity = 0.3f;
                        glowScale = 6f;
                    }}
            );
        }};
        chargerSyn = new GenericCrafter("charger-synthesizer") {{
            size = 3;
            health = 2000;
            armor = 16;
            requirements(Category.crafting, with(Items.thorium,260, Items.silicon,160, SFItems.waveSteel,220, SFItems.strontium,160));
            hasPower = hasItems = hasLiquids = true;
            itemCapacity = 15;
            liquidCapacity = 60;

            craftTime = 32;
            outputItem = new ItemStack(SFItems.clusBomb, 4);
            consumePower(4f);
            consumeItem(Items.graphite, 4);
            consumeLiquids(LiquidStack.with(Liquids.nitrogen,20/60f, SFLiquids.mixGas,1));
            drawer = new DrawMulti(new DrawDefault(), new DrawLiquidRegion(SFLiquids.mixGas), new DrawLiquidRegion(Liquids.nitrogen){{suffix="-liquid2";}});
        }};
        gravityAssembler = new MutilCrafter("zero-gravity-assembler") {{
            size = 4;
            health = 1400;
            requirements(Category.crafting, with(SFItems.waveSteel, 220, Items.silicon, 150, SFItems.rubidium, 100, SFItems.crystalGallium, 150));
            hasLiquids = false;
            itemCapacity = 30;

            formulas.add(
                    new Formula() {{
                        inputs.add(
                                new ConsumeItems(with(SFItems.rubidium, 6, Items.silicon, 6)),
                                new ConsumePower(9f, 0, false)
                        );
                        outputItems = Seq.with(new ItemStack(SFItems.nanoCore, 12));
                        craftTime = 5 * 60f;
                        craftEffect = new WrapEffect(Fx.smeltsmoke, outputItems.get(0).item.color);
                    }},
                    new Formula() {{
                        inputs.add(
                                new ConsumeItems(with(SFItems.rubidium, 2, SFItems.crystalGallium, 3)),
                                new ConsumePower(12f, 0, false)
                        );
                        outputItems = Seq.with(new ItemStack(SFItems.nanoCore, 5));
                        craftTime = 1.5f * 60f;
                        craftEffect = new WrapEffect(Fx.smeltsmoke, outputItems.get(0).item.color);
                    }},
                    new Formula() {{
                        inputs.add(
                                new ConsumeItems(with(Items.titanium, 12, SFItems.nanoCore, 6, SFItems.discFabric, 2)),
                                new ConsumePower(10f, 0, false)
                        );
                        outputItems = Seq.with(new ItemStack(SFItems.memoryAlloy, 5));
                        craftTime = 6 * 60f;
                        craftEffect = new WrapEffect(Fx.smeltsmoke, outputItems.get(0).item.color);
                    }}
            );
            ambientSound = Sounds.loopTech;
            ambientSoundVolume = 0.03f;
            drawer = new DrawMulti(
                    new DrawPistons() {{
                        sinMag = 3;
                        sinScl = 5;
                        sideOffset = 2;
                        angleOffset = 45;
                        lenOffset = 8;
                        sides = 4;
                    }},
                    new DrawDefault()
            );
        }};
        ionPlanter = new MutilCrafter("ion-planter") {{
            size = 4;
            health = 1400;
            requirements(Category.crafting, with(Items.lead, 300, Items.silicon, 260, Items.thorium, 180, SFItems.siliSteel, 180));
            itemCapacity = 50;
            liquidCapacity = 50;

            formulas.add(
                    new Formula() {{
                        inputs.add(
                                new ConsumeItems(with(SFItems.strontium, 2, Items.silicon, 5)),
                                new ConsumePower(10f, 0, false)
                        );
                        outputItems = Seq.with(new ItemStack(SFItems.lens, 4));
                        craftTime = 6 * 60f;
                        craftEffect = new WrapEffect(Fx.smeltsmoke, outputItems.get(0).item.color);
                    }},
                    new Formula() {{
                        inputs.add(
                                new ConsumeItems(with(Items.lead, 16, Items.titanium, 10, Items.silicon, 25, SFItems.strontium, 6)),
                                new ConsumePower(16f, 0, false)
                        );
                        outputItems = Seq.with(new ItemStack(SFItems.tayrAlloy, 8));
                        craftTime = 8 * 60f;
                        craftEffect = new WrapEffect(Fx.smeltsmoke, outputItems.get(0).item.color);
                    }},
                    new Formula() {{
                        inputs.add(
                                new ConsumeItems(with(Items.lead, 20, SFItems.chromium, 12, SFItems.fermium, 8)),
                                new ConsumePower(20f, 0, false)
                        );
                        outputItems = Seq.with(new ItemStack(SFItems.leipAlloy, 8));
                        craftTime = 8 * 60f;
                        craftEffect = new WrapEffect(Fx.smeltsmoke, outputItems.get(0).item.color);
                    }},
                    new Formula() {{
                        inputs.add(
                                new ConsumeItems(with(SFItems.crystalGallium, 12)),
                                new ConsumeLiquid(Liquids.nitrogen, 12 / 60f),
                                new ConsumePower(12f, 0, false)
                        );
                        outputItems = Seq.with(new ItemStack(SFItems.lens, 12));
                        craftTime = 12 * 60f;
                        craftEffect = new WrapEffect(Fx.smeltsmoke, outputItems.get(0).item.color);
                    }}
            );
            drawer = new DrawMulti(
                    new DrawRegion("-bottom"),
                    new DrawLiquidTile(Liquids.nitrogen),
                    new DrawCrucibleFlame() {{
                        midColor = Color.valueOf("FEB380");
                        flameColor = Color.valueOf("BC5452");
                        flameRad = 4.5f;
                        circleSpace = 3;
                        circleStroke = 1f;
                        flameRadiusScl = 16;
                        flameRadiusMag = 3;
                        particles = 33;
                        particleLife = 130;
                        particleRad = 16;
                        particleSize = 2.68f;
                        rotateScl = 0.6f;
                    }},
                    new DrawDefault()
            );
        }};
        spectrumWaver = new MutilCrafter("spectrum-waver") {{
            size = 4;
            health = 1400;
            requirements(Category.crafting, with(Items.graphite, 360, SFItems.fermium, 170, SFItems.waveSteel, 260, SFItems.nanoCore, 150));
            hasPower = false;
            itemCapacity = 60;
            liquidCapacity = 50;

            formulas.add(
                    new Formula() {{
                        inputs.add(
                                new ConsumeItems(with(Items.sand, 40)),
                                new ConsumeLiquid(Liquids.ozone, 20 / 60f)
                        );
                        outputItems = Seq.with(new ItemStack(SFItems.discFabric, 8));
                        craftTime = 6f * 60f;
                        craftEffect = new MultiEffect(
                                new WaveEffect() {{
                                    interp = Interp.circleOut;
                                    lifetime = 50;
                                    sizeFrom = 0;
                                    sizeTo = 60;
                                    strokeFrom = 9;
                                    colorFrom = Color.valueOf("FFF1D2A8");
                                    colorTo = Color.valueOf("FFD197A8");
                                }},
                                new WaveEffect() {{
                                    interp = Interp.circleOut;
                                    startDelay = 8;
                                    lifetime = 30;
                                    sizeFrom = 0;
                                    sizeTo = 60;
                                    strokeFrom = 9;
                                    colorFrom = Color.valueOf("FFF1D2A8");
                                    colorTo = Color.valueOf("FFD197A8");
                                }});
                    }},
                    new Formula() {{
                        inputs.add(
                                new ConsumeItems(with(Items.sand, 24, SFItems.fermium, 6)),
                                new ConsumeLiquid(Liquids.nitrogen, 12 / 60f)
                        );
                        outputItems = Seq.with(new ItemStack(SFItems.discFabric, 8));
                        craftTime = 2.5f * 60f;
                        craftEffect = new MultiEffect(
                                new WaveEffect() {{
                                    interp = Interp.circleOut;
                                    lifetime = 50;
                                    sizeFrom = 0;
                                    sizeTo = 60;
                                    strokeFrom = 9;
                                    colorFrom = Color.valueOf("FFF1D2A8");
                                    colorTo = Color.valueOf("FFD197A8");
                                }},
                                new WaveEffect() {{
                                    interp = Interp.circleOut;
                                    startDelay = 8;
                                    lifetime = 30;
                                    sizeFrom = 0;
                                    sizeTo = 60;
                                    strokeFrom = 9;
                                    colorFrom = Color.valueOf("FFF1D2A8");
                                    colorTo = Color.valueOf("FFD197A8");
                                }});
                    }}
            );
            drawer = new DrawMulti(
                    new DrawRegion("-bottom"),
                    /*new DrawSpikes() {{
                        rotateSpeed = 8;
                        amount = 5;
                        stroke = 0.8f;
                        length = 8;
                        radius = 1;
                        color = SFColor.discLight;
                    }},*/
                    new DrawMultiWeave(),
                    new DrawDefault(),
                    new DrawGlowRegion() {{
                        layer = Layer.block + 0.01f;
                        color = SFColor.discLight.cpy().a(0.2f);
                    }}
            );
        }};

        //endregion
        engineCabin = new UnitFactory("engineering-cabin") {{
            size = 4;
            health = 1200;
            requirements(Category.units, with(Items.titanium,160, Items.silicon,100, SFItems.chromium,110));
            consumePower(2.5f);
            plans = Seq.with(
                    new UnitPlan(SFSpaceUnits.drift, 15 *60, with(SFItems.chromium,45, Items.titanium,50, Items.silicon,60)),
                    new UnitPlan(SFSpaceUnits.ionize, 20 *60, with(SFItems.rubidium,45, Items.titanium,50, Items.silicon,60)),
                    new UnitPlan(SFSpaceUnits.replacer, 45 *60, with(Items.titanium,80, SFItems.nanoCore,60, Items.silicon,110))

            );
        }};
        spaceFactory = new SpaceFactory("space-factory") {{
            size = 7;
            health = 8000;
            hasPower = hasItems = true;

            buildTime = 60 * 60;
            requirements(Category.units, with(Items.titanium,500, Items.silicon,300, SFItems.waveSteel,360));

            areaSize = 7 + 8 + 2;
            consumePower(12f);
            consumeLiquid(Liquids.ozone,20 /60f);
            //consumeLiquid(SFLiquids.mixGas,30 /60f);

            plans.addAll(
                    new SpacePlan(SFSpaceUnits.ship11, 55 * 60,
                            Seq.with(),0)
                            .withItems(ItemStack.with(Items.silicon,100, Items.titanium,200, SFItems.strontium,90)),

                    new SpacePlan(SFSpaceUnits.ship21, 50 * 60,
                            Seq.with(),0)
                            .withItems(ItemStack.with(Items.silicon,100, Items.titanium,170, SFItems.rubidium,110)),

                    new SpacePlan(SFSpaceUnits.ship31, 60 * 60,
                            Seq.with(),0)
                            .withItems(ItemStack.with(Items.silicon,110, Items.thorium,160, SFItems.strontium,150)),

                    new SpacePlan(SFSpaceUnits.ship41, 55 * 60,
                            Seq.with(),0)
                            .withItems(ItemStack.with(Items.silicon,130, Items.thorium,170, SFItems.clusBomb,110)),

                    new SpacePlan(SFSpaceUnits.ship12, 80 * 60,
                            Seq.with(new PayloadStack(SFSpaceUnits.ship11,1)),1)
                            .withItems(ItemStack.with(Items.silicon,220, Items.thorium,180, SFItems.waveSteel,160, SFItems.clusBomb,80)),
                    /*
                    new SpacePlan(SFSpaceUnits.ship22, 75 * 60,
                            Seq.with(new PayloadStack(SFSpaceUnits.ship21,1)),1)
                            .withItems(ItemStack.with(Items.silicon,200, SFItems.siliSteel,160, SFItems.tayrAlloy,90)),

                    */
                    new SpacePlan(SFSpaceUnits.ship13, 110 * 60,
                            Seq.with(new PayloadStack(SFSpaceUnits.ship12,1)),2)
                            .withItems(ItemStack.with(Items.silicon,300, SFItems.leipAlloy,160, SFItems.tayrAlloy,120, SFItems.lens,90))
                   /* new SpacePlan(SFSpaceUnits.ship23, 100 * 60,
                            Seq.with(new PayloadStack(SFSpaceUnits.ship22,1)),2)
                            .withItems(ItemStack.with(Items.silicon,330, SFItems.fermium,220, SFItems.leipAlloy,130))
                    */




                    );
            droneType = SFSpaceUnits.synthesizer;
        }};
        dockingStation = new UnitAssemblerModule("docking-station") {{
            size = 2;
            health = 3000;
            armor = 10;

            buildTime = 90 * 60;
            requirements(Category.units, with(Items.graphite,700, Items.thorium,800, SFItems.tayrAlloy,650));
            consumePower(6f);
        }};
        dockingStation2 = new UnitAssemblerModule("upgrade-station") {{
            size = 2;
            tier = 2;
            health = 5000;
            armor = 10;

            buildTime = 120 * 60;
            requirements(Category.units, with(SFItems.rubidium,1100, SFItems.nanoCore,400, SFItems.discFabric,350, SFItems.leipAlloy,350));
            consumePower(6f);
        }};
    }
}
