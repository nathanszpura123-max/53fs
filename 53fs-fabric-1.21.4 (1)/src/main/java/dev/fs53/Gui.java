package dev.fs53;
import java.util.*;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
public class Gui extends Screen {
  private static final int W = 220, ROW = 22, SIDE = 150;
  private final Map<Config.Module,Float> anim = new HashMap<>(), hover = new HashMap<>();
  private Config.Module edit; private boolean listening; private float open, side; private int drag = -1; private long prev = System.nanoTime();
  public Gui() { super(Text.literal("53fs")); }
  public boolean shouldPause() { return false; }
  private int px() { return (width - W - (int) ((SIDE + 6) * side)) / 2; }
  private int py() { return (height - 34 - Config.ALL.size() * ROW) / 2; }
  private static void round(DrawContext c, int x, int y, int w, int h, int col) {
    c.fill(x + 2, y, x + w - 2, y + h, col); c.fill(x, y + 2, x + 2, y + h - 2, col); c.fill(x + w - 2, y + 2, x + w, y + h - 2, col);
  }
  public void render(DrawContext c, int mx, int my, float d) {
    long t = System.nanoTime(); float dt = Math.min(0.1f, (t - prev) / 1e9f); prev = t;
    float k = 1 - (float) Math.exp(-14 * dt);
    open += (1 - open) * k; side += ((edit != null ? 1 : 0) - side) * k;
    int acc = 0xFF000000 | Config.ACCENT.color, bg = 0xF0000000 | Config.BG.color;
    c.fill(0, 0, width, height, (int) (120 * open) << 24);
    int x = px(), y = py(), h = 34 + Config.ALL.size() * ROW;
    var m = c.getMatrices(); m.push();
    m.translate(width / 2f, height / 2f, 0); float s = 0.85f + 0.15f * open; m.scale(s, s, 1); m.translate(-width / 2f, -height / 2f, 0);
    round(c, x - 1, y - 1, W + 2, h + 2, acc); round(c, x, y, W, h, bg);
    c.drawCenteredTextWithShadow(textRenderer, "✦ 53fs ✦", x + W / 2, y + 10, acc);
    int sweep = (int) ((System.currentTimeMillis() / 12) % (W - 50));
    c.fill(x + 10, y + 26, x + W - 10, y + 27, 0x30FFFFFF); c.fill(x + 10 + sweep, y + 26, x + 40 + sweep, y + 27, acc);
    int ry = y + 32;
    for (Config.Module mod : Config.ALL) {
      float hv = hover.merge(mod, 0f, (a, b) -> a);
      hv += ((inside(mx, my, x + 4, ry, W - 8, ROW - 2) ? 1 : 0) - hv) * k; hover.put(mod, hv);
      float on = anim.getOrDefault(mod, mod.on ? 1f : 0f); on += ((mod.on ? 1 : 0) - on) * k; anim.put(mod, on);
      round(c, x + 4, ry, W - 8, ROW - 2, ((int) (12 + 30 * hv) << 24) | 0xFFFFFF);
      if (mod == edit) c.fill(x + 4, ry + 3, x + 6, ry + ROW - 5, acc);
      c.drawTextWithShadow(textRenderer, mod.name, x + 10 + (int) (3 * hv), ry + 6, mod.on || !mod.toggle ? 0xFFFFFFFF : 0xFF9999AA);
      int sx = x + W - 34;
      if (mod.toggle) {
        round(c, sx, ry + 5, 22, 10, on > 0.5f ? acc : 0xFF44445A);
        round(c, sx + 1 + (int) (12 * on), ry + 6, 8, 8, 0xFFFFFFFF);
      } else round(c, sx + 8, ry + 4, 12, 12, 0xFF000000 | mod.color);
      ry += ROW;
    }
    if (edit != null) {
      int ex = x + W + 6 + (int) ((1 - side) * 20);
      round(c, ex, y, SIDE, 186, bg);
      c.drawCenteredTextWithShadow(textRenderer, textRenderer.trimToWidth(edit.name, SIDE - 8), ex + SIDE / 2, y + 8, acc);
      round(c, ex + 10, y + 22, SIDE - 20, 12, 0xFF000000 | edit.color);
      String[] n = {"R", "G", "B", edit.valName};
      for (int i = 0; i < 4; i++) {
        if (n[i] == null) continue;
        float f = i < 3 ? (edit.color >> (16 - 8 * i) & 255) / 255f : (edit.val - edit.min) / (edit.max - edit.min);
        int sy = y + 40 + i * 24;
        c.drawTextWithShadow(textRenderer, i < 3 ? n[i] : n[i] + ": " + Math.round(edit.val * 10) / 10f, ex + 10, sy, 0xFFCCCCDD);
        c.fill(ex + 10, sy + 12, ex + SIDE - 10, sy + 15, 0xFF44445A);
        c.fill(ex + 10, sy + 12, ex + 10 + (int) (f * (SIDE - 20)), sy + 15, acc);
        round(c, ex + 7 + (int) (f * (SIDE - 20)), sy + 10, 7, 7, 0xFFFFFFFF);
      }
      if (edit.optName != null) c.drawTextWithShadow(textRenderer, (edit.opt ? "☑ " : "☐ ") + edit.optName, ex + 10, y + 142, 0xFFFFFFFF);
      if (edit.hasKey) {
        round(c, ex + 10, y + 158, SIDE - 20, 16, listening ? acc : 0xFF44445A);
        c.drawCenteredTextWithShadow(textRenderer, listening ? "Wciśnij klawisz (Esc = brak)" : "Klawisz: " + keyName(edit.key), ex + SIDE / 2, y + 162, 0xFFFFFFFF);
      }
    }
    m.pop();
  }
  private static boolean inside(double mx, double my, int x, int y, int w, int h) { return mx >= x && mx < x + w && my >= y && my < y + h; }
  public boolean mouseClicked(double mx, double my, int button) {
    int x = px(), ry = py() + 32;
    for (Config.Module mod : Config.ALL) {
      if (inside(mx, my, x + 4, ry, W - 8, ROW - 2)) {
        listening = false;
        if (button == 1 || !mod.toggle) edit = edit == mod ? null : mod; else if (button == 0) mod.on = !mod.on;
        return true;
      }
      ry += ROW;
    }
    if (edit == null) return false;
    int ex = x + W + 6, y = py();
    for (int i = 0; i < 4; i++) if (inside(mx, my, ex + 5, y + 48 + i * 24, SIDE - 10, 12) && (i < 3 || edit.valName != null)) { drag = i; slide(mx); }
    if (edit.optName != null && inside(mx, my, ex + 8, y + 138, SIDE - 16, 16)) edit.opt = !edit.opt;
    listening = edit.hasKey && inside(mx, my, ex + 10, y + 158, SIDE - 20, 16);
    return true;
  }
  private void slide(double mx) {
    float f = MathHelper.clamp((float) (mx - (px() + W + 16)) / (SIDE - 20), 0, 1);
    if (drag == 3) edit.val = edit.min + f * (edit.max - edit.min);
    else { int sh = 16 - 8 * drag; edit.color = edit.color & ~(255 << sh) | (int) (f * 255) << sh; }
  }
  public boolean mouseDragged(double mx, double my, int b, double dx, double dy) { if (drag >= 0 && edit != null) slide(mx); return true; }
  public boolean mouseReleased(double mx, double my, int b) { drag = -1; return true; }
  private static String keyName(int k) { return k < 0 ? "brak" : InputUtil.fromKeyCode(k, 0).getLocalizedText().getString(); }
  public boolean keyPressed(int k, int sc, int mod) {
    if (listening && edit != null) { edit.key = k == GLFW.GLFW_KEY_ESCAPE ? -1 : k; listening = false; return true; }
    return super.keyPressed(k, sc, mod);
  }
  public void removed() { Config.save(); }
}
