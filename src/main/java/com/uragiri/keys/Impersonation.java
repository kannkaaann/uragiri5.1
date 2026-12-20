package com.uragiri.keys;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.scoreboard.AbstractTeam;
import net.minecraft.scoreboard.ReadableScoreboardScore;
import net.minecraft.scoreboard.ScoreHolder;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;

/**
 * なりすまし判定。サーバー(データパック)がタブリスト用の目的 "imp" に
 * 「自分のID + 1000 x 相手のID」を入れておく。数値は blank 表示なので画面には出ない。
 */
public final class Impersonation {
    private static final String OBJECTIVE = "imp";

    private Impersonation() {}

    private static int score(Scoreboard sb, ScoreboardObjective obj, PlayerEntity p) {
        ReadableScoreboardScore s = sb.getScore(p, obj);
        return s == null ? 0 : s.getScore();
    }

    /** selfがなりすましている相手を返す。なりすましていなければ null。 */
    public static AbstractClientPlayerEntity findTarget(AbstractClientPlayerEntity self) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null) {
            return null;
        }
        Scoreboard sb = mc.world.getScoreboard();
        ScoreboardObjective obj = sb.getNullableObjective(OBJECTIVE);
        if (obj == null) {
            return null;
        }
        int s = score(sb, obj, self) % 100000;
        if (s < 1000) {
            return null;
        }
        int want = s / 1000;
        for (AbstractClientPlayerEntity q : mc.world.getPlayers()) {
            if (q == self) {
                continue;
            }
            int qs = score(sb, obj, q) % 100000;
            if (qs > 0 && qs < 1000 && qs == want) {
                return q;
            }
        }
        return null;
    }

    /** 口封じ中のスキン番号。0=口封じ中ではない、1=スキンA、2=スキンB。 */
    public static int gagSkin() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null) {
            return 0;
        }
        Scoreboard sb = mc.world.getScoreboard();
        ScoreboardObjective obj = sb.getNullableObjective(OBJECTIVE);
        if (obj == null) {
            return 0;
        }
        ReadableScoreboardScore s = sb.getScore(ScoreHolder.fromName("#gag"), obj);
        return s == null ? 0 : s.getScore();
    }

    /** 口封じ中(サーバーが #gag に1以上を入れている間)か。 */
    public static boolean isGag() {
        return gagSkin() > 0;
    }

    public static boolean inTraitorTeam(PlayerEntity p) {
        AbstractTeam team = p.getScoreboardTeam();
        return team != null && "uragiri".equals(team.getName());
    }

    /** 自分も相手も裏切り者チームか(自分自身は除く)。 */
    public static boolean isAlly(PlayerEntity other) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || other == mc.player) {
            return false;
        }
        return inTraitorTeam(mc.player) && inTraitorTeam(other);
    }

    /** スーパー透明化ポーションの効果中か(サーバーが imp に100000以上を入れている)。 */
    public static boolean isHidden(PlayerEntity p) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null) {
            return false;
        }
        Scoreboard sb = mc.world.getScoreboard();
        ScoreboardObjective obj = sb.getNullableObjective(OBJECTIVE);
        if (obj == null) {
            return false;
        }
        return score(sb, obj, p) >= 100000;
    }
}
