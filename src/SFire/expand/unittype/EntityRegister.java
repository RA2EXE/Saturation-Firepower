package SFire.expand.unittype;

import arc.func.Prov;
import arc.struct.ObjectMap;
import arc.struct.Seq;
import mindustry.gen.EntityMapping;
import mindustry.gen.Entityc;

public class EntityRegister {

    private static final ObjectMap<Class<?>, ProvSet> needIdClasses = new ObjectMap<>();
    private static final ObjectMap<Class<?>, Integer> classIdMap = new ObjectMap<>();

    static {
        registerEntities();
    }

    public static void registerEntities() {
        put(SpaceUnitEntity.class, SpaceUnitEntity::create);
    }

    public static <T extends Entityc> void put(Class<T> c, Prov<T> prov) {
        needIdClasses.put(c, new ProvSet(prov));
    }

    public static <T extends Entityc> int getID(Class<T> c) {
        return classIdMap.get(c, -1);
    }

    public static void load() {
        Seq<Class<?>> sortedKeys = needIdClasses.keys().toSeq().sortComparing(Class::getName);

        for (Class<?> c : sortedKeys) {
            int id = EntityMapping.register(c.getName(), needIdClasses.get(c).prov);
            classIdMap.put(c, id);
        }
    }

    public static class ProvSet {
        public final String name;
        public final Prov<?> prov;

        public ProvSet(Prov<?> prov) {
            this.name = prov.get().getClass().toString();
            this.prov = prov;
        }
    }
}

