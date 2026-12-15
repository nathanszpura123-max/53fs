package dev.fs53;
import dev.fs53.mixin.ClientAccessor;
import java.util.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.*;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.*;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
public class Mod implements ClientModInitializer {
  private List<ItemStack> last, saved; private boolean restoring;
  private static KeyBinding key(String n, int code) {
    return KeyBindingHelper.registerKeyBinding(new KeyBinding(n, InputUtil.Type.KEYSYM, code, "53fs"));
  }
  public void onInitializeClient() {
    Config.load();
    KeyBinding gui = key("53fs: GUI", GLFW.GLFW_KEY_P);
    ClientLifecycleEvents.CLIENT_STARTED.register(mc -> {
      if (mc.options.socialInteractionsKey.getBoundKeyTranslationKey().equals("key.keyboard.p")) {
        mc.options.socialInteractionsKey.setBoundKey(InputUtil.UNKNOWN_KEY); KeyBinding.updateKeysByCode(); }
    });
    HudRenderCallback.EVENT.register(Hud::render);
    ClientTickEvents.END_CLIENT_TICK.register(mc -> {
      while (gui.wasPressed()) mc.setScreen(new Gui());
      if (mc.player == null) { last = saved = null; restoring = false; return; }
      ClientAccessor a = (ClientAccessor) mc;
      if (Config.FASTPLACE.on && mc.player.getMainHandStack().getItem() instanceof BlockItem && a.fs53$cooldown() > (int) Config.FASTPLACE.val)
        a.fs53$setCooldown((int) Config.FASTPLACE.val);
      if (pressed(mc, Config.KNOCK)) { Config.KNOCK.on = !Config.KNOCK.on; msg(mc, "Knockback Displace: " + (Config.KNOCK.on ? "ON" : "OFF")); }
      kostka(mc);
    });
  }
  private final Map<Config.Module,Boolean> down = new HashMap<>();
  private boolean pressed(MinecraftClient mc, Config.Module m) {
    boolean now = m.key >= 0 && mc.currentScreen == null && InputUtil.isKeyPressed(mc.getWindow().getHandle(), m.key);
    boolean was = down.getOrDefault(m, false); down.put(m, now); return now && !was;
  }
  private void kostka(MinecraftClient mc) {
    List<ItemStack> now = new ArrayList<>();
    for (int i = 0; i < 9; i++) now.add(mc.player.getInventory().getStack(i).copy());
    if (Config.KOSTKA.on && Config.KOSTKA.opt && !restoring && last != null && mc.currentScreen == null) {
      int moved = 0; for (int i = 0; i < 9; i++) if (!ItemStack.areItemsEqual(now.get(i), last.get(i))) moved++;
      if (moved >= 3 && items(now).equals(items(last))) { saved = last; msg(mc, "Pasek przesunięty! Wciśnij klawisz AntyKostki"); }
    }
    last = now;
    if (pressed(mc, Config.KOSTKA) && Config.KOSTKA.on) {
      if (Screen.hasShiftDown()) { saved = now; msg(mc, "Układ zapisany"); }
      else if (saved != null) restoring = true; else msg(mc, "Brak zapisanego układu");
    }
    if (restoring && mc.player.currentScreenHandler == mc.player.playerScreenHandler) restoring = step(mc, now);
  }
  /** Jedna zamiana na tick. */
  private boolean step(MinecraftClient mc, List<ItemStack> now) {
    for (boolean exact : new boolean[]{true, false})
      for (int i = 0; i < 9; i++) {
        ItemStack want = saved.get(i);
        if (want.isEmpty() || same(now.get(i), want, exact)) continue;
        for (int j = 0; j < 9; j++)
          if (j != i && same(now.get(j), want, exact) && !same(now.get(j), saved.get(j), exact)) {
            mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, 36 + j, i, SlotActionType.SWAP, mc.player);
            return true;
          }
      }
    return false;
  }
  private static boolean same(ItemStack a, ItemStack b, boolean exact) {
    return exact ? ItemStack.areItemsAndComponentsEqual(a, b) : ItemStack.areItemsEqual(a, b);
  }
  private static List<String> items(List<ItemStack> l) { return l.stream().map(s -> s.getItem().toString()).sorted().toList(); }
  private static void msg(MinecraftClient mc, String s) { mc.player.sendMessage(Text.literal("[53fs] " + s), true); }
}
