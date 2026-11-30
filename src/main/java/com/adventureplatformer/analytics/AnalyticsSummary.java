package com.adventureplatformer.analytics;
import com.adventureplatformer.model.World;
import java.util.*;

public record AnalyticsSummary(int games,int highest,double average,long durationMs,long gems,
        long gravity,long rewinds,long clones,long landings,long falls,long changes,
        int worldsCompleted,double completionRate,List<Integer> recentScores) {
    public static AnalyticsSummary of(List<Session> sessions,int completed){
        var unique=new LinkedHashMap<UUID,Session>(); for(var s:sessions)unique.put(s.id(),s);
        var rows=new ArrayList<>(unique.values());rows.sort(Comparator.comparing(Session::ended));
        int highest=0,adventure=0,success=0;long total=0,time=0,gems=0,g=0,r=0,c=0,l=0,f=0,d=0;
        for(var s:rows){highest=Math.max(highest,s.score());total+=s.score();time+=s.durationMs();gems+=s.gems();g+=s.gravitySwitches();r+=s.rewinds();c+=s.clones();l+=s.landings();f+=s.falls();d+=s.difficultyChanges();if(s.world()!=World.CLASSIC){adventure++;if(s.outcome().equals("COMPLETE"))success++;}}
        return new AnalyticsSummary(rows.size(),highest,rows.isEmpty()?0:(double)total/rows.size(),time,gems,g,r,c,l,f,d,completed,adventure==0?0:100.0*success/adventure,rows.subList(Math.max(0,rows.size()-10),rows.size()).stream().map(Session::score).toList());
    }
}
