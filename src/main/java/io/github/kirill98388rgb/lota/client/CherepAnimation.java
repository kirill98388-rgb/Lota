package io.github.kirill98388rgb.lota.client;

/** Поза черепа в данный момент: появление, покой, исчезновение. Чистая математика без классов игры. */
final class CherepAnimation {
    float spin;          // поворот всего черепа, градусы
    float scale = 1.0F;  // размер
    float rise;          // смещение вверх, блоки
    float flap;          // взмах крыльев, градусы (плюс: вверх)
    float sway;          // покачивание хвоста, градусы
    float tilt;          // наклон головы, градусы

    /** Ключевые кадры появления: тик, поворот, размер, подъём, крылья. */
    private static final float[][] SPAWN = {
            {0, 0, 0.00F, -0.35F, -50},
            {12, 0, 0.00F, -0.35F, -50},
            {15, 60, 0.15F, -0.35F, -50},
            {18, 120, 0.35F, -0.25F, -50},
            {21, 180, 0.60F, -0.17F, -50},
            {24, 240, 0.85F, -0.10F, -50},
            {27, 300, 1.05F, -0.04F, -50},
            {30, 360, 1.12F, 0.00F, -50},
            {34, 360, 1.15F, 0.00F, 30},
            {38, 360, 0.96F, 0.00F, -16},
            {40, 360, 1.00F, 0.00F, 0},
    };

    static CherepAnimation spawn(float ticks) {
        int next = 1;
        while (next < SPAWN.length - 1 && SPAWN[next][0] < ticks) {
            next++;
        }
        float[] from = SPAWN[next - 1];
        float[] to = SPAWN[next];
        float k = Math.max(0.0F, Math.min(1.0F, (ticks - from[0]) / (to[0] - from[0])));
        CherepAnimation pose = new CherepAnimation();
        pose.spin = from[1] + (to[1] - from[1]) * k;
        pose.scale = from[2] + (to[2] - from[2]) * k;
        pose.rise = from[3] + (to[3] - from[3]) * k;
        pose.flap = from[4] + (to[4] - from[4]) * k;
        return pose;
    }

    static CherepAnimation idle(float ticks) {
        float slow = (float) (ticks / 40.0 * Math.PI * 2.0);
        float fast = (float) (ticks / 8.0 * Math.PI * 2.0);
        float fadeIn = Math.min(1.0F, ticks / 8.0F);
        CherepAnimation pose = new CherepAnimation();
        pose.rise = 0.04F * (float) Math.sin(slow);
        pose.sway = 9.0F * (float) Math.sin(slow);
        pose.tilt = 3.5F * (float) Math.sin(slow);
        pose.flap = fadeIn * (-4.0F + 16.0F * (float) Math.cos(fast));
        return pose;
    }

    static CherepAnimation leave(float ticks) {
        float k = Math.max(0.0F, Math.min(1.0F, ticks / 12.0F));
        CherepAnimation pose = new CherepAnimation();
        pose.spin = 150.0F * k;
        pose.scale = 1.0F - k;
        return pose;
    }
}
