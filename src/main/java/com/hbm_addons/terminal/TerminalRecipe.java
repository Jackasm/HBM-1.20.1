package com.hbm_addons.terminal;

import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import java.util.*;

/** Только отображение подтверждённого сервером рецепта; клиент ничего не крафтит. */
public record TerminalRecipe(String id, String machine, Component title, List<Slot> inputs, List<Slot> outputs, List<Component> notes,
                             int gridWidth, int gridHeight, List<Integer> inputCells) {
    public TerminalRecipe(String id,String machine,Component title,List<Slot> inputs,List<Slot> outputs,List<Component> notes) {
        this(id,machine,title,inputs,outputs,notes,0,0,List.of());
    }
    public record Slot(List<ItemStack> variants, Component label, boolean exactLabel) {
        public Slot(List<ItemStack> variants,Component label){this(variants,label,false);}
        public Component labelFor(ItemStack stack){return exactLabel?label:TerminalCatalog.safeName(stack);}
        public CompoundTag save() {
            CompoundTag tag = new CompoundTag(); ListTag list = new ListTag();
            variants.forEach(stack -> list.add(stack.save(new CompoundTag())));
            tag.putBoolean("exact",exactLabel); tag.put("variants", list); tag.putString("label", Component.Serializer.toJson(label)); return tag;
        }
        public static Slot load(CompoundTag tag) {
            List<ItemStack> variants = new ArrayList<>(); var list = tag.getList("variants", 10);
            for (int i=0;i<list.size();i++) variants.add(ItemStack.of(list.getCompound(i)));
            return new Slot(List.copyOf(variants), Component.Serializer.fromJson(tag.getString("label")),tag.getBoolean("exact"));
        }
    }
    public CompoundTag save() {
        CompoundTag tag=new CompoundTag(); tag.putString("id",id);tag.putString("machine",machine);
        tag.putString("title",Component.Serializer.toJson(title));
        if(gridWidth>0&&gridHeight>0){
            tag.putInt("gridWidth",gridWidth);tag.putInt("gridHeight",gridHeight);
            tag.putIntArray("inputCells",inputCells);
        }
        ListTag in=new ListTag(),out=new ListTag(),extra=new ListTag();
        inputs.forEach(slot->in.add(slot.save()));outputs.forEach(slot->out.add(slot.save()));
        notes.forEach(note->extra.add(StringTag.valueOf(Component.Serializer.toJson(note))));
        tag.put("inputs",in);tag.put("outputs",out);tag.put("notes",extra);return tag;
    }
    public static TerminalRecipe load(CompoundTag tag) {
        List<Slot> in=new ArrayList<>(),out=new ArrayList<>();List<Component> notes=new ArrayList<>();
        var ins=tag.getList("inputs",10);var outs=tag.getList("outputs",10);var extra=tag.getList("notes",8);
        for(int i=0;i<ins.size();i++) in.add(Slot.load(ins.getCompound(i)));
        for(int i=0;i<outs.size();i++) out.add(Slot.load(outs.getCompound(i)));
        for(int i=0;i<extra.size();i++) notes.add(Component.Serializer.fromJson(extra.getString(i)));
        return new TerminalRecipe(tag.getString("id"),tag.getString("machine"),Component.Serializer.fromJson(tag.getString("title")),List.copyOf(in),List.copyOf(out),List.copyOf(notes),
                tag.getInt("gridWidth"),tag.getInt("gridHeight"),Arrays.stream(tag.getIntArray("inputCells")).boxed().toList());
    }
}
