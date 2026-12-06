package SFire.expand.blocks.transportation;

import mindustry.gen.Building;
import mindustry.type.Liquid;
import mindustry.world.blocks.liquid.LiquidRouter;

public class GasTank extends LiquidRouter {

    public GasTank(String name) {
        super(name);
    }

    public class PressureGasTankBuild extends LiquidRouterBuild {

        @Override
        public boolean acceptLiquid(Building source, Liquid liquid) {
            if (liquid == null || !liquid.gas) return false;
            return super.acceptLiquid(source, liquid);
        }

        @Override
        public void handleLiquid(Building source, Liquid liquid, float amount) {
            if (liquid == null || !liquid.gas) return;
            super.handleLiquid(source, liquid, amount);
        }
    }
}
