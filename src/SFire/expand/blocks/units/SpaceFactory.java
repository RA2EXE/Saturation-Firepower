package SFire.expand.blocks.units;

import arc.Core;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.struct.*;
import arc.util.Align;
import arc.util.Nullable;
import arc.util.Scaling;
import arc.util.Strings;
import mindustry.gen.Icon;
import mindustry.graphics.Drawf;
import mindustry.graphics.Layer;
import mindustry.graphics.Pal;
import mindustry.type.*;
import mindustry.ui.Styles;
import mindustry.world.blocks.units.*;
import mindustry.world.meta.Stat;
import mindustry.world.meta.StatValues;

public class SpaceFactory extends TechFactory{

    public SpaceFactory(String name){
        super(name);
    }

    public static class SpacePlan extends AssemblerUnitPlan{
        //锁科技等级
        public int requiredTier;

        public SpacePlan(UnitType unit, float time, Seq<PayloadStack> requirements, int requiredTier){
            this(unit, time, requirements, requiredTier, null);
        }

        public SpacePlan(UnitType unit, float time, Seq<PayloadStack> requirements, int requiredTier, @Nullable ItemStack[] itemReq){
            super(unit, time, requirements);
            this.requiredTier = requiredTier;
            this.itemReq = itemReq;
        }

        public SpacePlan withItems(ItemStack... stacks){
            this.itemReq = stacks;
            return this;
        }
    }

    public static int requiredTier(AssemblerUnitPlan plan){
        return plan instanceof SpacePlan space ? space.requiredTier : 0;
    }

    @Override
    public void setStats(){
        super.setStats();
        stats.remove(Stat.output);

        stats.add(Stat.output, table -> {
            table.row();

            for(var plan : plans){
                int ttier = requiredTier(plan);
                table.table(Styles.grayPanel, t -> {

                    if(plan.unit.isBanned()){
                        t.image(Icon.cancel).color(Pal.remove).size(40).pad(10);
                        return;
                    }

                    if(plan.unit.unlockedNow()){
                        t.image(plan.unit.uiIcon).scaling(Scaling.fit).size(40).pad(10f).left().with(i -> StatValues.withTooltip(i, plan.unit));
                        t.table(info -> {
                            info.defaults().left();
                            info.add(plan.unit.localizedName);
                            info.row();
                            info.add(Strings.autoFixed(plan.time / 60f, 1) + " " + Core.bundle.get("unit.seconds")).color(Color.lightGray);
                            if(ttier > 0){
                                info.row();
                                info.add(Stat.moduleTier.localized() + ": " + ttier).color(Color.lightGray);
                            }
                        }).left();

                        t.table(req -> {
                            req.add().grow(); //it refuses to go to the right unless I do this. please help.

                            req.table(solid -> {
                                int length = 0;
                                if(plan.itemReq != null){
                                    for(int i = 0; i < plan.itemReq.length; i++){
                                        if(length % 6 == 0){
                                            solid.row();
                                        }
                                        solid.add(StatValues.stack(plan.itemReq[i])).pad(5);
                                        length++;
                                    }
                                }

                                for(int i = 0; i < plan.requirements.size; i++){
                                    if(length % 6 == 0){
                                        solid.row();
                                    }
                                    solid.add(StatValues.stack(plan.requirements.get(i))).pad(5);
                                    length++;
                                }
                            }).right();

                            LiquidStack[] stacks = plan.liquidReq;
                            if(stacks != null){
                                for(int i = 0; i < plan.liquidReq.length; i++){
                                    req.row();

                                    req.add().grow(); //another one.

                                    req.add(StatValues.displayLiquid(stacks[i].liquid, stacks[i].amount * 60f, true)).right();
                                }
                            }
                        }).grow().pad(10f);
                    }else{
                        t.image(Icon.lock).color(Pal.darkerGray).size(40).pad(10);
                    }
                }).growX().pad(5);
                table.row();
            }
        });

    }

    public class SpaceFactoryBuild extends TechFactoryBuild{

        @Override
        public void updateModules(UnitAssemblerModule.UnitAssemblerModuleBuild build){
            super.updateModules(build);
            //吼吼不先check就引用吗NPE炸死我力，老实了兄弟
            checkTier();
            clampPlan();
        }

        @Override
        public void removeModule(UnitAssemblerModule.UnitAssemblerModuleBuild build){
            super.removeModule(build);
            checkTier();
            clampPlan();
        }

        //直接解锁配方，但是需要tier启动建造
        @Override
        public Seq<AssemblerUnitPlan> availablePlans(){
            return plans;
        }

        //tier够的时候解锁当前配方，我在寻思要不要给红警的科技体系引入进来而不是使用一个需要建造的扩展坞？
        //考虑弄个全局tier提升器？
        //这个刷新有问题，弃用
        /*@Override
        public Seq<AssemblerUnitPlan> availablePlans(){
            Seq<AssemblerUnitPlan> result = new Seq<>();
            for(var plan : plans){
                if(currentTier >= requiredTier(plan)){
                    result.add(plan);
                }
            }
            return result;
        }

        public static int requiredTier(AssemblerUnitPlan plan){
            return plan instanceof SpacePlan space ? space.requiredTier : 0;
        }*/

        //检索等级
        public boolean tierLvl(){
            if(nowPlan < 0 || nowPlan >= plans.size) return true;
            return currentTier >= SpaceFactory.requiredTier(plans.get(nowPlan));
        }

        @Override
        public boolean shouldConsume(){
            if(!tierLvl()) return false;
            return super.shouldConsume();
        }

        public void clampPlan(){
            if(nowPlan >= plans.size) nowPlan = -1;
        }

        @Override
        public void draw(){
            super.draw();
            if(tierLvl()) return;
            var spawn = getUnitSpawn();

            String text = Core.bundle.format("stat.tierlow");
            Draw.z(Layer.overlayUI);
            Drawf.text(text, spawn.x, spawn.y + areaSize * 4f, Pal.remove, 2f, Align.center);
            Draw.reset();
        }
    }
}
