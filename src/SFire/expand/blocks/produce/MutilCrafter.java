package SFire.expand.blocks.produce;

import arc.Core;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import arc.math.Mathf;
import arc.scene.ui.*;
import arc.scene.ui.layout.Table;
import arc.struct.*;
import arc.util.Eachable;
import arc.util.Nullable;
import arc.util.*;
import arc.util.io.*;
import mindustry.core.UI;
import mindustry.entities.units.BuildPlan;
import mindustry.gen.*;
import mindustry.graphics.Layer;
import mindustry.graphics.Pal;
import mindustry.logic.LAccess;
import mindustry.type.*;
import mindustry.ui.*;
import mindustry.world.Block;
import mindustry.world.consumers.*;
import mindustry.world.draw.*;
import mindustry.world.meta.*;

//第一版制作 @澪肆学妹睡不醒
//第二版修改 @RAidea 遗留bug修复 可视化修正 txt修正 draw适配 复制或蓝图config适配 逻辑config适配 建筑预览可视化修正


public class MutilCrafter extends Block {

    public Seq<Formula> formulas = new Seq<>();

    public boolean dumpExtraLiquid = true;
    public boolean ignoreLiquidFullness = false;

    public DrawBlock drawer = new DrawDefault();

    //不是很明白为什么要这么搞
    //private static final Stat craftList = new Stat("craftlist", StatCat.crafting);

    public MutilCrafter(String name){
        super(name);
        //警告：init并不生效，一定要手动定义这三条！！！
        hasPower = hasLiquids = hasItems = true;

        configurable = true;
        update = true;
        sync = true;
        drawArrow = false;

        saveConfig = true;//F或者中键选取保留配置
        unloadable = false;
        //logicConfigurable = true;这也是滚木

        solid = true;
        flags = EnumSet.of(BlockFlag.factory);

        ambientSound = Sounds.loopMachine;
        ambientSoundVolume = 0.03f;
        //配置器    我以为你写的是能用的合着是 ？！滚木！？
        config(Integer.class, (MultipleCrafterBuild build, Integer value) -> build.idx = value);
    }

    @Override
    public void init() {
        //还有一件事，init会先logicConfigurable = false再去检索可用config然后再true
        //也就是说上面写了个滚木
        //警告：init并不生效，一定要手动定义这三条！！！
        /*formulas.each(formula -> {
            if(formula.inputs.contains(c -> c instanceof ConsumeItems)) hasItems = true;
            if(formula.inputs.contains(c -> c instanceof ConsumeLiquidBase)) hasLiquids = true;
            //if(formula.outputItems != null) outputsItem = true;
            if(formula.outputLiquids != null) outputsLiquid = true;
            if(formula.inputs.contains(c -> c instanceof ConsumePower)) {
                consumesPower = true;
                hasPower = true;
            }
        });*/

        //耗电
        if(consumesPower && hasPower && whetherConsumesPower()) {
            consume(new ConsumePowerDynamic(build -> {
                if(build instanceof MutilCrafter.MultipleCrafterBuild mcb && mcb.validFormula() &&
                        mcb.formula.inputs.contains(c -> c instanceof ConsumePower) &&
                        mcb.shouldConsume() && mcb.efficiencyScale() > 0)
                    return ((ConsumePower)mcb.formula.inputs.find(c -> c instanceof ConsumePower)).usage;
                return 0f;
            })
            {
                @Override
                public float efficiency(Building b){
                    return Mathf.zero(requestedPower(b)) ? 1f : b.power.status;
                }
            });
        }

        super.init();
    }

    @Override
    public void load(){
        super.load();

        drawer.load(this);
    }

    @Override
    public void drawPlanRegion(BuildPlan plan, Eachable<BuildPlan> list){
        drawer.drawPlan(this, plan, list);
    }

    public String partName(int index){
        return name + "-work-" + index;
    }

    public int planConfigIndex(BuildPlan plan){
        if(formulas.isEmpty()) return 0;
        int index = plan.config instanceof Integer value ? value : 0;
        return Mathf.clamp(index, 0, formulas.size - 1);
    }

    @Override
    public void drawPlanConfig(BuildPlan plan, Eachable<BuildPlan> list){
        String work = partName(planConfigIndex(plan));
        if(Core.atlas.has(work)){
            Draw.rect(work, plan.drawx(), plan.drawy());
        }
    }

    @Override
    public TextureRegion[] icons(){
        return drawer.finalIcons(this);
        //return new TextureRegion[]{region};
    }

