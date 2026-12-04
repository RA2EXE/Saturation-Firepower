package SFire.expand.blocks;

import arc.*;
import arc.graphics.*;
import arc.math.*;
import arc.scene.ui.*;
import arc.scene.ui.layout.*;
import arc.struct.*;
import arc.util.*;
import arc.util.io.*;
import mindustry.ai.*;
import mindustry.ctype.*;
import mindustry.entities.*;
import mindustry.gen.*;
import mindustry.graphics.*;
import mindustry.type.*;
import mindustry.ui.*;
import mindustry.world.blocks.*;
import mindustry.world.blocks.units.*;
import mindustry.world.meta.*;

//这东西理论上来说可以有多种实现方案，要么单位工厂本身可以列表选择，要么让升级模块可以config自选tier
//更低成本、快速、简单的做法应当是后者
//此处选择前者实现，过程较为曲折（困难？），但主要是为空天军做准备
//在此基础上再进行tier与plan的二合一，形成空天军的太空港

public class TechFactory extends UnitAssembler{
    //理论上来说是可以用的，毕竟是直接缝合臭猫的代码
    //噫吁嚱，可用也

    public TechFactory(String name){
        super(name);

        //快转可以考虑开，但是动画方面得重做
        //考虑搞个纳米机器人蜂群建造动画，日后啃完effect搞
        quickRotate = false;

        //直接复制单位厂
        //扩增tier列表功能
        configurable = true;
        clearOnDoubleTap = true;
        saveConfig = true;
        config(Integer.class, (TechFactoryBuild build, Integer i) -> {
            if(!configurable) return;
            if(build.nowPlan == i) return;

            if(i >= 0 && (i >= plans.size || !build.planAvailable(plans.get(i)))) return;
            build.nowPlan = i < 0 || i >= plans.size ? -1 : i;
            build.progress = 0f;
            if(build.command != null && (build.unit() == null || !build.unit().commands.contains(build.command))){
                build.command = null;
            }
        });

        config(UnitType.class, (TechFactoryBuild build, UnitType val) -> {
            if(!configurable) return;

            int next = plans.indexOf(p -> p.unit == val);
            //锁配方过滤
            if(next < 0 || !build.planAvailable(plans.get(next))) return;
            if(build.nowPlan == next) return;

            build.nowPlan = next;
            build.progress = 0f;
            if(build.command != null && !val.commands.contains(build.command)){
                build.command = null;
            }
        });
        config(UnitCommand.class, (TechFactoryBuild build, UnitCommand command) -> build.command = command);
        configClear((TechFactoryBuild build) -> build.command = null);
    }

    /*@Override
    public void init(){
        updateClipRadius((areaSize + 1) * tilesize);

        consume(consPayload = new ConsumePayloadDynamic((TechFactoryBuild build) -> build.plan().requirements));
        consume(consItem = new ConsumeItemDynamic((TechFactoryBuild build) -> build.plan().itemReq != null ? build.plan().itemReq : ItemStack.empty));
        consume(new ConsumeLiquidsDynamic((TechFactoryBuild build) -> build.plan().liquidReq != null ? build.plan().liquidReq : LiquidStack.empty));

        super.init();

        initCapacities();
    }

    @Override
    public void afterPatch(){
        super.afterPatch();

        initCapacities();
    }

    public void initCapacities(){
        consumeBuilder.each(c -> c.multiplier = b -> state.rules.unitCost(b.team));

        itemCapacity = 10;
        capacities = new int[Vars.content.items().size];
        for(AssemblerUnitPlan plan : plans){
            if(plan.itemReq != null){
                for(ItemStack stack : plan.itemReq){
                    capacities[stack.item.id] = Math.max(capacities[stack.item.id], stack.amount * 2);
                    itemCapacity = Math.max(itemCapacity, stack.amount * 2);
                }
            }

            if(plan.liquidReq != null){
                for(LiquidStack stack : plan.liquidReq){
                    if(stack.liquid.id < liquidFilter.length) liquidFilter[stack.liquid.id] = true;
                }
            }
        }
    }

    @Override
    public void checkContentArrayCapacity(int items, int liquids){
        super.checkContentArrayCapacity(items, liquids);
        if(capacities.length != items) capacities = Arrays.copyOf(capacities, items);
    }*/

