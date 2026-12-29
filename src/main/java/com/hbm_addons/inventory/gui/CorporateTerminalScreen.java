package com.hbm_addons.inventory.gui;

import com.hbm.extprop.HbmPlayerProps;
import com.hbm.network.PacketHandler;
import com.hbm_addons.client.*;
import com.hbm_addons.config.AddonConfig;
import com.hbm_addons.network.server.TerminalRequestPacket;
import com.hbm_addons.quests.*;
import com.hbm_addons.terminal.*;
import com.hbm.util.ResLocation;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;
import java.util.*;

/** Четыре представления существующего прогресса; UI не выдаёт наград и не открывает рецепты. */
public final class CorporateTerminalScreen extends Screen {
    private static final ResourceLocation TEXTURE=ResLocation.ResLocation("textures/gui/corporate_terminal.png");
    public enum View { CHAT, TASKS, RECIPES, STATUS }
    private View view=View.CHAT;
    private int left,right,header,top,bottom,footer,controls,ticks,scroll,listScroll,detailScroll;
    private boolean completed;
    private String query="",selected="";
    private EditBox search;
    private Button activeButton,completedButton,readButton;
    private final List<Button> tabs=new ArrayList<>();
    private final TerminalScroll chatScroll=new TerminalScroll();
    private final Map<String,Integer> variants=new HashMap<>();
    private final List<SlotHit> slots=new ArrayList<>();
    private record SlotHit(int x,int y,String key,TerminalRecipe.Slot slot) {}

