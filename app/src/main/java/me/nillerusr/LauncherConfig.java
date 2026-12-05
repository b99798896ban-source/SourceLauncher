package me.nillerusr;

import android.content.SharedPreferences;

/** Все настройки лаунчера. Хранятся в SharedPreferences "mod" (тот же файл читает и движок). */
public class LauncherConfig {
	public static final int[] FPS_STEPS = { 30, 45, 60, 90, 120 };

	public String gamePath = LauncherActivity.getDefaultDir() + "/srceng";
	public String gameDir = "cstrike";
	public String gameLibDir = "";
	public String extraArgs = "";
	public boolean console = true;

	// графика
	public int resScale = 75;   // % от родного разрешения экрана
	public int fpsIndex = 2;    // индекс в FPS_STEPS
	public int picmip = 1;      // 0 = высокое качество текстур, 2 = низкое
	public int fov = 90;

	// сенсорное управление
	public boolean touchDraw = true;
	public int touchYaw = 120;
	public int touchPitch = 90;
	public int touchFwdZone = 6;   // в сотых долях (6 -> 0.06)
	public int touchSideZone = 6;
	public String touchProfile = "touch.cfg";

	public int fps() {
		return FPS_STEPS[Math.max(0, Math.min(FPS_STEPS.length - 1, fpsIndex))];
	}

	public void load(SharedPreferences p) {
		gamePath = p.getString("gamepath", gamePath);
		gameDir = p.getString("gamedir", gameDir);
		gameLibDir = p.getString("gamelibdir", gameLibDir);
		extraArgs = p.getString("extra_args", extraArgs);
		console = p.getBoolean("console", console);
		resScale = p.getInt("res_scale", resScale);
		fpsIndex = p.getInt("fps_index", fpsIndex);
		picmip = p.getInt("picmip", picmip);
		fov = p.getInt("fov", fov);
		touchDraw = p.getBoolean("touch_draw", touchDraw);
		touchYaw = p.getInt("touch_yaw", touchYaw);
		touchPitch = p.getInt("touch_pitch", touchPitch);
		touchFwdZone = p.getInt("touch_fwd", touchFwdZone);
		touchSideZone = p.getInt("touch_side", touchSideZone);
		touchProfile = p.getString("touch_profile", touchProfile);
	}

	public void save(SharedPreferences p) {
		p.edit()
			.putString("gamepath", gamePath)
			.putString("gamedir", gameDir)
			.putString("gamelibdir", gameLibDir)
			.putString("extra_args", extraArgs)
			.putBoolean("console", console)
			.putInt("res_scale", resScale)
			.putInt("fps_index", fpsIndex)
			.putInt("picmip", picmip)
			.putInt("fov", fov)
			.putBoolean("touch_draw", touchDraw)
			.putInt("touch_yaw", touchYaw)
			.putInt("touch_pitch", touchPitch)
			.putInt("touch_fwd", touchFwdZone)
			.putInt("touch_side", touchSideZone)
			.putString("touch_profile", touchProfile)
			.commit();
	}

	/** 0 = слабый телефон, 1 = средний, 2 = мощный. */
	public void applyPreset(int preset) {
		switch (preset) {
			case 0: resScale = 55;  fpsIndex = 1; picmip = 2; break;
			case 1: resScale = 75;  fpsIndex = 2; picmip = 1; break;
			default: resScale = 100; fpsIndex = 2; picmip = 0; break;
		}
	}

	/** Сброс всего, кроме пути к игре. */
	public void resetKeepingPath() {
		String path = gamePath;
		LauncherConfig d = new LauncherConfig();
		gameDir = d.gameDir; gameLibDir = d.gameLibDir; extraArgs = d.extraArgs; console = d.console;
		resScale = d.resScale; fpsIndex = d.fpsIndex; picmip = d.picmip; fov = d.fov;
		touchDraw = d.touchDraw; touchYaw = d.touchYaw; touchPitch = d.touchPitch;
		touchFwdZone = d.touchFwdZone; touchSideZone = d.touchSideZone; touchProfile = d.touchProfile;
		gamePath = path;
	}
}
