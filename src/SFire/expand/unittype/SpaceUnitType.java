package SFire.expand.unittype;

import SFire.content.SFColor;
import arc.util.Strings;
import mindustry.type.UnitType;
import mindustry.world.meta.Env;
import mindustry.world.meta.*;

public class SpaceUnitType extends UnitType {

    public static float healStayTime = 12 *60f;

    public SpaceUnitType(String name) {
        super(name);
        constructor = SpaceUnitEntity::new;
        outlineColor = SFColor.darkOutline;
        envEnabled = Env.any;
        //envEnabled = Env.space;

        flying = true;
        wobble = false;
        lowAltitude = true;
        faceTarget = false;
    }

    @Override
    public void setStats(){
        super.setStats();
        stats.add(new Stat("deaddelay"),Strings.fixed(healStayTime/60f,1));
    }

    /*
    public Unit create(Team team){
        Unit unit = constructor.get();
        unit.team = team;
        unit.setType(this);
        if(unit.controller() instanceof CommandAI command && defaultCommand != null){
            command.command = defaultCommand;
        }
        for(var ability : unit.abilities){
            ability.created(unit);
        }
        unit.elevation = flying ? 1f : 0;
        unit.heal();
        if(unit instanceof TimedKillc u){
            u.lifetime(lifetime);
        }
        return unit;
    }
    */
}