    @Override
    public void setStats() {
        super.setStats();

        stats.add(new Stat("craftlist", StatCat.crafting), table -> {
            table.row();

            formulas.each(formula -> table.table(Styles.grayPanel, row -> {
                //物品-液体-耗电-底框

                if(formula.inputs.any()) {
                    row.add("[accent]" + Core.bundle.format("stat.input") + ":[]").left().pad(4f).padTop(4f).padLeft(4f).row();

                    if(formula.inputItems() != null)
                        row.table(add -> formula.inputItems().each(stack -> add.add(StatValues.displayItem(stack.item, stack.amount, formula.craftTime, true)).pad(4f).padLeft(4f))).left();
                    if(formula.inputLiquids() != null)
                        row.table(add -> formula.inputLiquids().each(stack -> add.add(StatValues.displayLiquid(stack.liquid, stack.amount * 60, true)).pad(4f))).left();

                    row.row();
                }

                if(formula.outputItems != null || formula.outputLiquids != null) {
                    row.add("[accent]" + Core.bundle.format("stat.output") + ":[]").left().pad(4f).padLeft(4f).row();

                    if(formula.outputItems != null)
                        row.table(add -> formula.outputItems.each(stack -> add.add(StatValues.displayItem(stack.item, stack.amount, formula.craftTime, true)).pad(4f).padLeft(4f))).left();
                    if(formula.outputLiquids != null)
                        row.table(add -> formula.outputLiquids.each(stack -> add.add(StatValues.displayLiquid(stack.liquid, stack.amount * 60, true)).pad(4f))).left();

                    row.row();
                }

                if(formula.inputPower() != 0f) {
                    //耗电量: 600
                    row.add("[accent]" +
                        Core.bundle.format("stat.poweruse") + ":" +
                        Iconc.power + "[]" +
                        Strings.fixed(formula.inputPower() * 60,0) +
                        StatUnit.powerSecond.localized()
                    ).left().pad(4f).padLeft(4f).row();
                }

                    //生产时间: 6.00秒
                row.add("[accent]" +
                    Core.bundle.format("stat.productiontime") + ": []" +
                    Strings.autoFixed(formula.craftTime / 60f, 2) +
                    StatUnit.seconds.localized()
                ).left().pad(4f).padLeft(4f).padBottom(4f).row();

                row.left();
            }).left().growX().pad(4f).row());
        });
    }

    @Override
    public void setBars() {
        addBar("health", entity -> new Bar("stat.health", Pal.health, entity::healthf).blink(Color.white));

        if(consPower != null){
            boolean buffered = consPower.buffered;
            float capacity = consPower.capacity;

            addBar("power", entity -> new Bar(
                    () -> buffered ? Core.bundle.format("bar.poweramount", Float.isNaN(entity.power.status * capacity) ? "<ERROR>" : UI.formatAmount((int)(entity.power.status * capacity))) :
                            Core.bundle.get("bar.power"),
                    () -> Pal.powerBar,
                    () -> Mathf.zero(consPower.requestedPower(entity)) && entity.power.graph.getPowerProduced() + entity.power.graph.getBatteryStored() > 0f ? 1f : entity.power.status)
            );
        }

        if(hasLiquids){
            boolean added = false;

            for(var consl : consumers){
                if(consl instanceof ConsumeLiquid liq){
                    added = true;
                    addLiquidBar(liq.liquid);
                }else if(consl instanceof ConsumeLiquids multi){
                    added = true;
                    for(var stack : multi.liquids){
                        addLiquidBar(stack.liquid);
                    }
                }
            }
            if(!added){
                addLiquidBar(build -> build.liquids.current());
            }
        }

        /*addBar("efficiency", (MutilCrafter.MultipleCrafterBuild e) -> new Bar(
                () -> Core.bundle.format("bar.efficiency", (int)(e.efficiency * 100)),
                () -> Pal.lightOrange,
                () -> e.efficiency
        ));*/
    }

    public boolean whetherConsumesPower() {
        for(var formula : formulas) {
            for(var consumer : formula.inputs) {
                if(consumer instanceof ConsumePower) return true;
            }
        }

        return false;
    }

    public class MultipleCrafterBuild extends Building {
        public @Nullable Formula formula = null;
        public int idx = 0;
        public float progress = 0f;
        public float totalProgress = 0f;
        public float warmup = 0f;//只影响动画的开机速度

        public boolean validFormula() {return formula != null;}

        @Override
        public void updateConsumption() {
            super.updateConsumption();

            if (update && this.efficiency > 0.0F && validFormula() && formula.inputs.any()) {
                formula.inputs.each(cons -> cons.update(this));
            }
        }

