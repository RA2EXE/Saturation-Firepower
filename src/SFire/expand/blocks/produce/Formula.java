package SFire.expand.blocks.produce;

import arc.util.*;
import arc.struct.*;
import mindustry.type.*;
import mindustry.entities.*;
import mindustry.content.*;
import mindustry.world.consumers.*;

//第一版制作 @澪肆学妹睡不醒
//第二版修改 @RAidea 修复空多态的[W]

public class Formula {
    public Seq<Consume> inputs = new Seq<>();
    public @Nullable Seq<ItemStack> outputItems = null;
    public @Nullable Seq<LiquidStack> outputLiquids = null;
    
    public int[] liquidOutputDirections = {-1};
    
    public @Nullable Effect craftEffect = Fx.none;
    public Effect updateEffect = Fx.none;
    public float updateEffectChance = 0.04f;
    public float updateEffectSpread = 4f;//半径啊这是
    public float warmupSpeed = 0.019f;//并没有什么吊用，只控制贴图&光效
    
    public float craftTime = 60f;
    
    public Formula() {}
    
    @Nullable
    public Seq<ItemStack> inputItems() {
        if(!inputs.contains(consume -> consume instanceof ConsumeItems)) return null;
        
        Seq<ItemStack> ret = new Seq<>();
        for(var cons : inputs.select(input -> input instanceof ConsumeItems))
            for(var item : ((ConsumeItems)cons).items) ret.add(item);
        
        return ret;
    }
    
    @Nullable
    public Seq<LiquidStack> inputLiquids() {
        if(!inputs.contains(consume -> consume instanceof ConsumeLiquidBase)) return null;
        
        Seq<LiquidStack> ret = new Seq<>();
        for(var cons : inputs.select(input -> input instanceof ConsumeLiquid)) {
            var consl = (ConsumeLiquid)cons;
            ret.add(new LiquidStack(consl.liquid, consl.amount));
        }
        for(var cons : inputs.select(input -> input instanceof ConsumeLiquids))
            for(var liquid : ((ConsumeLiquids)cons).liquids) ret.add(liquid);
        
        return ret;
    }
    
    public float inputPower() {
        if(!inputs.contains(consumer -> consumer instanceof ConsumePower)) return 0f;
        
        return ((ConsumePower)inputs.find(consumer -> consumer instanceof ConsumePower)).usage;
    }
}