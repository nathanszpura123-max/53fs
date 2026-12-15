package dev.fs53;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;
import net.fabricmc.loader.api.FabricLoader;
public class Config {
  public static class Module {
    public final String name, valName, optName; public final float min, max;
    public boolean on, opt = true, toggle = true, hasKey; public int key = -1; public int color; public float val;
    Module(String name, int color, String valName, float val, float min, float max, String optName) {
      this.name=name; this.color=color; this.valName=valName; this.val=val; this.min=min; this.max=max; this.optName=optName; ALL.add(this);
    }
    Module key(int k) { hasKey = true; key = k; return this; }
  }
  public static final List<Module> ALL = new ArrayList<>();
  public static final Module
    COBWEB = new Module("Ignore player by cobweb", 0xE8E8F0, null,0,0,0,"Bij mieczem/patykiem"),
    OBSIDIAN = new Module("Ignore player by obsidian", 0x9B5CFF, null,0,0,0,"Bij mieczem/patykiem"),
    FASTPLACE = new Module("FastPlace", 0xFFB347, "Opóźnienie (ticki)",0,0,4,null),
    TAGS = new Module("NameTags", 0xFFFFFF, "Rozmiar",1,0.5f,1.5f,"Enchanty"),
    TRACERS = new Module("Tracers", 0xFF4D6D, "Grubość",1,1,4,"Dystans"),
    KOSTKA = new Module("AntyKostka", 0x4DFFB8, null,0,0,0,"Auto-zapis").key(82),
    PEARL = new Module("Pearl Trajectory", 0x33D6FF, "Grubość",2,1,4,"Linia toru"),
    KNOCK = new Module("Knockback Displace", 0xFF8A3D, "Kąt obrotu (°)",180,90,180,null).key(-1),
    ACCENT = new Module("Kolor akcentu GUI", 0x7C5CFF, null,0,0,0,null),
    BG = new Module("Kolor tła GUI", 0x12121C, null,0,0,0,null);
  static { ACCENT.toggle = false; BG.toggle = false; }
  private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("53fs.json");
  public static void save() {
    JsonObject root = new JsonObject();
    for (Module m : ALL) { JsonObject o = new JsonObject();
      o.addProperty("on",m.on); o.addProperty("opt",m.opt); o.addProperty("color",m.color); o.addProperty("val",m.val); o.addProperty("key",m.key); root.add(m.name,o); }
    try { Files.writeString(FILE, root.toString()); } catch (Exception e) { e.printStackTrace(); }
  }
  public static void load() {
    try { JsonObject root = JsonParser.parseString(Files.readString(FILE)).getAsJsonObject();
      for (Module m : ALL) { JsonObject o = root.getAsJsonObject(m.name); if (o == null) continue;
        m.on=o.get("on").getAsBoolean(); m.opt=o.get("opt").getAsBoolean(); m.color=o.get("color").getAsInt(); m.val=o.get("val").getAsFloat(); if (o.has("key")) m.key=o.get("key").getAsInt(); }
    } catch (Exception ignored) {}
  }
}
