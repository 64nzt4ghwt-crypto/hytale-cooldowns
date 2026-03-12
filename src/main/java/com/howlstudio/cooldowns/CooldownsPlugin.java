package com.howlstudio.cooldowns;
import com.hypixel.hytale.server.core.command.system.CommandManager;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
/** CooldownsPlugin — Set per-command cooldowns to prevent spam. /cooldown set|remove|list|check. */
public final class CooldownsPlugin extends JavaPlugin {
    public CooldownsPlugin(JavaPluginInit init){super(init);}
    @Override protected void setup(){
        CooldownManager mgr=new CooldownManager(getDataDirectory());
        CommandManager.get().register(mgr.getCooldownCommand());
        System.out.println("[Cooldowns] Ready. "+mgr.getRuleCount()+" cooldown rules.");
    }
    @Override protected void shutdown(){System.out.println("[Cooldowns] Stopped.");}
}
