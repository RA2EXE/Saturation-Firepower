package SFire.expand.unittype;

import SFire.content.SFColor;
import arc.Core;
import arc.graphics.Color;
import arc.math.Mathf;
import arc.scene.ui.Image;
import arc.scene.ui.layout.Table;
import arc.util.Scaling;
import arc.util.Strings;
import mindustry.ai.types.FlyingAI;
import mindustry.ai.types.LogicAI;
import mindustry.content.Blocks;
import mindustry.entities.abilities.Ability;
import mindustry.gen.Iconc;
import mindustry.gen.Unit;
import mindustry.graphics.Pal;
import mindustry.type.UnitType;
import mindustry.ui.Bar;
import mindustry.world.meta.Env;
import mindustry.world.meta.*;

import static mindustry.Vars.iconMed;
import static mindustry.Vars.net;

public class SpaceUnitType extends UnitType {

    public float stayTime = 12 * 60f;

    public SpaceUnitType(String name) {
        super(name);
        aiController = FlyingAI::new;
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
        stats.add(new Stat("deaddelay"),Strings.fixed(stayTime/60f,1));
    }

    @Override
    public void display(Unit unit, Table table){
        //super.display(unit,table);
        table.table(t -> {
            t.left();
            t.add(new Image(uiIcon)).size(iconMed).scaling(Scaling.fit);
            t.labelWrap(unit.isPlayer() ? unit.getPlayer().coloredName() + "\n[lightgray]" + localizedName : localizedName).left().width(190f).padLeft(5);
        }).growX().left();
        table.row();

        table.table(bars -> {
            bars.defaults().growX().height(20f).pad(4);
            bars.add(new Bar("stat.health", Pal.health, unit::healthf).blink(Color.white));
            bars.row();

            for(Ability ability : unit.abilities){
                ability.displayBars(unit, bars);
            }

            bars.add(new Bar(
                    () -> lastime(unit) > 0 ? Core.bundle.format("bar.deaddelay"):Core.bundle.format("bar.needfix"),
                    () -> lastime(unit) > 0 ? Color.valueOf("71A5BF") : Pal.health,
                    () -> lastime(unit) != 0 ? lastime(unit) : 1
            ));
        }).growX();

        if(unit.controller() instanceof LogicAI ai){
            table.row();
            table.add(Blocks.microProcessor.emoji() + " " + Core.bundle.get("units.processorcontrol")).growX().wrap().left();
            if(ai.controller != null && (Core.settings.getBool("mouseposition") || Core.settings.getBool("position"))){
                table.row();
                table.add("[lightgray](" + ai.controller.tileX() + ", " + ai.controller.tileY() + ")").growX().wrap().left();
            }
            table.row();
            table.label(() -> Iconc.settings + " " + (long)unit.flag + "").color(Color.lightGray).growX().wrap().left();
            if(net.active() && ai.controller != null && ai.controller.lastAccessed != null){
                table.row();
                table.add(Core.bundle.format("lastaccessed", ai.controller.lastAccessed)).width(260f).wrap().left();
            }
        }else if(net.active() && unit.lastCommanded != null){
            table.row();
            table.add(Core.bundle.format("lastcommanded", unit.lastCommanded)).width(260f).wrap().left();
        }

        table.row();
    }
    public float lastime(Unit unit){
        if(!(unit instanceof SpaceUnitEntity entity)) return 0f;
        return Mathf.clamp(1f - entity.healTimer / stayTime, 0f, 1f);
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
