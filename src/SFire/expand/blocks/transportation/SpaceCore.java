package SFire.expand.blocks.transportation;

import arc.Core;
import arc.math.Mathf;
import arc.util.Strings;
import arc.util.io.Reads;
import arc.util.io.Writes;
import mindustry.game.Team;
import mindustry.graphics.Pal;
import mindustry.ui.Bar;
import mindustry.world.blocks.storage.CoreBlock;
import mindustry.world.meta.*;

import static mindustry.Vars.state;
import static mindustry.world.meta.Stat.basePowerGeneration;

public class SpaceCore extends CoreBlock {

    public float powerProduction;

    public SpaceCore(String name) {
        super(name);
        hasPower = true;
        outputsPower = true;

        //？怎么这个还能空指针的
        consumesPower = false;
    }

    @Override
    public void setStats(){
        super.setStats();
        stats.add(basePowerGeneration, powerProduction * 60.0f, StatUnit.powerSecond);
    }

    @Override
    public void setBars(){
        super.setBars();
        addBar("power", (SpaceCoreBuild e) -> new Bar(() ->
                Core.bundle.format("bar.poweroutput",
                        Strings.fixed(e.getPowerProduction() * 60 * e.timeScale(), 1)),
                () -> Pal.powerBar,
                () -> e.productionEfficiency));
    }

    /*@Override
    public boolean canPlaceOn(Tile tile, Team team, int rotation){
        if(tile == null) return false;
        //in the editor or with gamerule, you can place them anywhere for convenience
        if(state.isEditor() || state.rules.coreBuildAndConfig) return true;

        CoreBuild core = team.core();

        //special floor upon which cores can be placed
        tile.getLinkedTilesAs(this, tempTiles);
        if(!tempTiles.contains(o -> !o.floor().allowCorePlacement || o.block() instanceof CoreBlock)){
            return true;
        }

        //must have all requirements
        if(core == null || (!state.rules.infiniteResources && !core.items.has(requirements, state.rules.buildCostMultiplier))) return false;

        return tile.block() instanceof CoreBlock && size > tile.block().size && (!requiresCoreZone || tempTiles.allMatch(o -> o.floor().allowCorePlacement));
    }*/

    public class SpaceCoreBuild extends CoreBuild{
        //public float generateTime;
        public float productionEfficiency = 0f;

        public void updateTile(){
            productionEfficiency = enabled ?
                    state.rules.solarMultiplier * Mathf.maxZero(Attribute.light.env() +
                            (state.rules.lighting ?
                                    1f - state.rules.ambientLight.a :
                                    1f
                            )) : 0f;
        }

        @Override
        public float getPowerProduction(){
            return enabled ? powerProduction * productionEfficiency : 0f;
        }

        @Override
        public byte version(){
            return 1;
        }

        @Override
        public void write(Writes write){
            super.write(write);
            write.f(productionEfficiency);
            //write.f(generateTime);
        }

        @Override
        public void read(Reads read, byte revision){
            super.read(read, revision);
            productionEfficiency = read.f();
            //if(revision >= 1){generateTime = read.f();}
        }
    }
}