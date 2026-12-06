package SFire.expand.blocks.units;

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
    public final ObjectMap<mindustry.world.Tile, Integer> planMemory = new ObjectMap<>();

    public TechFactory(String name){
        super(name);

        //快转可以考虑开，但是动画方面得重做
        //考虑搞个纳米机器人蜂群建造动画，日后啃完effect搞
        quickRotate = false;

        //直接复制单位厂
        //扩增tier列表功能
        configurable = true;
        saveConfig = true;
        //必须不能被清空配置要不然会空指针
        clearOnDoubleTap = false;
        config(Integer.class, (TechFactoryBuild build, Integer i) -> {
            if(!configurable) return;
            if(build.nowPlan == i) return;

            //搞半天还得自己啃，我真服了
            if(i < 0 || i >= plans.size || !build.planAvailable(plans.get(i))){
                build.applyFirst();
                return;
            }
            build.applyPlan(i);
        });

        config(UnitType.class, (TechFactoryBuild build, UnitType val) -> {
            if(!configurable) return;

            int next = plans.indexOf(p -> p.unit == val);
            if(next < 0 || !build.planAvailable(plans.get(next))){
                build.applyFirst();
                return;
            }
            if(build.nowPlan == next) return;

            build.applyPlan(next);
        });

        config(UnitCommand.class, (TechFactoryBuild build, UnitCommand command) -> build.command = command);
        configClear((TechFactoryBuild build) -> build.command = null);
    }
    @Override
    public void setStats(){
        super.setStats();

        stats.remove(Stat.output);
        stats.add(Stat.output, table -> {
            table.row();

            for(var plan : plans){
                table.table(Styles.grayPanel, t -> {

                    if(plan.unit.isBanned()){
                        t.image(Icon.cancel).color(Pal.remove).size(40).pad(10);
                        return;
                    }

                    if(plan.unit.unlockedNow()){
                        t.image(plan.unit.uiIcon).scaling(Scaling.fit).size(40).pad(10f).left().with(i -> StatValues.withTooltip(i, plan.unit));
                        t.table(info -> {
                            info.defaults().left();
                            info.add(plan.unit.localizedName);
                            info.row();
                            info.add(Strings.autoFixed(plan.time / 60f, 1) + " " + Core.bundle.get("unit.seconds")).color(Color.lightGray);
                        }).left();

                        t.table(req -> {
                            req.add().grow(); //it refuses to go to the right unless I do this. please help.

                            req.table(solid -> {
                                int length = 0;
                                if(plan.itemReq != null){
                                    for(int i = 0; i < plan.itemReq.length; i++){
                                        if(length % 6 == 0){
                                            solid.row();
                                        }
                                        solid.add(StatValues.stack(plan.itemReq[i])).pad(5);
                                        length++;
                                    }
                                }

                                for(int i = 0; i < plan.requirements.size; i++){
                                    if(length % 6 == 0){
                                        solid.row();
                                    }
                                    solid.add(StatValues.stack(plan.requirements.get(i))).pad(5);
                                    length++;
                                }
                            }).right();

                            LiquidStack[] stacks = plan.liquidReq;
                            if(stacks != null){
                                for(int i = 0; i < plan.liquidReq.length; i++){
                                    req.row();

                                    req.add().grow(); //another one.

                                    req.add(StatValues.displayLiquid(stacks[i].liquid, stacks[i].amount * 60f, true)).right();
                                }
                            }
                        }).grow().pad(10f);
                    }else{
                        t.image(Icon.lock).color(Pal.darkerGray).size(40).pad(10);
                    }
                }).growX().pad(5);
                table.row();
            }
        });
    }

    @Override
    public void getPlanConfigs(Seq<UnlockableContent> options){
        for(var plan : plans){
            if(!plan.unit.isBanned()){
                options.add(plan.unit);
            }
        }
    }

    //臭猫的init在mod之前就load了，导致不管咋搞都无法给组装器吃item
    //甚至itemReq是null，根本读不到
    public static AssemblerUnitPlan itemPlan(UnitType unit, float time, Seq<PayloadStack> requirements, ItemStack... items){
        var plan = new AssemblerUnitPlan(unit, time, requirements);
        plan.itemReq = items;
        return plan;
    }

    public class TechFactoryBuild extends UnitAssemblerBuild{

        public int nowPlan = -1;

        //rts控制还得单独拉出来
        public @Nullable UnitCommand command;

        @Override
        public AssemblerUnitPlan plan(){
            //臭猫没给组装机的配方写空选判断，这东西我也没法覆盖nullable草
            //不要乱用null做默认判断...
            //孩子们这个也不能用↑
            if(nowPlan < 0 || nowPlan >= plans.size){
                return firstAvailable();
                //return plans.get(0);破案了难怪会重置，用一个bug修了一个bug
            }
            return plans.get(nowPlan);
        }
        //得重新在这里判断空选
        public AssemblerUnitPlan firstAvailable(){
            var avail = availablePlans();
            if(avail.size > 0) return avail.get(0);
            return plans.get(0);
        }
        public void applyFirst(){
            var avail = availablePlans();
            if(avail.size > 0){
                applyPlan(plans.indexOf(avail.get(0)));
            }
        }

        @Override
        public int getMaximumAccepted(Item item){
            int max = 0;
            for(var plan : plans){
                if(plan.itemReq == null) continue;
                for(var stack : plan.itemReq){
                    if(stack.item == item){
                        max = Math.max(max, stack.amount * 2);
                    }
                }
            }
            return Mathf.round(max * mindustry.Vars.state.rules.unitCost(team));
        }

        @Override
        public @Nullable UnitType unit(){
            var plan = plan();
            return plan.unit;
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
        public void created() {
            //自动选 第一条已解锁 且 可用的配方
            if (nowPlan == -1) {
                Object last = block.nextConfig();
                if (last instanceof Integer i && i >= 0 && i < plans.size) {
                    applyPlan(i);
                    return;
                }
            }
            for(int i = 0; i < plans.size; i++){
                var plan = plans.get(i);
                if(planAvailable(plan) && plan.unit.unlockedNow()){
                    applyPlan(i);
                    break;
                }
            }
            applyFirst();
        }
        @Override
        public void remove(){
            //建筑被"替换"时走的是这条路径（Tile.changeBuild -> build.remove()）
            rememberPlan();
            super.remove();
        }

        @Override
        public void onRemoved(){
            //建筑被"拆除"时走的是这条路径（Tile.removeBuild -> build.onRemoved()）
            rememberPlan();
            super.onRemoved();
        }

        //记下这个工厂自己选的是哪条，重建时用它恢复（各个工厂互不影响）
        void rememberPlan(){
            if(tile != null && nowPlan >= 0){
                planMemory.put(tile, nowPlan);
            }
        }

        //手动记忆最后一次选择的配方，要不然还会被IO掉气笑了
        public void applyPlan(int index){
            if(index < 0 || index >= plans.size) return;

            nowPlan = index;
            progress = 0f;
            if(command != null && (unit() == null || !unit().commands.contains(command))){
                command = null;
            }
        }
        @Override
        public void overwrote(Seq<Building> prev){
            super.overwrote(prev);
            for(var b : prev){
                if(b instanceof TechFactoryBuild old && old.nowPlan >= 0 && old.nowPlan < plans.size){
                    applyPlan(old.nowPlan);
                    break;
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
