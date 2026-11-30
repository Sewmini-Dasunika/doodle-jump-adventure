package com.adventureplatformer.custom;

import com.adventureplatformer.model.World;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/** Dependency-free strict JSON codec for the version-1 integer/string/object/array schema. */
public final class LevelJson {
    private LevelJson(){}
    private static final int MAX_BYTES=128*1024;
    public static String encode(CustomLevel level){
        level.requireValid(); // names are restricted to safe ASCII; enum strings are fixed.
        var out=new StringBuilder("{\n  \"version\": 1,\n  \"name\": \"").append(level.name()).append("\",\n  \"theme\": \"").append(level.theme().name()).append("\",\n  \"items\": [\n");
        for(int j=0;j<level.items().size();j++){var i=level.items().get(j);if(j>0)out.append(",\n");out.append("    {\"kind\": \"").append(i.kind()).append("\", \"x\": ").append(i.x()).append(", \"y\": ").append(i.y()).append(", \"width\": ").append(i.width()).append('}');}
        return out.append("\n  ]\n}\n").toString();
    }
    public static CustomLevel decode(String json){
        if(json.length()>MAX_BYTES)throw new IllegalArgumentException("Level file too large");
        var parser=new Parser(json);Object value=parser.value(0);parser.ws();if(parser.pos!=json.length())throw parser.error();
        var root=object(value,Set.of("version","name","theme","items"));
        if(integer(root.get("version"))!=1)throw new IllegalArgumentException("Unsupported level version");
        if(!(root.get("items") instanceof List<?> rows)||rows.size()>CustomLevel.MAX_ITEMS)throw new IllegalArgumentException("Invalid items array");
        var items=new ArrayList<CustomLevel.Item>();
        for(Object row:rows){var m=object(row,Set.of("kind","x","y","width"));items.add(new CustomLevel.Item(CustomLevel.Kind.valueOf(string(m.get("kind"))),integer(m.get("x")),integer(m.get("y")),integer(m.get("width"))));}
        var level=new CustomLevel(string(root.get("name")),World.valueOf(string(root.get("theme"))),items);level.requireValid();return level;
    }
    private static Map<?,?> object(Object v,Set<String> keys){if(!(v instanceof Map<?,?> m)||!m.keySet().equals(keys))throw new IllegalArgumentException("Invalid object fields: expected "+keys);return m;}
    private static int integer(Object v){if(v instanceof Integer i)return i;throw new IllegalArgumentException("Expected integer");}
    private static String string(Object v){if(v instanceof String s)return s;throw new IllegalArgumentException("Expected string");}
    public static CustomLevel load(Path file)throws IOException{
        try(InputStream in=Files.newInputStream(file)){byte[] bytes=in.readNBytes(MAX_BYTES+1);if(bytes.length>MAX_BYTES)throw new IOException("Level file too large");return decode(StandardCharsets.UTF_8.newDecoder().decode(java.nio.ByteBuffer.wrap(bytes)).toString());}
    }
    public static void save(Path file,CustomLevel level)throws IOException{
        String data=encode(level);Path target=file.toAbsolutePath();Path temp=Files.createTempFile(target.getParent(),"doodle-level-",".tmp");
        try{Files.writeString(temp,data,StandardCharsets.UTF_8);try{Files.move(temp,target,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}catch(AtomicMoveNotSupportedException ex){Files.move(temp,target,StandardCopyOption.REPLACE_EXISTING);}}finally{Files.deleteIfExists(temp);}
    }
    private static final class Parser {
        private final String s;private int pos;
        Parser(String s){this.s=s;}
        IllegalArgumentException error(){return new IllegalArgumentException("Malformed JSON near character "+pos);}
        void ws(){while(pos<s.length()&&" \t\r\n".indexOf(s.charAt(pos))>=0)pos++;}
        boolean take(char c){ws();if(pos<s.length()&&s.charAt(pos)==c){pos++;return true;}return false;}
        void need(char c){if(!take(c))throw error();}
        Object value(int depth){ws();if(depth>8||pos>=s.length())throw error();char c=s.charAt(pos);
            if(c=='{'){pos++;var m=new LinkedHashMap<String,Object>();if(take('}'))return m;do{String key=text();need(':');if(m.containsKey(key))throw error();m.put(key,value(depth+1));}while(take(','));need('}');return m;}
            if(c=='['){pos++;var a=new ArrayList<Object>();if(take(']'))return a;do{if(a.size()>=CustomLevel.MAX_ITEMS)throw error();a.add(value(depth+1));}while(take(','));need(']');return a;}
            if(c=='"')return text();int start=pos;if(c=='-')pos++;if(pos>=s.length())throw error();if(s.charAt(pos)=='0')pos++;else{if(s.charAt(pos)<'1'||s.charAt(pos)>'9')throw error();while(pos<s.length()&&s.charAt(pos)>='0'&&s.charAt(pos)<='9')pos++;}try{return Integer.parseInt(s.substring(start,pos));}catch(NumberFormatException ex){throw error();}
        }
        String text(){need('"');var b=new StringBuilder();while(pos<s.length()){char c=s.charAt(pos++);if(c=='"')return b.toString();if(c<32)throw error();if(c=='\\'){if(pos>=s.length())throw error();char e=s.charAt(pos++);switch(e){case '"','\\','/'->b.append(e);case 'b'->b.append('\b');case 'f'->b.append('\f');case 'n'->b.append('\n');case 'r'->b.append('\r');case 't'->b.append('\t');case 'u'->{if(pos+4>s.length())throw error();String h=s.substring(pos,pos+4);if(!h.matches("[0-9a-fA-F]{4}"))throw error();b.append((char)Integer.parseInt(h,16));pos+=4;}default->throw error();}}else b.append(c);}throw error();}
    }
}
