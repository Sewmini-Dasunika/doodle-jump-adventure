package com.adventureplatformer.custom;

import com.adventureplatformer.model.*;
import com.adventureplatformer.engine.Reachability;
import java.util.*;
import java.awt.Rectangle;

/** Immutable version-1 level. All positions are world coordinates, Y increases downward. */
public record CustomLevel(String name, World theme, List<Item> items) {
    public static final int MIN_Y=-750, MAX_Y=750, MAX_ITEMS=200;
    public enum Kind { STATIC, MOVING, FADING, GEM, HAZARD, SPAWN, GOAL }
    public record Item(Kind kind,int x,int y,int width) {
        public Item { Objects.requireNonNull(kind); }
        public boolean platform(){return kind==Kind.STATIC||kind==Kind.MOVING||kind==Kind.FADING;}
        public Platform asPlatform(){if(!platform())throw new IllegalStateException("Not a platform");return new Platform(x,y,width,GameConfig.PLATFORM_HEIGHT);}
        public Rectangle bounds(){return switch(kind){
            case STATIC,MOVING,FADING -> new Rectangle(x,y,width,14);
            case GEM -> new Rectangle(x,y,14,14);
            case HAZARD -> new Rectangle(x,y,width,24);
            case SPAWN,GOAL -> new Rectangle(x-16,y-40,32,40);
        };}
    }
    public CustomLevel { Objects.requireNonNull(name);Objects.requireNonNull(theme);items=List.copyOf(items); }
    public static CustomLevel example(){
        var list=new ArrayList<Item>();
        for(int i=0;i<8;i++){int x=180+(i%2)*40,y=690-i*85;list.add(new Item(Kind.STATIC,x,y,100));if(i==3||i==5)list.add(new Item(Kind.GEM,x+43,y-30,14));}
        list.add(new Item(Kind.SPAWN,230,690,32));list.add(new Item(Kind.GOAL,270,95,32));
        list.add(new Item(Kind.MOVING,25,390,90));list.add(new Item(Kind.FADING,350,280,90));list.add(new Item(Kind.HAZARD,20,610,60));
        return new CustomLevel("My adventure",World.SKY,list);
    }
    public Item marker(Kind kind){return items.stream().filter(i->i.kind()==kind).findFirst().orElseThrow();}
    private static boolean supports(Item p,Item m){return p.kind()==Kind.STATIC&&p.y()==m.y()&&p.x()+p.width()/2==m.x();}
    public Platform markerPlatform(Kind kind){Item m=marker(kind);return items.stream().filter(p->supports(p,m)).findFirst().orElseThrow().asPlatform();}
    public List<String> validate(){
        var errors=new ArrayList<String>();
        if(!name.matches("[A-Za-z0-9 _.-]{1,40}")||name.isBlank())errors.add("Name must be 1–40 letters, digits, spaces, dots, underscores or hyphens.");
        if(items.size()>MAX_ITEMS)errors.add("At most 200 objects are allowed.");
        if(!errors.isEmpty())return List.copyOf(errors);
        if(new HashSet<>(items).size()!=items.size())errors.add("Duplicate objects are not allowed.");
        for(Item i:items){
            boolean marker=i.kind()==Kind.SPAWN||i.kind()==Kind.GOAL;
            boolean widthOk=i.platform()?i.width()>=40&&i.width()<=160:i.kind()==Kind.HAZARD?i.width()>=20&&i.width()<=160:i.width()==(marker?32:14);
            if(!widthOk||i.x()<0||i.x()>480||i.y()<MIN_Y||i.y()>MAX_Y){errors.add("Invalid size or coordinates: "+i);continue;}
            Rectangle b=i.bounds();if(b.x<0||b.x+b.width>480||b.y<MIN_Y||b.y+b.height>MAX_Y)errors.add("Out of bounds: "+i.kind()+" at "+i.x()+", "+i.y());
        }
        for(Kind kind:List.of(Kind.SPAWN,Kind.GOAL)){
            var markers=items.stream().filter(i->i.kind()==kind).toList();
            if(markers.size()!=1){errors.add("Exactly one "+kind+" is required.");continue;}
            if(items.stream().filter(p->supports(p,markers.getFirst())).count()!=1)errors.add(kind+" must sit on the center of one static platform.");
        }
        if(!errors.isEmpty())return List.copyOf(errors);
        var spawn=marker(Kind.SPAWN);var goal=marker(Kind.GOAL);
        if(goal.y()>=spawn.y())errors.add("Goal must be above spawn.");
        var hazards=items.stream().filter(i->i.kind()==Kind.HAZARD).map(Item::bounds).toList();
        if(hazards.stream().anyMatch(h->h.intersects(spawn.bounds())||h.intersects(goal.bounds())))errors.add("Hazard overlaps spawn or goal.");
        if(!errors.isEmpty())return List.copyOf(errors);
        var route=items.stream().filter(i->i.kind()==Kind.STATIC).filter(i->hazards.stream().noneMatch(h->h.intersects(new Rectangle(i.x()+i.width()/2-16,i.y()-40,32,40)))).map(Item::asPlatform).sorted(Comparator.comparingDouble(Platform::y).reversed()).toList();
        var reached=new HashSet<Platform>();reached.add(markerPlatform(Kind.SPAWN));
        for(Platform p:route)if(reached.stream().anyMatch(from->Reachability.reachable(from,p,0)))reached.add(p);
        if(!reached.contains(markerPlatform(Kind.GOAL)))errors.add("No conservative static platform route from spawn to goal.");
        return List.copyOf(errors);
    }
    public void requireValid(){var errors=validate();if(!errors.isEmpty())throw new IllegalArgumentException(String.join("\n",errors));}
    public boolean hitsHazard(Player p){return items.stream().filter(i->i.kind()==Kind.HAZARD).anyMatch(i->{var b=i.bounds();return p.x()<b.x+b.width&&p.x()+p.width()>b.x&&p.y()<b.y+b.height&&p.bottom()>b.y;});}
}
