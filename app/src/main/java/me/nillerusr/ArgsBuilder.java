package me.nillerusr;

import java.util.Locale;

/** Собирает командную строку движка из настроек. -game <gamedir> добавляет сам движок (ValveActivity2). */
public class ArgsBuilder {

	/** Размер картинки в пикселях при данном масштабе (ландшафт: width >= height). */
	public static int[] resolution(LauncherConfig c, int screenW, int screenH) {
		int big = Math.max(screenW, screenH);
		int small = Math.min(screenW, screenH);
		int w = (int)(big * c.resScale / 100.0f) & ~1;
		int h = (int)(small * c.resScale / 100.0f) & ~1;
		return new int[] { Math.max(w, 320), Math.max(h, 240) };
	}

	public static String build(LauncherConfig c, int screenW, int screenH) {
		StringBuilder sb = new StringBuilder();
		int[] wh = resolution(c, screenW, screenH);

		if (c.console)
			sb.append("-console ");

		sb.append("-w ").append(wh[0]).append(" -h ").append(wh[1]).append(' ');
		sb.append("+fps_max ").append(c.fps()).append(' ');
		sb.append("+mat_picmip ").append(c.picmip).append(' ');
		sb.append("+fov_desired ").append(c.fov).append(' ');

		sb.append("+touch_draw ").append(c.touchDraw ? 1 : 0).append(' ');
		sb.append("+touch_yaw ").append(c.touchYaw).append(' ');
		sb.append("+touch_pitch ").append(c.touchPitch).append(' ');
		sb.append(String.format(Locale.US, "+touch_forwardzone %.2f ", c.touchFwdZone / 100.0f));
		sb.append(String.format(Locale.US, "+touch_sidezone %.2f ", c.touchSideZone / 100.0f));
		if (c.touchProfile != null && !c.touchProfile.isEmpty() && !c.touchProfile.equals("touch.cfg"))
			sb.append("+touch_config_file ").append(c.touchProfile).append(' ');

		String extra = c.extraArgs == null ? "" : c.extraArgs.trim();
		if (!extra.isEmpty())
			sb.append(extra);

		return sb.toString().trim();
	}
}
