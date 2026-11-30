package com.adventureplatformer.analytics;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Consumer;
import javax.swing.SwingUtilities;

/** Serial background I/O. UI reads immutable snapshots; local history is authoritative. */
public final class AnalyticsService implements AutoCloseable {
    private final SessionStore local;
    private final MySqlStore mysql;
    private final ExecutorService worker=Executors.newSingleThreadExecutor();
    private final List<Session> rows=new ArrayList<>();
    private volatile String status="Loading history";
    private volatile List<Session> snapshot=List.of();
    public AnalyticsService(SessionStore local,MySqlStore mysql,int completed){
        this.local=local;this.mysql=mysql;
        worker.execute(()->{try{rows.addAll(local.load());snapshot=List.copyOf(rows);sync(completed);}catch(java.io.IOException e){status="Local history load failed";}});
    }
    public void record(Session s,int completed){worker.execute(()->{
        rows.add(s);snapshot=List.copyOf(rows);
        try{local.append(s);sync(completed);}catch(java.io.IOException e){status="Local save failed; session in memory";}
    });}
    private void sync(int completed){
        if(mysql==null){status="Offline / local history";return;}
        try{mysql.sync(rows,completed);status="MySQL synchronized";}
        catch(java.sql.SQLException e){status="MySQL unavailable / local history retained";System.err.println("Analytics database synchronization failed (SQLState: "+e.getSQLState()+")");}
    }
    public AnalyticsSummary summary(int completed){return AnalyticsSummary.of(snapshot,completed);}
    public String status(){return status;}
    public void refresh(int completed,Consumer<AnalyticsSummary> callback){worker.execute(()->{sync(completed);var data=summary(completed);SwingUtilities.invokeLater(()->callback.accept(data));});}
    @Override public void close(){worker.shutdown();}
}
