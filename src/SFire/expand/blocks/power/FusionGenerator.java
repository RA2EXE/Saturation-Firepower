package SFire.expand.blocks.power;

import SFire.content.SFSounds;
import arc.*;
import arc.graphics.g2d.*;
import arc.math.*;
import arc.scene.ui.layout.*;
import arc.util.*;
import arc.util.io.*;
import mindustry.gen.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.power.*;
import mindustry.world.draw.*;
import mindustry.world.meta.*;

public class FusionGenerator extends ImpactReactor{

    //基础发电量
    public float powerGen;
    //转变模式后发电量
    public float extraGen;

    public @Nullable LiquidStack outputLiquid;

    public FusionGenerator(String name){
        super(name);
        hasLiquids = true;

        consumePower(1400/60f);
        powerProduction = 10f;
        extraGen = 10f;

        configurable = true;
        config(Integer.class, (FusionGeneratorBuild build, Integer i) -> {
            if(i == null || i < 0 || i > 1) return;
            build.idx = i;
        });

        ambientSound = SFSounds.loopFusion;
        ambientSoundVolume = 1.5f;
        emitLight = true;
        lightRadius = 200f;
        //drawer = new DrawMulti(一些基础的draw, new FusionDrawer());
    }

    @Override
    public void setStats(){
        super.setStats();
        stats.remove(Stat.warmupTime);

        //stats.add(Stat.basePowerGeneration, powerGen * 60f, StatUnit.powerSecond);
        stats.add(new Stat("fusionpowergeneration",StatCat.power), Strings.fixed((powerGen + extraGen) * 60f,0), StatUnit.powerSecond);
        if(outputLiquid != null){
            stats.add(Stat.output, StatValues.liquids(1f, outputLiquid));
        }
    }
    @Override
    public void setBars(){
        super.setBars();

        if(outputLiquid != null){
            addLiquidBar(outputLiquid.liquid);
        }
    }

    @Override
    public void init(){
        super.init();

        powerGen = powerProduction;

        if(outputLiquid != null){
            outputsLiquid = true;
            hasLiquids = true;
        }
    }

    public String partName(int index){
        return name + "-top" + index;
    }
    public static class FusionDrawer extends DrawDefault{
        public TextureRegion[] regions = new TextureRegion[2];

        @Override
        public void load(Block block){
            super.load(block);

            var gen = (FusionGenerator)block;
            for(int i = 0; i < regions.length; i++){
                var region = Core.atlas.find(gen.partName(i));
                regions[i] = region.found() ? region : block.region;
            }
        }

        @Override
        public void draw(Building build){
            var b = (FusionGeneratorBuild)build;
            Draw.rect(regions[Mathf.clamp(b.idx, 0, regions.length - 1)], b.x, b.y);
        }
    }

    public class FusionGeneratorBuild extends ImpactReactorBuild{

        //0产出氮气，1全吃了发电
        public int idx = 0;

        @Override
        public void buildConfiguration(Table table){
            super.buildConfiguration(table);

            table.row();
            String fusing = idx == 0 ? "[green]" : "[stat]";
            table.button(fusing + Core.bundle.format("stat.fusionmode"), () -> configure(idx == 0 ? 1 : 0)).growX();
        }

        @Override
        public float getPowerProduction(){
            if(!enabled) return 0f;

            float base = powerGen + (idx == 1 ? extraGen : 0f);
            return base * productionEfficiency;
        }

        @Override
        public void updateTile(){
            if(efficiency >= 0.9999f && power.status >= 0.99f){

                if(warmup < 0.6f) {
                    warmup = Mathf.lerpDelta(warmup, 1f, warmupSpeed * timeScale);
                }else {
                    warmup = Math.min(warmup + warmupSpeed * timeScale * (1 + Mathf.pow((warmup - 0.7f) / 0.4f, 3)),
                            0.999f);
                }

                if(Mathf.equal(warmup, 1f, 0.001f)){
                    warmup = 1f;
                }

                if(timer(timerUse, itemDuration / timeScale)){
                    consume();
                }
            }else{
                warmup = Mathf.lerpDelta(warmup, 0f, 0.01f);
            }

            totalProgress += warmup * Time.delta;

            productionEfficiency = Mathf.pow(warmup, 5f);

            outputLiquidUpdate();
        }

        public void outputLiquidUpdate(){
            if(outputLiquid == null || idx != 0) return;

            float added = Math.min(productionEfficiency * delta() * outputLiquid.amount,
                liquidCapacity - liquids.get(outputLiquid.liquid));
            liquids.add(outputLiquid.liquid, added);
            dumpLiquid(outputLiquid.liquid);
        }

        @Override
        public void draw(){
            super.draw();
            /*
            if(idx == 0){
                //弄三个彭罗斯三角形搁着转？
            } else {
                //用聚变的那个
            }*/
        }

        @Override
        public byte version(){
            return 2;
        }

        @Override
        public void write(Writes write){
            super.write(write);
            write.i(idx);
        }

        @Override
        public void read(Reads read, byte revision){
            super.read(read, revision);
            if(revision >= 2){
                idx = read.i();
            }
        }
    }
}