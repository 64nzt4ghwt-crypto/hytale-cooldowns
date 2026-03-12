package com.howlstudio.cooldowns;
import com.hypixel.hytale.component.Ref; import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import java.nio.file.*; import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
public class CooldownManager {
    private final Path dataDir;
    private final Map<String,Integer> rules=new LinkedHashMap<>(); // cmd->seconds
    private final Map<UUID,Map<String,Long>> lastUsed=new ConcurrentHashMap<>();
    public CooldownManager(Path d){this.dataDir=d;try{Files.createDirectories(d);}catch(Exception e){}load();}
    public int getRuleCount(){return rules.size();}
    public boolean check(UUID uid,String cmd){
        Integer sec=rules.get(cmd.toLowerCase());if(sec==null)return true;
        Map<String,Long> m=lastUsed.get(uid);if(m==null)return true;
        Long last=m.get(cmd.toLowerCase());if(last==null)return true;
        return System.currentTimeMillis()-last>=sec*1000L;
    }
    public long secondsLeft(UUID uid,String cmd){
        Integer sec=rules.get(cmd.toLowerCase());if(sec==null)return 0;
        Map<String,Long> m=lastUsed.get(uid);if(m==null)return 0;
        Long last=m.get(cmd.toLowerCase());if(last==null)return 0;
        return Math.max(0,sec-(System.currentTimeMillis()-last)/1000);
    }
    public void use(UUID uid,String cmd){lastUsed.computeIfAbsent(uid,k->new HashMap<>()).put(cmd.toLowerCase(),System.currentTimeMillis());}
    public void save(){try{StringBuilder sb=new StringBuilder();rules.forEach((k,v)->sb.append(k).append("=").append(v).append("\n"));Files.writeString(dataDir.resolve("cooldowns.txt"),sb.toString());}catch(Exception e){}}
    private void load(){try{Path f=dataDir.resolve("cooldowns.txt");if(!Files.exists(f))return;for(String l:Files.readAllLines(f)){String[]p=l.split("=");if(p.length==2)rules.put(p[0],Integer.parseInt(p[1]));}}catch(Exception e){}}
    public AbstractPlayerCommand getCooldownCommand(){
        return new AbstractPlayerCommand("cooldown","[Admin] Manage command cooldowns. /cooldown set|remove|list|check"){
            @Override protected void execute(CommandContext ctx,Store<EntityStore> s,Ref<EntityStore> r,PlayerRef pr,World w){
                String[]args=ctx.getInputString().trim().split("\\s+",3);
                String sub=args.length>0?args[0].toLowerCase():"list";
                switch(sub){
                    case"set"->{if(args.length<3)break;try{int sec=Integer.parseInt(args[2]);rules.put(args[1].toLowerCase(),sec);save();pr.sendMessage(Message.raw("[Cooldowns] Set: /"+args[1]+" = "+sec+"s"));}catch(Exception e){}}
                    case"remove"->{if(args.length<2)break;rules.remove(args[1].toLowerCase());save();pr.sendMessage(Message.raw("[Cooldowns] Removed: /"+args[1]));}
                    case"list"->{pr.sendMessage(Message.raw("[Cooldowns] "+rules.size()+" rules:"));rules.forEach((k,v)->pr.sendMessage(Message.raw("  /"+k+" — "+v+"s")));}
                    case"check"->{if(args.length<2)break;long sl=secondsLeft(pr.getUuid(),args[1]);pr.sendMessage(Message.raw("[Cooldowns] /"+args[1]+": "+(sl>0?sl+"s remaining":"ready")));}
                    default->pr.sendMessage(Message.raw("Usage: /cooldown set <cmd> <sec> | remove <cmd> | list | check <cmd>"));
                }
            }
        };
    }
}
