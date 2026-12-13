package SFire.expand.unittype;

import SFire.content.SFColor;
import mindustry.game.Team;
import mindustry.gen.Unit;
import mindustry.type.UnitType;
import mindustry.world.meta.Env;

public class SpaceUnitType extends UnitType {

    public SpaceUnitType(String name) {
        super(name);
        outlineColor = SFColor.darkOutline;
        envEnabled = Env.any;
        //envEnabled = Env.space;
        wobble = false;
    }


    @Override
    public Unit create(Team team) {
        Unit unit = constructor.get();
        return unit;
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
