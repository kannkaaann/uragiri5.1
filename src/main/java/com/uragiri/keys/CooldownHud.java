package com.uragiri.keys;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.scoreboard.ReadableScoreboardScore;
import net.minecraft.scoreboard.ScoreHolder;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

/** 裏切り者の画面の右側に、各スキルのクールダウン状況・キー割り当て・闇商人の位置を表示する。 */
public final class CooldownHud {
    private static final String[][] ROWS = {
        {"lockon", "ロックオン"}, {"zombie", "ゾンビ"}, {"randomtp", "場所入替"},
        {"invisibility", "透明化"}, {"scatter", "バラバラ"}, {"gag", "口封じ"},
        {"deathsentence", "死の宣告"}, {"merchant", "闇商人"}, {"buff", "攻撃力UP切替"}
    };

    private CooldownHud() {}

    private static int read(Scoreboard sb, ScoreboardObjective obj, String name) {
        ReadableScoreboardScore s = sb.getScore(ScoreHolder.fromName(name), obj);
        return s == null ? 0 : s.getScore();
    }

    private static String fmt(int sec) {
        return (sec / 60) + ":" + String.format("%02d", sec % 60);
    }

    public static void render(DrawContext ctx, RenderTickCounter tickCounter) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null || mc.options.hudHidden) {
            return;
        }
        if (!Impersonation.inTraitorTeam(mc.player)) {
            return;
        }
        Scoreboard sb = mc.world.getScoreboard();
        ScoreboardObjective obj = sb.getNullableObjective("cdhud");
        if (obj == null) {
            return;
        }
        TextRenderer tr = mc.textRenderer;
        int xr = ctx.getScaledWindowWidth() - 6;
        int y = ctx.getScaledWindowHeight() / 2 - ROWS.length * 5;

        String[] keyLabels = new String[ROWS.length];
        int keyW = 0;
        for (int i = 0; i < ROWS.length; i++) {
            String k = "-";
            if (i < UragiriKeysClient.KEYS.length && UragiriKeysClient.KEYS[i] != null
                    && !UragiriKeysClient.KEYS[i].isUnbound()) {
                k = UragiriKeysClient.KEYS[i].getBoundKeyLocalizedText().getString();
            }
            keyLabels[i] = "[" + k + "]";
            keyW = Math.max(keyW, tr.getWidth(keyLabels[i]));
        }
        int labelRight = xr - keyW - 8;

        for (int i = 0; i < ROWS.length; i++) {
            String[] r = ROWS[i];
            int sec = read(sb, obj, r[0]);
            String label;
            int color;
            if (r[0].equals("buff")) {
                label = r[1];
                color = 0xFFFFFF;
            } else if (sec > 0) {
                label = r[1] + " " + fmt(sec);
                color = 0xFF5555;
            } else {
                label = r[1] + " OK";
                color = 0x55FF55;
            }
            ctx.drawTextWithShadow(tr, label, labelRight - tr.getWidth(label), y, color);
            ctx.drawTextWithShadow(tr, keyLabels[i], xr - tr.getWidth(keyLabels[i]), y, 0xFFFF55);
            y += 10;
        }

        // 闇商人がどこかにいる間は、向きを示す矢印と距離を表示する(座標を開かなくても分かる)
        if (read(sb, obj, "mc_on") > 0) {
            int mx = read(sb, obj, "mc_x");
            int mz = read(sb, obj, "mc_z");
            String label;
            if (mc.world.getRegistryKey() != World.OVERWORLD) {
                label = "闇商人 (オーバーワールドにいる)";
            } else {
                double dx = mx - mc.player.getX();
                double dz = mz - mc.player.getZ();
                int dist = (int) Math.sqrt(dx * dx + dz * dz);
                double targetYaw = Math.toDegrees(Math.atan2(-dx, dz));
                double rel = MathHelper.wrapDegrees(targetYaw - mc.player.getYaw());
                int idx = (int) Math.round(rel / 45.0);
                idx = ((idx % 8) + 8) % 8;
                String[] arrows = {"↑", "↗", "→", "↘", "↓", "↙", "←", "↖"};
                label = "闇商人 " + arrows[idx] + " " + dist + "m  (X:" + mx + " Z:" + mz + ")";
            }
            y += 4;
            ctx.drawTextWithShadow(tr, label, xr - tr.getWidth(label), y, 0xFF5555);
        }
    }
}