    /*@Override
    public void setBars(){
        super.setBars();

        boolean planLiquids = false;
        for(int i = 0; i < plans.size; i++){
            var req = plans.get(i).liquidReq;
            if(req != null && req.length > 0){
                for(var stack : req){
                    addLiquidBar(stack.liquid);
                }
                planLiquids = true;
            }
        }

        if(planLiquids){
            removeBar("liquid");
        }

        addBar("progress", (TechFactoryBuild e) -> new Bar(
            () -> Core.bundle.format("bar.progress", Strings.autoFixed(e.progress * 100f, 0)),
            () -> Pal.ammo,
            () -> e.progress
        ));

        addBar("units", (TechFactoryBuild e) ->
            new Bar(() ->
                Core.bundle.format("bar.unitcap",
                    Fonts.getUnicodeStr(e.unit().name),
                    e.team.data().countType(e.unit()),
                    e.unit().useUnitCap ? Units.getStringCap(e.team) : "∞"
                ),
            () -> Pal.power,
            () -> e.unit().useUnitCap ? ((float)e.team.data().countType(e.unit()) / Units.getCap(e.team)) : 1f
        ));
    }*/

    /*@Override
    public void drawPlanRegion(BuildPlan plan, Eachable<BuildPlan> list){
        Draw.rect(region, plan.drawx(), plan.drawy());
        Draw.rect(plan.rotation >= 2 ? sideName(2) : sideName(1), plan.drawx(), plan.drawy(), plan.rotation * 90);
        Draw.rect(topRegion, plan.drawx(), plan.drawy());
    }*/

    /*public String sideName(int index){
        return name + "-side" + (index >= 2 ? 2 : 1);
    }
    @Override//红温了load不能用
    public TextureRegion[] icons(){
        return new TextureRegion[]{region, topRegion};
    }*/

    @Override
    public void setStats(){
        super.setStats();
        //暂时去掉tier，另一边记得加回来
        stats.remove(Stat.moduleTier);
    }

    @Override
    public void getPlanConfigs(Seq<UnlockableContent> options){
        for(var plan : plans){
            if(!plan.unit.isBanned()){
                options.add(plan.unit);
            }
        }
    }

    /*public Rect getRect(Rect rect, float x, float y, int rotation){
        rect.setCentered(x, y, areaSize * tilesize);
        float len = tilesize * (areaSize + size)/2f;

        rect.x += Geometry.d4x(rotation) * len;
        rect.y += Geometry.d4y(rotation) * len;

        return rect;
    }

    @Override
    public void drawPlace(int x, int y, int rotation, boolean valid){
        super.drawPlace(x, y, rotation, valid);

        x *= tilesize;
        y *= tilesize;
        x += offset;
        y += offset;

        Rect rect = getRect(Tmp.r1, x, y, rotation);

        Drawf.dashRect(valid ? Pal.accent : Pal.remove, rect);
    }

    @Override
    public boolean canPlaceOn(Tile tile, Team team, int rotation){
        Rect rect = getRect(Tmp.r1, tile.worldx() + offset, tile.worldy() + offset, rotation).grow(0.1f);
        return
            !indexer.getFlagged(team, BlockFlag.unitAssembler).contains(b -> b != tile.build && b.block instanceof TechFactory factory && factory.getRect(Tmp.r2, b.x, b.y, b.rotation).overlaps(rect)) &&
            !team.data().getBuildings(ConstructBlock.get(size)).contains(b -> b != tile.build && ((ConstructBuild)b).current instanceof TechFactory factory && factory.getRect(Tmp.r2, b.x, b.y, b.rotation).overlaps(rect));
    }*/