    public CorporateTerminalScreen(){super(Component.translatable("hbm.intro.terminal.title"));}
    @Override protected void init(){
        left=Math.max(18,(int)Math.ceil(width*0.075));right=width-left;
        header=Math.max(12,(int)Math.ceil(height*0.1));controls=header+42;top=controls+26;
        footer=height-header-20;bottom=Math.max(top+12,footer-6);
        tabs.clear();
        int tabWidth=(right-left)/4;
        for(View target:View.values())tabs.add(button("hbm.terminal.tab."+target.name().toLowerCase(Locale.ROOT),left+target.ordinal()*tabWidth,header+16,tabWidth-3,b->{view=target;scroll=0;updateWidgets();}));
        activeButton=button("hbm.terminal.active",left,controls,Math.min(120,(right-left)/2-2),b->{completed=false;scroll=0;});
        completedButton=button("hbm.terminal.completed",left+(right-left)/2,controls,Math.min(120,(right-left)/2-2),b->{completed=true;scroll=0;});
        search=new EditBox(font,left+3,controls+5,Math.max(35,right-left-8),14,Component.translatable("hbm.terminal.search"));
        search.setBordered(false);search.setTextColor(0x82ED9D);search.setMaxLength(128);search.setValue(query);
        search.setHint(Component.translatable("hbm.terminal.search"));
        search.setResponder(value->{query=value;listScroll=0;detailScroll=0;});addRenderableWidget(search);
        readButton=button("hbm.terminal.read",left,footer,Math.min(right-left,190),b->{
            if(minecraft!=null&&minecraft.getConnection()!=null)PacketHandler.sendToServer(new TerminalRequestPacket(true));
        });
        updateWidgets();request();
    }
    private Button button(String key,int x,int y,int w,Button.OnPress action){
        return addRenderableWidget(Button.builder(Component.translatable(key),action).bounds(x,y,Math.max(20,w),20).build(TerminalButton::new));
    }
    private void request(){if(minecraft!=null&&minecraft.getConnection()!=null)PacketHandler.sendToServer(new TerminalRequestPacket(false));}
    @Override public void tick(){super.tick();if(search!=null)search.tick();if(++ticks%40==0)request();}
    private void updateWidgets(){
        if(search==null)return;
        search.visible=view==View.RECIPES;
        if(!search.visible)search.setFocused(false);
        activeButton.visible=completedButton.visible=view==View.TASKS;
        readButton.visible=view==View.CHAT&&!IntroClientState.introSeen()&&TerminalClientState.enabled();
        readButton.active=TerminalClientState.terminal()==com.hbm_addons.intro.TerminalState.ACTIVE;
    }
    public static List<TerminalRecipe> filterRecipes(List<TerminalRecipe> rows,String query,String machine){
        return TerminalRecipeSearch.filter(rows,query,machine);
    }
    @Override public void render(GuiGraphics g,int mouseX,int mouseY,float partialTick){
        renderBackground(g);g.blit(TEXTURE,0,0,width,height,0,0,1536,1024,1536,1024);
        g.drawString(font,title,left,header,0x82ED9D,false);slots.clear();updateWidgets();
        bottom=Math.max(top+12,readButton.visible?footer-6:height-header-4);
        if(!AddonConfig.enableAddons||!AddonConfig.enableQuests){g.drawWordWrap(font,Component.translatable("hbm.terminal.disabled"),left,top,right-left,0x82ED9D);return;}
        if(view==View.RECIPES){
            g.fill(left,controls,right,controls+20,0xB508190E);
            renderRecipes(g,mouseX,mouseY);
        }else if(view==View.CHAT)renderChat(g);
        else if(view==View.TASKS)renderTasks(g);
        else renderStatus(g);
        super.render(g,mouseX,mouseY,partialTick);
        if(view==View.TASKS){Button section=completed?completedButton:activeButton;g.fill(section.getX()+2,section.getY()+18,section.getX()+section.getWidth()-2,section.getY()+20,0xFFB7FFB6);}
        Button selectedTab=tabs.get(view.ordinal());
        g.fill(selectedTab.getX()+2,selectedTab.getY()+18,selectedTab.getX()+selectedTab.getWidth()-2,selectedTab.getY()+20,0xFFB7FFB6);
        for(var hit:slots)if(hover(hit,mouseX,mouseY)){
            ItemStack stack=stack(hit);
            List<Component> tip=new ArrayList<>();tip.add(hit.slot().label());tip.add(TerminalCatalog.safeName(stack));
            tip.add(Component.literal(stack.getCount()+" × "+Objects.requireNonNull(net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(stack.getItem()))));
            if(hit.slot().variants().size()>1)tip.add(Component.translatable("hbm.terminal.variants",hit.slot().variants().size()));
            g.renderComponentTooltip(font,tip,mouseX,mouseY);break;
        }
    }
    private void renderChat(GuiGraphics g){
        List<Component> lines=new ArrayList<>();
        for(var message:TerminalClientState.chat()){
            lines.add(Component.translatable(message.player()?"hbm.terminal.player":"hbm.terminal.ai"));lines.add(message.text());lines.add(Component.empty());
        }
        if(lines.isEmpty())lines.add(Component.translatable("hbm.terminal.chat_empty"));
        int total=height(lines,right-left);chatScroll.layout(total,bottom-top);
        g.enableScissor(left,top,right,bottom);drawLines(g,lines,left,top-chatScroll.offset(),right-left);g.disableScissor();
        scrollbar(g,right-2,chatScroll.offset(),chatScroll.max());
    }
    private List<Component> questLines(){
        List<Component> lines=new ArrayList<>();List<QuestDefinition> quests=new ArrayList<>();
        var instances=QuestManager.getClientPlayerQuests();
        if(completed){
            Set<String> ids=new HashSet<>(QuestManager.getCompletedQuestsClient());
            instances.values().stream().filter(QuestInstance::isCompleted).forEach(q->ids.add(q.getQuestId()));
            ids.stream().sorted().map(HBMQuests::getQuest).filter(Objects::nonNull).forEach(quests::add);
        }else QuestManager.getActiveQuestsClient().stream().map(q->HBMQuests.getQuest(q.getQuestId())).filter(Objects::nonNull).sorted(Comparator.comparing(QuestDefinition::getId)).forEach(quests::add);
        for(var quest:quests){
            lines.add(Component.translatable(quest.getTitleKey()));lines.add(Component.translatable(quest.getDescriptionKey()));
            lines.add(Component.translatable("hbm.terminal.criteria"));
            if(!quest.objectives().isEmpty()){
                var instance=instances.get(quest.getId());
                for(var goal:quest.objectives())lines.add(goal.label(completed?goal.count():instance==null?0:instance.progress(goal.id())));
            }else if(HBMQuests.isStory(quest.getId()))lines.add(Component.translatable("hbm.terminal.criteria."+quest.getId()));
            else {
                quest.getRequiredItems().forEach(s->lines.add(Component.literal(s.getCount()+" × ").append(s.getHoverName())));
                if(!quest.getRequiredAnyOf().isEmpty()){
                    lines.add(Component.translatable("hbm.terminal.any_of"));quest.getRequiredAnyOf().forEach(s->lines.add(Component.literal(s.getCount()+" × ").append(s.getHoverName())));
                }
                if(quest.getRequiredAchievement()!=null)lines.add(Component.literal(quest.getRequiredAchievement().toString()));
            }
            var rewards=HBMQuests.isStory(quest.getId())?HBMQuests.storyRewards(quest.getId()):quest.getRewards();
            if(!rewards.isEmpty()||quest.getExpReward()>0){
                lines.add(Component.translatable("hbm.quest.rewards"));
                for(var reward:rewards)lines.add(Component.literal(reward.getCount()+" × ").append(reward.getHoverName()));
                if(quest.getExpReward()>0)lines.add(Component.translatable("hbm.quest.reward_xp",quest.getExpReward()));
            }
            lines.add(Component.translatable(completed?"hbm.intro.done":"hbm.intro.pending"));lines.add(Component.empty());
        }
        if(lines.isEmpty())lines.add(Component.translatable(completed?"hbm.terminal.completed_empty":"hbm.intro.quest.none"));return lines;
    }
    private void renderTasks(GuiGraphics g){renderText(g,questLines());}
    private void renderStatus(GuiGraphics g){
        List<Component> lines=new ArrayList<>();var player=minecraft.player;
        if(player!=null){
            lines.add(Component.translatable("hbm.terminal.health",String.format(Locale.ROOT,"%.1f / %.1f",player.getHealth(),player.getMaxHealth())));
            lines.add(Component.translatable("hbm.terminal.food",player.getFoodData().getFoodLevel(),String.format(Locale.ROOT,"%.1f",player.getFoodData().getSaturationLevel())));
            lines.add(Component.translatable("hbm.terminal.armor",player.getArmorValue()));
            lines.add(Component.translatable("hbm.terminal.air",player.getAirSupply(),player.getMaxAirSupply()));
            lines.add(Component.translatable("hbm.terminal.experience",player.experienceLevel));
            var props=HbmPlayerProps.getData(player);
            if(props!=null){lines.add(Component.translatable("hbm.terminal.shield",props.getShield(),props.getMaxShield()));lines.add(Component.translatable("hbm.terminal.stamina",props.getStamina()));}
        }
        lines.add(Component.empty());
        lines.add(Component.translatable("hbm.terminal.device",Component.translatable(TerminalClientState.terminal()==com.hbm_addons.intro.TerminalState.ACTIVE?"hbm.terminal.online":"hbm.terminal.offline")));
        lines.add(Component.translatable("hbm.terminal.connection",Component.translatable(minecraft.getConnection()!=null?"hbm.terminal.connected":"hbm.terminal.disconnected")));
        lines.add(Component.translatable("hbm.terminal.catalog_status",TerminalClientState.recipes().size()));
        lines.add(Component.translatable("hbm.terminal.power",Component.translatable("hbm.terminal.not_connected")));
        lines.add(Component.translatable("hbm.terminal.radio",Component.translatable("hbm.terminal.not_connected")));
        renderText(g,lines);
    }
    private int split(){return left+Math.max(72,(right-left)*2/5);}
    private int gridColumns(){return Math.max(1,(split()-left-7)/30);}
    private int gridMax(int count){return Math.max(0,((count+gridColumns()-1)/gridColumns())*30-(bottom-top-15));}
    private void choose(TerminalRecipe row){if(!selected.equals(row.id())){selected=row.id();detailScroll=0;variants.clear();}}
    private void renderRecipes(GuiGraphics g,int mouseX,int mouseY){
        var rows=filterRecipes(TerminalClientState.recipes(),query,"");
        int split=split(),listTop=top+15,columns=gridColumns();
        g.drawString(font,Component.translatable("hbm.terminal.results",rows.size()),left,top,0x82ED9D,false);
        if(rows.isEmpty()){selected="";g.drawWordWrap(font,Component.translatable("hbm.terminal.recipes_empty"),left,listTop,right-left,0x82ED9D);return;}
        if(rows.stream().noneMatch(row->row.id().equals(selected)))choose(rows.get(0));
        listScroll=Math.max(0,Math.min(listScroll,gridMax(rows.size())));
        g.enableScissor(left,listTop,split-4,bottom);
        for(int i=0;i<rows.size();i++){
            var row=rows.get(i);int x=left+i%columns*30,y=listTop+i/columns*30-listScroll;
            if(y+28<=listTop||y>=bottom)continue;
            if(mouseX>=x&&mouseX<x+28&&mouseY>=Math.max(y,listTop)&&mouseY<Math.min(y+28,bottom))choose(row);
            boolean current=row.id().equals(selected);
            g.fill(x,y,x+28,y+28,current?0xE526482B:0xB508190E);
            g.renderOutline(x,y,28,28,current?0xFFB7FFB6:0xFF376C48);
            var icon=row.outputs().get(0).variants().get(0);renderIcon(g,icon,x+6,y+6);
        }
        g.disableScissor();g.fill(split,top,split+1,bottom,0xFF376C48);
        var row=rows.stream().filter(r->r.id().equals(selected)).findFirst().orElseThrow();
        int x=split+9,w=right-x-4;
        var heading=List.of(row.title(),TerminalCatalog.machineName(row.machine()));
        int inColumns=row.gridWidth()>0?row.gridWidth():Math.min(3,row.inputs().size());
        int inRows=row.gridHeight()>0?row.gridHeight():(row.inputs().size()+inColumns-1)/inColumns;
        int outColumns=Math.min(3,row.outputs().size()),outRows=(row.outputs().size()+outColumns-1)/outColumns;
        boolean horizontal=w>=inColumns*20+24+outColumns*20;
        int diagramHeight=horizontal?Math.max(inRows,outRows)*20:inRows*20+20+outRows*20;
        int total=height(heading,w)+18+diagramHeight+6+height(row.notes(),w);
        detailScroll=Math.max(0,Math.min(detailScroll,Math.max(0,total-(bottom-top))));
        g.enableScissor(x,top,right-3,bottom);int y=drawLines(g,heading,x,top-detailScroll,w)+6;
        int outX=horizontal?x+inColumns*20+24:x;
        int outY=horizontal?y+12:y+12+inRows*20+20;
        g.drawString(font,Component.translatable("gui.recipe.input"),x,y,0x82ED9D,false);
        g.drawString(font,Component.translatable("gui.recipe.output"),outX,outY-12,0x82ED9D,false);
        drawRecipeGrid(g,row.inputs(),row.inputCells(),inColumns,inRows,row.id()+"/in/",x,y+12);
        drawRecipeGrid(g,row.outputs(),List.of(),outColumns,outRows,row.id()+"/out/",outX,outY);
        if(horizontal)g.drawString(font,"→",x+inColumns*20+5,y+14,0xB7FFB6,false);
        else g.drawString(font,"↓",x+4,y+12+inRows*20+2,0xB7FFB6,false);
        drawLines(g,row.notes(),x,y+12+diagramHeight+6,w);g.disableScissor();
        scrollbar(g,right-2,detailScroll,Math.max(0,total-(bottom-top)));
        scrollbar(g,split-3,listScroll,gridMax(rows.size()));
    }
    private void drawRecipeGrid(GuiGraphics g,List<TerminalRecipe.Slot> values,List<Integer> cells,int columns,int rows,String key,int x,int y){
        for(int i=0;i<columns*rows;i++){
            int sx=x+i%columns*20,sy=y+i/columns*20;
            g.fill(sx,sy,sx+18,sy+18,0xE508190E);g.renderOutline(sx,sy,18,18,0xFF376C48);
        }
        for(int i=0;i<values.size();i++){
            int cell=cells.size()==values.size()?cells.get(i):i;
            if(cell<0||cell>=columns*rows)continue;
            var hit=new SlotHit(x+cell%columns*20+1,y+cell/columns*20+1,key+i,values.get(i));slots.add(hit);
            ItemStack stack=stack(hit);renderIcon(g,stack,hit.x(),hit.y());
            if(!TerminalCatalog.isFluidIcon(stack))g.renderItemDecorations(font,stack,hit.x(),hit.y());
        }
    }
    private void renderIcon(GuiGraphics g,ItemStack stack,int x,int y){
        if(!TerminalCatalog.isFluidIcon(stack)){g.renderItem(stack,x,y);return;}
        var fluid=com.hbm.inventory.fluid.Fluids.fromID(stack.getDamageValue());
        g.fill(x,y,x+16,y+16,0xFF000000|fluid.getColor());
        if(fluid.getTexture()!=null)g.blit(fluid.getTexture(),x+1,y+1,14,14,0,0,16,16,16,16);
        g.renderOutline(x,y,16,16,0xFF82ED9D);
    }
    private ItemStack stack(SlotHit hit){var choices=hit.slot().variants();int index=variants.getOrDefault(hit.key(),(int)(Util.getMillis()/1000));return choices.get(Math.floorMod(index,choices.size()));}
    private boolean hover(SlotHit hit,double x,double y){return x>=hit.x()&&x<hit.x()+18&&y>=Math.max(top,hit.y())&&y<Math.min(bottom,hit.y()+18);}
    private int height(List<Component> lines,int w){return lines.stream().mapToInt(line->Math.max(1,font.split(line,Math.max(15,w)).size())*12).sum();}
    private int drawLines(GuiGraphics g,List<Component> lines,int x,int y,int w){
        for(var text:lines){var wrapped=font.split(text,Math.max(15,w));if(wrapped.isEmpty())y+=12;else for(var line:wrapped){g.drawString(font,line,x,y,0x82ED9D,false);y+=12;}}return y;
    }
    private void renderText(GuiGraphics g,List<Component> lines){scroll=Math.max(0,Math.min(scroll,Math.max(0,height(lines,right-left)-(bottom-top))));g.enableScissor(left,top,right,bottom);drawLines(g,lines,left,top-scroll,right-left);g.disableScissor();scrollbar(g,right-2,scroll,Math.max(0,height(lines,right-left)-(bottom-top)));}
    private void scrollbar(GuiGraphics g,int x,int offset,int max){if(max<=0)return;int h=bottom-top,thumb=Math.max(8,h*h/(h+max));int y=top+(h-thumb)*offset/max;g.fill(x,top,x+2,bottom,0xFF183B23);g.fill(x,y,x+2,y+thumb,0xFF82ED9D);}
    @Override public boolean mouseScrolled(double x,double y,double delta){
        if(y<top||y>bottom)return super.mouseScrolled(x,y,delta);
        int move=(int)-Math.round(delta*24);
        if(view==View.CHAT)chatScroll.move(move);
        else if(view==View.RECIPES){if(x<split())listScroll=Math.max(0,listScroll+move);else detailScroll=Math.max(0,detailScroll+move);}
        else scroll=Math.max(0,scroll+move);return true;
    }
    @Override public boolean mouseClicked(double x,double y,int button){
        if(view==View.RECIPES&&button==0){
            for(var hit:slots)if(hover(hit,x,y)){int current=variants.getOrDefault(hit.key(),(int)(Util.getMillis()/1000));variants.put(hit.key(),current+1);return true;}
            if(x>=left&&x<split()&&y>=top+15&&y<bottom){var rows=filterRecipes(TerminalClientState.recipes(),query,"");int index=(int)(y-(top+15)+listScroll)/30*gridColumns()+(int)(x-left)/30;if(index>=0&&index<rows.size()){selected=rows.get(index).id();detailScroll=0;variants.clear();return true;}}
        }
        return super.mouseClicked(x,y,button);
    }
    @Override public boolean keyPressed(int key,int scan,int modifiers){if(view==View.RECIPES&&key==GLFW.GLFW_KEY_F&&hasControlDown()){setFocused(search);search.setFocused(true);return true;}return super.keyPressed(key,scan,modifiers);}
    @Override public boolean isPauseScreen(){return false;}
    private static final class TerminalButton extends Button {
        TerminalButton(Builder builder){super(builder);}
        @Override protected void renderWidget(GuiGraphics g,int mouseX,int mouseY,float tick){
            boolean highlighted=isHoveredOrFocused();int color=!active?0x41694D:highlighted?0xB7FFB6:0x82ED9D;
            g.fill(getX(),getY(),getX()+getWidth(),getY()+getHeight(),highlighted?0xE51A3C25:0xB508190E);
            g.renderOutline(getX(),getY(),getWidth(),getHeight(),0xFF000000|color);renderScrollingString(g,net.minecraft.client.Minecraft.getInstance().font,3,color);
        }
    }
}