        @Override
        public void updateTile() {
            if(formulas.isEmpty()) return;
            //？数组越位警告，补了个限位器
            idx = Mathf.clamp(idx, 0, formulas.size - 1);
            formula = formulas.get(idx);

            if(!validFormula()) return;

            if(efficiency > 0 && enabled) {//补逻辑控制启停
                progress += getProgressIncrease(formula.craftTime);
                warmup = Mathf.approachDelta(warmup, warmupTarget(), formula.warmupSpeed);

                var outputLiquids = formula.outputLiquids;
                if(outputLiquids != null){
                    float inc = getProgressIncrease(1f);
                    for(var output : outputLiquids){
                        handleLiquid(this, output.liquid, Math.min(output.amount * inc, liquidCapacity - liquids.get(output.liquid)));
                    }
                }

                if(wasVisible && Mathf.chanceDelta(formula.updateEffectChance)){
                    formula.updateEffect.at(x + Mathf.range(size * formula.updateEffectSpread), y + Mathf.range(size * formula.updateEffectSpread));
                }
            }else warmup = Mathf.approachDelta(warmup, 0f, formula.warmupSpeed);

            totalProgress += warmup * Time.delta;

            if(progress >= 1f){
                craft();
            }

            dumpOutputs();
        }

        @Override//无变化
        public float getProgressIncrease(float baseTime){
            if(ignoreLiquidFullness){
                return super.getProgressIncrease(baseTime);
            }

            float scaling = 1f, max = 1f;
            if(formula.outputLiquids != null){
                max = 0f;
                for(var s : formula.outputLiquids){
                    float value = (liquidCapacity - liquids.get(s.liquid)) / (s.amount * edelta());
                    scaling = Math.min(scaling, value);
                    max = Math.max(max, value);
                }
            }

            return super.getProgressIncrease(baseTime) * (dumpExtraLiquid ? Math.min(max, 1f) : scaling);
        }
        @Override
        public float totalProgress(){//draw需要，合着绑这里了
            return totalProgress;
        }
        //没绑draw也没有实际功能？？臭猫给绑滚木上了？
        public float warmupTarget() {return 1f;}
        @Override
        public float warmup() {return warmup;}

        public void craft() {
            consume();

            var outputItems = formula.outputItems;
            if(outputItems != null){
                for(var output : outputItems){
                    for(int i = 0; i < output.amount; i++){
                        offload(output.item);
                    }
                }
            }

            if(wasVisible) formula.craftEffect.at(x, y);
            progress %= 1f;
        }

        public void dumpOutputs(){

            if(timer(timerDump, dumpTime / timeScale) && formula.outputItems != null)
                formula.outputItems.each(stack ->
                        items.has(stack.item), stack ->
                        dump(stack.item));

            if(formula.outputLiquids != null && formula.outputLiquids.any()) {
                for(int i = 0; i < formula.outputLiquids.size; i++){
                    int dir = formula.liquidOutputDirections.length > i ? formula.liquidOutputDirections[i] : -1;

                    var dump = formula.outputLiquids.get(i).liquid;
                    if(liquids.get(dump) >= 0.001f) dumpLiquid(dump, 2f, dir);
                }
            }
        }

        @Override
        public void consume() {
            formula.inputs.each(consumer -> consumer.trigger(this));
        }

        @Override
        public void draw(){
            super.draw();
            drawer.draw(this);

            //依据配方选择改变花纹  idx从0开始
            //String work = partName(idx);
            if(Core.atlas.has(partName(idx))){
                Draw.rect(partName(idx), x, y);
                Draw.z(Layer.block);
            }
        }

        //public String partName(int index){return block.name + "-work-" + index;}

        @Override
        public void drawLight(){
            super.drawLight();
            drawer.drawLight(this);
        }

        @Override
        public boolean shouldAmbientSound(){
            return efficiency > 0;
        }

        @Override
        public boolean shouldConsume(){
            if(!validFormula()) return false;

            //effiency清空 要不然会一直跑draw
            if(formula.inputItems() != null
                    && !items.has(formula.inputItems().toArray(ItemStack.class))){
                return false;
            }
            if(formula.inputLiquids() != null){
                for(var stack : formula.inputLiquids()){
                    if(liquids.get(stack.liquid) <= 0.001f) return false;
                }
            }

            var outputItems = formula.outputItems;
            if(outputItems != null){
                for(var output : outputItems){
                    if(items.get(output.item) + output.amount > itemCapacity){
                        return false;
                    }
                }
            }

            var outputLiquids = formula.outputLiquids;
            if(outputLiquids != null && !ignoreLiquidFullness){
                boolean allFull = true;
                for(var output : outputLiquids){
                    if(liquids.get(output.liquid) >= liquidCapacity - 0.001f){
                        if(!dumpExtraLiquid){
                            return false;
                        }
                    }else{
                        allFull = false;
                    }
                }

                if(allFull){
                    return false;
                }
            }

            return enabled;
        }

