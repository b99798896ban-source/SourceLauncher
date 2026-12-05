package me.nillerusr;

import android.os.Environment;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/** Поиск и проверка папок с игрой. */
public class GameScanner {

	public static boolean hasGameinfo(File gameDir) {
		File[] files = gameDir.listFiles();
		if (files == null)
			return false;
		for (File f : files)
			if (f.isFile() && f.getName().equalsIgnoreCase("gameinfo.txt"))
				return true;
		return false;
	}

	public static boolean hasFileIgnoreCase(File dir, String name) {
		File[] files = dir.listFiles();
		if (files == null)
			return false;
		for (File f : files)
			if (f.getName().equalsIgnoreCase(name))
				return true;
		return false;
	}

	public static File findChildIgnoreCase(File dir, String name) {
		File[] files = dir.listFiles();
		if (files == null)
			return new File(dir, name);
		for (File f : files)
			if (f.getName().equalsIgnoreCase(name))
				return f;
		return new File(dir, name);
	}

	/** Папки, внутри которых лежит <gameDir>/gameinfo.txt (то есть корень игры CS:S). */
	public static List<String> findCandidates(String gameDir) {
		List<String> out = new ArrayList<String>();
		List<File> roots = new ArrayList<File>();

		File ext = Environment.getExternalStorageDirectory();
		if (ext != null) {
			roots.add(ext);
			roots.add(new File(ext, "Download"));
		}

		File[] storage = new File("/storage").listFiles();
		if (storage != null) {
			for (File f : storage) {
				String n = f.getName();
				if (f.isDirectory() && f.canRead() && !n.equals("emulated") && !n.equals("self"))
					roots.add(f);
			}
		}

		for (File root : roots)
			scan(root, 2, gameDir, out);

		return out;
	}

	private static void scan(File dir, int depth, String gameDir, List<String> out) {
		if (dir == null || !dir.isDirectory())
			return;

		if (hasGameinfo(findChildIgnoreCase(dir, gameDir))) {
			String p = dir.getAbsolutePath();
			if (!out.contains(p))
				out.add(p);
			return;
		}

		if (depth <= 0)
			return;

		File[] kids = dir.listFiles();
		if (kids == null)
			return;

		for (File k : kids) {
			String n = k.getName();
			if (k.isDirectory() && !n.startsWith(".") && !n.equals("Android"))
				scan(k, depth - 1, gameDir, out);
		}
	}

	/** Список профилей сенсорного управления (cfg/touch*.cfg). touch.cfg всегда первый. */
	public static List<String> listTouchProfiles(String gamePath, String gameDir) {
		List<String> out = new ArrayList<String>();
		out.add("touch.cfg");

		File cfg = new File(findChildIgnoreCase(new File(gamePath), gameDir), "cfg");
		File[] files = cfg.listFiles();
		if (files != null) {
			for (File f : files) {
				String n = f.getName();
				if (f.isFile() && n.startsWith("touch") && n.endsWith(".cfg") && !n.equals("touch.cfg") && !n.equals("touch_default.cfg"))
					out.add(n);
			}
		}
		return out;
	}
}