    public class TechFactoryBuild extends UnitAssemblerBuild{

        public int nowPlan = -1;

        //rts控制还得单独拉出来
        public @Nullable UnitCommand command;

        @Override
        public AssemblerUnitPlan plan(){
            if(plans.isEmpty() || nowPlan < 0 || nowPlan >= plans.size) return null;
            return plans.get(nowPlan);
        }

        @Override
        public @Nullable UnitType unit(){
            var plan = plan();
            return plan == null ? null : plan.unit;
        }

        //按照tier选列表的预留口
        public Seq<AssemblerUnitPlan> availablePlans(){
            return plans;
        }

        //当前锁住的tier
        public boolean planAvailable(AssemblerUnitPlan plan){
            return availablePlans().contains(plan);
        }

        @Override
        public void created(){
            //自动选 第一条已解锁 且 可用的配方
            if(nowPlan == -1){
                for(int i = 0; i < plans.size; i++){
                    var plan = plans.get(i);
                    if(planAvailable(plan) && plan.unit.unlockedNow()){
                        nowPlan = i;
                        break;
                    }
                }
            }
        }

        @Override
        public boolean shouldConsume(){
            var plan = plan();
            if(plan == null || nowPlan < 0) return false;

            //liquid is only consumed when building is being done
            return enabled && !wasOccupied && Units.canCreate(team, plan.unit) && consPayload.efficiency(this) > 0 && consItem.efficiency(this) > 0 && team.activateUnitFactories();
        }

        //rts部分
        @Override
        public void buildConfiguration(Table table){
            Seq<UnitType> units = Seq.with(availablePlans()).map(u -> u.unit).retainAll(u -> u.unlockedNow() && !u.isBanned());

            if(units.any()){
                ItemSelection.buildTable(TechFactory.this, table, units, () -> nowPlan == -1 ? null : plans.get(nowPlan).unit, unit -> configure(plans.indexOf(u -> u.unit == unit)), selectionRows, selectionColumns);

                table.row();

                Table commands = new Table();
                commands.top().left();

                Runnable rebuildCommands = () -> {
                    commands.clear();
                    commands.background(null);
                    var unit = unit();
                    if(unit != null && canSetCommand()){
                        commands.background(Styles.black6);
                        var group = new ButtonGroup<ImageButton>();
                        group.setMinCheckCount(0);
                        int i = 0, columns = Mathf.clamp(units.size, 2, selectionColumns);
                        var list = unit.commands;

                        commands.image(Tex.whiteui, Pal.gray).height(4f).growX().colspan(columns).row();

                        for(var item : list){
                            ImageButton button = commands.button(item.getIcon(), Styles.clearNoneTogglei, 40f, () -> {
                                configure(item);
                            }).tooltip(item.localized()).group(group).get();

                            button.update(() -> button.setChecked(command == item || (command == null && unit.defaultCommand == item)));

                            if(++i % columns == 0){
                                commands.row();
                            }
                        }

                        if(list.size < columns){
                            for(int j = 0; j < (columns - list.size); j++){
                                commands.add().size(40f);
                            }
                        }
                    }
                };

                rebuildCommands.run();
                table.row();
                table.add(commands).fillX().left();
            }else{
                table.table(Styles.black3, t -> t.add("@none").color(Color.lightGray));
            }
        }

        public boolean canSetCommand(){
            var output = unit();
            return output != null && output.commands.size > 1 && output.allowChangeCommands;
        }

        @Override
        public Object config(){
            return nowPlan;
        }

        @Override
        public byte version(){
            return 2;
        }

        @Override
        public void write(Writes write){
            super.write(write);
            write.i(nowPlan);
        }

        @Override
        public void read(Reads read, byte revision){
            super.read(read, revision);
            if(revision >= 2){
                nowPlan = read.i();
            }
        }
    }
}
