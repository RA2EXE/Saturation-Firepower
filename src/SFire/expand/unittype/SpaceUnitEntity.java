package SFire.expand.unittype;

import arc.util.Time;
import arc.util.io.Reads;
import arc.util.io.Writes;
import mindustry.gen.UnitEntity;

public class SpaceUnitEntity extends UnitEntity {

    @Override
    public int classId() {
        return EntityRegister.getID(SpaceUnitEntity.class);
    }

    //堵漏有效时间，治疗时重置
    public float stayTime = SpaceUnitType.healStayTime;
    public float healTimer;
    //堵漏过后每秒扣血百分比1 = 100%
    public float healDownPercent = 0.1f;
    //记忆装甲：受击临时提高护甲、一段时间后恢复，期间锁定堵漏CD
    //？可能得换成ability
    //public boolean memoryArmor = false;


    @Override
    public void update() {
        if (health >= maxHealth) {
            healTimer = 0f;
            return;
        }
        healTimer += Time.delta;

        if (healTimer >= stayTime) health -= maxHealth * healDownPercent / 60f * Time.delta;

        if (health <= 0f) {
            health = 0f;
            kill();
        }
    }

    @Override
    public void heal(float amount) {
        healTimer = 0f;
        super.heal(amount);
    }
}
