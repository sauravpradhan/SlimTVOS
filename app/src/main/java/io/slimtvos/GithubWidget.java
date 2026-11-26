package io.slimtvos;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;

import java.util.List;

/**
 * Renders the Starred Repositories card matching GitHub's official interface,
 * automatically adapting between Dark Theme and Light Theme based on the system theme.
 */
final class GithubWidget {
    private GithubWidget() {}

    private static final RectF CARD = new RectF();
    private static final RectF CELL = new RectF();
    private static final android.graphics.Path AVATAR_PATH = new android.graphics.Path();
    private static final Paint AVATAR_PAINT = new Paint(Paint.FILTER_BITMAP_FLAG);
    private static final Paint TEXT_PAINT = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint SUBTITLE_PAINT = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint CARD_BG = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint CARD_BORDER = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint FILL_PAINT = new Paint(Paint.ANTI_ALIAS_FLAG);

    /** Draws the Starred Repositories card with top-right corner at (right, top), adaptive to Dark/Light theme. */
    static void draw(Canvas c, float right, float top, HomeData.GithubContributions gc, float k, boolean dark) {
        if (!Prefs.githubWidget()) return;

        List<HomeData.GithubRepo> repos = gc != null ? gc.repos : null;
        String user = Prefs.githubUser();
        String userSub = user.isEmpty() ? "github.com" : "github.com/" + user;

        float pad = 16f * k;
        float cardW = 380f * k;
        float itemH = 48f * k;
        float headerH = 32f * k;

        int count = (repos != null && !repos.isEmpty()) ? Math.min(5, repos.size()) : 3;
        float cardH = pad * 2 + headerH + count * itemH;

        float left = right - cardW;

        // Theme colors: GitHub Dark vs GitHub Light
        int cardBgColor = dark ? 0xEE0D1117 : 0xEEF6F8FA;
        int cardBorderColor = dark ? 0x4430363D : 0x44D0D7DE;
        int titleColor = dark ? 0xFFF0F6FC : 0xFF1F2328;
        int subtitleColor = dark ? 0x888B949E : 0xFF656D76;
        int dividerColor = dark ? 0x3330363D : 0x33D0D7DE;
        int avatarBgColor = dark ? 0xFF21262D : 0xFFEAEEF2;
        int avatarTextColor = dark ? 0xFF58A6FF : 0xFF0969DA;

        // Card Container
        CARD.set(left, top, right, top + cardH);
        CARD_BG.setColor(cardBgColor);
        c.drawRoundRect(CARD, 12f * k, 12f * k, CARD_BG);

        CARD_BORDER.setStyle(Paint.Style.STROKE);
        CARD_BORDER.setStrokeWidth(1.2f * k);
        CARD_BORDER.setColor(cardBorderColor);
        c.drawRoundRect(CARD, 12f * k, 12f * k, CARD_BORDER);

        // Header Title
        TEXT_PAINT.setTextSize(18f * k);
        TEXT_PAINT.setColor(titleColor);
        TEXT_PAINT.setTextAlign(Paint.Align.LEFT);
        TEXT_PAINT.setTypeface(Ui.semibold);
        c.drawText("Starred Repositories", left + pad, top + pad + Ui.cap(TEXT_PAINT), TEXT_PAINT);

        // Header Subtitle (github.com/username)
        SUBTITLE_PAINT.setTextSize(12f * k);
        SUBTITLE_PAINT.setColor(subtitleColor);
        SUBTITLE_PAINT.setTextAlign(Paint.Align.RIGHT);
        SUBTITLE_PAINT.setTypeface(Ui.medium);
        c.drawText(userSub, right - pad, top + pad + Ui.cap(TEXT_PAINT), SUBTITLE_PAINT);

        float curY = top + pad + headerH;

        // Header Divider Line
        FILL_PAINT.setColor(dividerColor);
        c.drawRect(left + pad, curY - 4f * k, right - pad, curY - 3f * k, FILL_PAINT);

        // Items
        for (int i = 0; i < count; i++) {
            HomeData.GithubRepo repo = (repos != null && i < repos.size()) ? repos.get(i) : null;
            String repoName = repo != null ? repo.name : (i == 0 ? "zed" : i == 1 ? "Apktool" : "android-saripaar");
            String fullName = repo != null ? repo.fullName : (i == 0 ? "zedapp/zed" : i == 1 ? "iBotPeaches/Apktool" : "ragunathjawahar/android-saripaar");

            float itemTop = curY + i * itemH;

            // Avatar Box / Monogram Icon
            float avS = 32f * k;
            float avX = left + pad;
            float avY = itemTop + (itemH - avS) / 2f;

            CELL.set(avX, avY, avX + avS, avY + avS);

            if (repo != null && repo.avatar != null && !repo.avatar.isRecycled()) {
                c.save();
                AVATAR_PATH.reset();
                AVATAR_PATH.addRoundRect(CELL, 6f * k, 6f * k, android.graphics.Path.Direction.CW);
                c.clipPath(AVATAR_PATH);
                c.drawBitmap(repo.avatar, null, CELL, AVATAR_PAINT);
                c.restore();
            } else {
                FILL_PAINT.setColor(avatarBgColor);
                c.drawRoundRect(CELL, 6f * k, 6f * k, FILL_PAINT);

                String letter = repoName.isEmpty() ? "R" : repoName.substring(0, 1).toUpperCase(java.util.Locale.ROOT);
                SUBTITLE_PAINT.setTextSize(16f * k);
                SUBTITLE_PAINT.setColor(avatarTextColor);
                SUBTITLE_PAINT.setTypeface(Ui.semibold);
                SUBTITLE_PAINT.setTextAlign(Paint.Align.CENTER);
                c.drawText(letter, CELL.centerX(), CELL.centerY() + Ui.halfCap(SUBTITLE_PAINT), SUBTITLE_PAINT);
            }

            // Repo Title and Full Name
            float textX = avX + avS + 12f * k;

            TEXT_PAINT.setTextSize(15f * k);
            TEXT_PAINT.setColor(titleColor);
            TEXT_PAINT.setTextAlign(Paint.Align.LEFT);
            c.drawText(repoName, textX, itemTop + 16f * k, TEXT_PAINT);

            SUBTITLE_PAINT.setTextSize(12f * k);
            SUBTITLE_PAINT.setColor(subtitleColor);
            SUBTITLE_PAINT.setTextAlign(Paint.Align.LEFT);
            c.drawText(fullName, textX, itemTop + 34f * k, SUBTITLE_PAINT);

            // Item Divider
            if (i < count - 1) {
                FILL_PAINT.setColor(dividerColor);
                c.drawRect(left + pad, itemTop + itemH - 1f * k, right - pad, itemTop + itemH, FILL_PAINT);
            }
        }
    }
}
