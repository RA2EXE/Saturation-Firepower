package SFire.expand.unittype;

import arc.util.Time;
import mindustry.gen.EntityMapping;
import mindustry.gen.UnitEntity;

public class SpaceUnitEntity extends UnitEntity {

    /*
    public static final int classId = EntityMapping.register("sfire-mod",SpaceUnitEntity::new);

    public static SpaceUnitEntity create(){
        return new SpaceUnitEntity();
    }
    @Override
    public int classId(){
        return classId;
    }
    */


    @Override
    public int classId() {
        return EntityRegister.getID(SpaceUnitEntity.class);
    }

    //堵漏有效时间，治疗时重置
    public float healStayTime = 3 * 60f;
    public float healTimer;
    //堵漏过后每秒扣血百分比1:100%
    public float healDownPercent = 0.01f;
    //记忆装甲：受击临时提高护甲、一段时间后恢复，期间锁定堵漏CD
    //？可能得换成ability
    //public boolean memoryArmor = false;

    @Override
    public void update() {
        if (health >= maxHealth) {
            healTimer = 0f;
            return;
        }
        healTimer += Time.delta / 60f;

        if (healTimer < healStayTime) return;
        health -= maxHealth * healDownPercent / 100f / 60f * Time.delta;
        if (health <= 0f) {
            health = 0f;
            kill();
        }
    }

    @Override
    public void heal(float amount) {
        healTimer = 0f;
    }
}
