package dev.fs53;
import dev.fs53.mixin.GameRendererAccessor;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.*;
import net.minecraft.entity.*;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.hit.*;
import net.minecraft.util.math.*;
import net.minecraft.world.RaycastContext;
import org.joml.*;
public class Hud {
  private static final Map<UUID,String> OWNERS = new HashMap<>();
  private static float fov, delta;
  public static void render(DrawContext c, RenderTickCounter counter) {
    MinecraftClient mc = MinecraftClient.getInstance();
    if (mc.world == null || mc.options.hudHidden) return;
    delta = counter.getTickDelta(false);
    fov = ((GameRendererAccessor) mc.gameRenderer).fs53$fov(mc.gameRenderer.getCamera(), delta, true);
    int w = c.getScaledWindowWidth(), h = c.getScaledWindowHeight();
    for (PlayerEntity p : mc.world.getPlayers()) {
      if (p == mc.player) continue;
      Vec3d pos = p.getLerpedPos(delta);
      if (Config.TRACERS.on) {
        float[] s = project(pos.add(0, p.getHeight() / 2, 0), w, h);
        float x = s[2] > 0 ? s[0] : w/2f + s[0]*1000, y = s[2] > 0 ? s[1] : h/2f + s[1]*1000;
        line(c, w/2f, h/2f, x, y, (int) Config.TRACERS.val, 0xFF000000 | Config.TRACERS.color);
        if (Config.TRACERS.opt && s[2] > 0) c.drawCenteredTextWithShadow(mc.textRenderer, (int) mc.player.distanceTo(p) + "m", (int) x, (int) y, 0xFF000000 | Config.TRACERS.color);
      }
      if (Config.TAGS.on) {
        float[] s = project(pos.add(0, p.getHeight() + 0.7, 0), w, h);
        if (s[2] > 0) tag(c, mc, p, s[0], s[1]);
      }
    }
    if (Config.PEARL.on) for (Entity e : mc.world.getEntities()) if (e instanceof EnderPearlEntity pearl) pearl(c, mc, pearl, w, h);
  }
  private static void tag(DrawContext c, MinecraftClient mc, PlayerEntity p, float x, float y) {
    var tr = mc.textRenderer; var m = c.getMatrices();
    m.push(); m.translate(x, y, 0); m.scale(Config.TAGS.val, Config.TAGS.val, 1);
    String title = p.getName().getString() + "  §c❤ " + String.format("%.1f", (p.getHealth() + p.getAbsorptionAmount()) / 2);
    int tw = tr.getWidth(title);
    c.fill(-tw/2 - 4, -11, tw/2 + 4, 1, 0xA0000000);
    c.drawCenteredTextWithShadow(tr, title, 0, -9, 0xFF000000 | Config.TAGS.color);
    List<ItemStack> items = new ArrayList<>();
    for (ItemStack s : new ItemStack[]{p.getMainHandStack(), p.getEquippedStack(EquipmentSlot.HEAD), p.getEquippedStack(EquipmentSlot.CHEST),
        p.getEquippedStack(EquipmentSlot.LEGS), p.getEquippedStack(EquipmentSlot.FEET), p.getOffHandStack()}) if (!s.isEmpty()) items.add(s);
    int ix = -items.size() * 13;
    for (ItemStack s : items) {
      c.drawItem(s, ix + 5, -30); c.drawStackOverlay(tr, s, ix + 5, -30);
      m.push(); m.translate(ix + 13, -36, 200); m.scale(0.5f, 0.5f, 1);
      int line = 0;
      if (s.isDamageable()) c.drawCenteredTextWithShadow(tr, "⛨" + (s.getMaxDamage() - s.getDamage()), 0, line, 0xFF66FF88);
      if (Config.TAGS.opt) for (var en : s.getEnchantments().getEnchantmentEntries()) {
        String n = en.getKey().value().description().getString();
        line -= 10; c.drawCenteredTextWithShadow(tr, n.substring(0, java.lang.Math.min(4, n.length())) + " " + en.getIntValue(), 0, line, 0xFFB98CFF);
      }
      m.pop(); ix += 26;
    }
    m.pop();
  }
  private static void pearl(DrawContext c, MinecraftClient mc, EnderPearlEntity pearl, int w, int h) {
    String owner = OWNERS.get(pearl.getUuid());
    if (owner == null) {
      Entity o = pearl.getOwner();
      if (o == null) { var near = mc.world.getClosestPlayer(pearl, 6); o = near; }
      owner = o == null ? "?" : o.getName().getString(); OWNERS.put(pearl.getUuid(), owner);
    }
    Vec3d pos = pearl.getLerpedPos(delta), vel = pearl.getVelocity();
    int ticks = 0, color = 0xFF000000 | Config.PEARL.color;
    while (ticks < 200) {
      vel = vel.add(0, -0.03, 0).multiply(0.99);
      Vec3d next = pos.add(vel);
      HitResult hit = mc.world.raycast(new RaycastContext(pos, next, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, pearl));
      if (hit.getType() != HitResult.Type.MISS) next = hit.getPos();
      float[] a = project(pos, w, h), b = project(next, w, h);
      if (Config.PEARL.opt && a[2] > 0 && b[2] > 0) line(c, a[0], a[1], b[0], b[1], (int) Config.PEARL.val, color);
      pos = next; ticks++;
      if (hit.getType() != HitResult.Type.MISS) break;
    }
    float[] s = project(pos, w, h);
    if (s[2] <= 0) return;
    c.fill((int) s[0] - 3, (int) s[1] - 3, (int) s[0] + 3, (int) s[1] + 3, color);
    c.drawCenteredTextWithShadow(mc.textRenderer, owner + " • " + String.format("%.1fs", ticks / 20f), (int) s[0], (int) s[1] - 14, color);
  }
  /** {x, y, 1} gdy przed kamerą; {kierunekX, kierunekY, -1} gdy za. */
  private static float[] project(Vec3d p, int w, int h) {
    Camera cam = MinecraftClient.getInstance().gameRenderer.getCamera();
    Vector3f v = p.subtract(cam.getPos()).toVector3f().rotate(new Quaternionf(cam.getRotation()).conjugate());
    if (v.z > -0.05f) { float len = (float) java.lang.Math.max(0.001, java.lang.Math.hypot(v.x, v.y)); return new float[]{v.x/len, -v.y/len, -1}; }
    float scale = (h / 2f) / (float) java.lang.Math.tan(java.lang.Math.toRadians(fov) / 2);
    return new float[]{w/2f + v.x / -v.z * scale, h/2f - v.y / -v.z * scale, 1};
  }
  private static void line(DrawContext c, float x1, float y1, float x2, float y2, int t, int color) {
    var m = c.getMatrices(); m.push(); m.translate(x1, y1, 0);
    m.multiply(RotationAxis.POSITIVE_Z.rotation((float) java.lang.Math.atan2(y2 - y1, x2 - x1)));
    c.fill(0, 0, (int) java.lang.Math.hypot(x2 - x1, y2 - y1), t, color); m.pop();
  }
}