        @Override
        public boolean acceptItem(Building source, Item item) {
            //如果配方为空，不接受物品(一般而言也不会配方为空，毕竟idx=0)
            if(!validFormula()) return false;

            for(var consume : formula.inputs) {
                if(!(consume instanceof ConsumeItems)) continue;

                //如果但凡当前配方有需要该物品且未满，接受
                //判断已经把非ConsumeItems的全过滤了，放心强转
                for(var stack : ((ConsumeItems)consume).items) {
                    if(stack.item == item) return items.get(item) < getMaximumAccepted(item);
                }
            }

            return false;
        }

        @Override
        public boolean acceptLiquid(Building source, Liquid liquid) {
            if(!validFormula()) return false;
            if(formula.inputLiquids() == null || !block.hasLiquids) return false;

            for(var stack : formula.inputLiquids())
                if(liquid == stack.liquid) return true;

            return false;
        }

        @Override @Nullable
        public Object config() {
            return idx;//怎么用的是lastConfig
        }
        @Override
        public void control(LAccess access, double value, double p2, double p3, double p4){
            if(access == LAccess.config){
                //configured会按idx的类型分发到config那边
                configured(null, (int)value);
                return;
            }
            super.control(access, value, p2, p3, p4);
        }

        @Override
        public void buildConfiguration(Table table) {
            super.buildConfiguration(table);

            if (formulas == null || formulas.isEmpty()) return;

            table.row();
            for (int i = 0; i < formulas.size; i++) {
                Formula r = formulas.get(i);
                int _idx = i;

                Button btn = table.button(b -> {
                    b.defaults().pad(4f).left();

                    b.table(row -> {
                        if(r.inputs.any()) {
                            if(r.inputItems() != null) r.inputItems().each(stack -> row.add(StatValues.displayItem(stack.item, stack.amount)).left().padRight(6f));
                            if(r.inputLiquids() != null) r.inputLiquids().each(stack -> row.add(StatValues.displayLiquid(stack.liquid, stack.amount * 60, true)).left().padRight(6f));
                        } else row.add("[red]N.[yellow]U.[blue]L.[green]L.[]").padRight(6f);

                        row.add(String.valueOf(Iconc.right)).padLeft(6f).padRight(12f);

                        if(r.outputItems != null || r.outputLiquids != null) {
                            if(r.outputItems != null) r.outputItems.each(stack -> row.add(StatValues.displayItem(stack.item, stack.amount)).left().padRight(6f));
                            if(r.outputLiquids != null) r.outputLiquids.each(stack -> row.add(StatValues.displayLiquid(stack.liquid, stack.amount * 60, true)).left().padRight(6f));
                        } else row.add("[red]N.[yellow]U.[blue]L.[green]L.[]").padRight(6f);

                        //row.add(StatUnit.seconds.localized()).padLeft(6f).padRight(12f);
                        row.add(Strings.autoFixed(r.craftTime / 60f, 2) + StatUnit.seconds.localized()).padLeft(6f).padRight(12f);

                        if(r.inputPower() != 0f) {
                            row.add("[accent]" + Iconc.power + "[]" + r.inputPower() * 60f).padRight(12f);
                            //row.add("+").padRight(12f);
                        }


                    });
                }, Styles.flatTogglet, () -> {
                    if (_idx != idx) configure(_idx);
                }).growX().margin(6f).get();

                btn.update(() -> btn.setChecked(_idx == idx));

                table.row();
            }
        }

        @Override
        public void displayConsumption(Table table) {
            if(!validFormula()) return;

            table.left();
            formula.inputs.each(cons -> !(cons.optional && cons.booster), cons -> cons.build(this, table));
        }

        @Override
        public void write(Writes write) {
            super.write(write);
            write.i(idx);
            write.f(progress);
            write.f(warmup);
        }

        @Override
        public void read(Reads read, byte revision) {
            super.read(read, revision);
            idx = read.i();
            progress = read.f();
            warmup = read.f();
        }

        @Override
        public float efficiencyScale() {
            if(!validFormula()) return 0f;
            if(cheating()) return 1f;

            if(formula.inputItems() != null)
                if(!items.has(formula.inputItems().toArray(ItemStack.class)))
                    return 0f;

            if(formula.inputLiquids() != null)
                for(var stack : formula.inputLiquids())
                    if(liquids.get(stack.liquid) <= 0.001f) return 0f;

            return super.efficiencyScale();
        }
    }
}