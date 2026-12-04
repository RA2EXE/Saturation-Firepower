package SFire.expand.blocks;

import arc.struct.*;
import mindustry.type.*;
import mindustry.world.blocks.units.*;

public class SpaceFactory extends TechFactory{

    public SpaceFactory(String name){
        super(name);
    }

    public static class SpacePlan extends AssemblerUnitPlan{
        //锁科技等级
        public int requiredTier = 0;

        public SpacePlan(UnitType unit, float time, Seq<PayloadStack> requirements, int requiredTier){
            super(unit, time, requirements);
            this.requiredTier = requiredTier;
        }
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

        //tier够的时候解锁当前配方，我在寻思要不要给红警的科技体系引入进来而不是使用一个需要建造的扩展坞？
        //考虑弄个全局tier提升器？
        @Override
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
        }

        public void clampPlan(){
            if(nowPlan < 0 || nowPlan >= plans.size) return;

            if(currentTier < requiredTier(plans.get(nowPlan))){
                var avail = availablePlans();
                nowPlan = avail.isEmpty() ? -1 : plans.indexOf(avail.get(avail.size - 1));
                progress = 0f;
            }
        }
    }
}
