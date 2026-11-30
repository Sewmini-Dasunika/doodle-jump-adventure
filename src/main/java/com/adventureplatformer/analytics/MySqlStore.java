package com.adventureplatformer.analytics;
import java.sql.*;
import java.util.List;

/** JDBC mirror. No credentials in source or logs; invoked only by background worker. */
public final class MySqlStore {
    private final String url,user,password;
    public MySqlStore(String url,String user,String password){this.url=url;this.user=user;this.password=password;}
    public static MySqlStore fromEnvironment(){
        String u=System.getenv("DOODLE_DB_USER"),p=System.getenv("DOODLE_DB_PASSWORD"),url=System.getenv("DOODLE_DB_URL");
        return u==null||u.isBlank()||p==null||url==null||url.isBlank()?null:new MySqlStore(url,u,p);
    }
    public void sync(List<Session> sessions,int completed) throws SQLException {
        var props=new java.util.Properties();props.setProperty("user",user);props.setProperty("password",password);props.setProperty("connectTimeout","3000");props.setProperty("socketTimeout","5000");
        try(Connection c=DriverManager.getConnection(url,props)){
            c.setAutoCommit(false);
            try {
                try(PreparedStatement p=c.prepareStatement("INSERT INTO players(player_id,display_name) VALUES(1,'Local player') ON DUPLICATE KEY UPDATE player_id=player_id")){p.executeUpdate();}
                try(PreparedStatement p=c.prepareStatement("INSERT INTO game_sessions(session_id,player_id,ended_at,world,outcome,score,duration_ms,gems,landings,falls,gravity_switches,rewinds,clones,difficulty_changes) VALUES(?,1,?,?,?,?,?,?,?,?,?,?,?,?) ON DUPLICATE KEY UPDATE session_id=session_id")){
                    for(Session s:sessions){p.setString(1,s.id().toString());p.setString(2,s.ended().toString());p.setString(3,s.world().name());p.setString(4,s.outcome());p.setInt(5,s.score());p.setLong(6,s.durationMs());p.setInt(7,s.gems());p.setInt(8,s.landings());p.setInt(9,s.falls());p.setInt(10,s.gravitySwitches());p.setInt(11,s.rewinds());p.setInt(12,s.clones());p.setInt(13,s.difficultyChanges());p.addBatch();}p.executeBatch();
                }
                try(PreparedStatement p=c.prepareStatement("INSERT INTO world_progress(player_id,completed_worlds) VALUES(1,?) ON DUPLICATE KEY UPDATE completed_worlds=GREATEST(completed_worlds,?)")){p.setInt(1,completed);p.setInt(2,completed);p.executeUpdate();}
                c.commit();
            }catch(SQLException e){c.rollback();throw e;}
        }
    }
}
