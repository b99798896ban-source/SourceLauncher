package me.nillerusr;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;

import org.libsdl.app.SDLActivity;

/** Главный экран: вкладки «Игра / Графика / Управление / Запуск» и кнопка ИГРАТЬ. */
public class LauncherActivity extends Activity {
	// Эти статические члены используются DirchActivity и ValveActivity2 — не переименовывать.
	public static String PKG_NAME;
	public static EditText GamePath = null;
	public static final int sdk = Build.VERSION.SDK_INT;

	static final int REQUEST_PERMISSIONS = 42;

	static final int COL_BG = 0xFF1B1B1B;
	static final int COL_CARD = 0xFF2A2A2A;
	static final int COL_ACCENT = 0xFFF79A10;
	static final int COL_TEXT = 0xFFEDEDED;
	static final int COL_DIM = 0xFF9A9A9A;
	static final int COL_OK = 0xFF6FCF6F;
	static final int COL_BAD = 0xFFE5604F;

	interface IntFmt { String fmt(int v); }
	interface IntSet { void set(int v); }

	SharedPreferences mPref;
	LauncherConfig cfg = new LauncherConfig();

	FrameLayout content;
	Button[] tabButtons = new Button[4];
	int curTab = 0;
	boolean building = false;

	// ---------- совместимость с DirchActivity / ValveActivity2 ----------

	public static String getDefaultDir() {
		File dir = Environment.getExternalStorageDirectory();
		if (dir == null || !dir.exists())
			return "/sdcard/";
		return dir.getPath();
	}

	public static String getAndroidDataDir() {
		String path = getDefaultDir() + "/Android/data/" + PKG_NAME + "/files";
		File directory = new File(path);
		if (!directory.exists())
			directory.mkdirs();
		return path;
	}

	public static void changeButtonsStyle(ViewGroup parent) {
		// Нужно было только для Android < 5; тема Material сама красит кнопки.
	}

	// ---------- разрешения ----------

	void requestPerms() {
		if (sdk < 23)
			return;
		String[] perms = {
			Manifest.permission.READ_EXTERNAL_STORAGE,
			Manifest.permission.WRITE_EXTERNAL_STORAGE,
			Manifest.permission.RECORD_AUDIO
		};
		List<String> need = new ArrayList<String>();
		for (String p : perms)
			if (checkSelfPermission(p) != PackageManager.PERMISSION_GRANTED)
				need.add(p);
		if (!need.isEmpty())
			requestPermissions(need.toArray(new String[0]), REQUEST_PERMISSIONS);
	}

	@Override
	public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
		if (requestCode == REQUEST_PERMISSIONS) {
			boolean storageDenied = false;
			for (int i = 0; i < permissions.length; i++)
				if (permissions[i].equals(Manifest.permission.WRITE_EXTERNAL_STORAGE) && grantResults[i] != PackageManager.PERMISSION_GRANTED)
					storageDenied = true;
			if (storageDenied)
				Toast.makeText(this, "Без доступа к памяти лаунчер не увидит файлы игры", Toast.LENGTH_LONG).show();
			showTab(curTab);
		}
	}

	// ---------- жизненный цикл ----------

	@Override
	public void onCreate(Bundle savedInstanceState) {
		setTheme(android.R.style.Theme_Material_NoActionBar);
		super.onCreate(savedInstanceState);
		PKG_NAME = getApplication().getPackageName();
		mPref = getSharedPreferences("mod", 0);
		cfg.load(mPref);

		buildShell();
		requestPerms();
	}

	@Override
	protected void onResume() {
		super.onResume();
		cfg.load(mPref); // DirchActivity мог поменять путь
		showTab(curTab);
	}

	@Override
	protected void onPause() {
		cfg.save(mPref);
		super.onPause();
	}

	// ---------- каркас ----------

	int dp(int v) {
		return (int)(v * getResources().getDisplayMetrics().density + 0.5f);
	}

	TextView text(String s, int sp, int color, boolean bold) {
		TextView t = new TextView(this);
		t.setText(s);
		t.setTextSize(sp);
		t.setTextColor(color);
		if (bold)
			t.setTypeface(t.getTypeface(), Typeface.BOLD);
		return t;
	}

	Button button(String s, int bg, View.OnClickListener l) {
		Button b = new Button(this);
		b.setText(s);
		b.setAllCaps(false);
		b.setTextColor(Color.WHITE);
		b.setBackgroundColor(bg);
		b.setOnClickListener(l);
		return b;
	}

	void buildShell() {
		LinearLayout root = new LinearLayout(this);
		root.setOrientation(LinearLayout.VERTICAL);
		root.setBackgroundColor(COL_BG);
		root.setPadding(0, dp(24), 0, 0);

		TextView title = text("Source Launcher · Counter-Strike: Source", 18, COL_ACCENT, true);
		title.setPadding(dp(14), dp(8), dp(14), dp(8));
		root.addView(title);

		LinearLayout tabs = new LinearLayout(this);
		tabs.setOrientation(LinearLayout.HORIZONTAL);
		String[] names = { "Игра", "Графика", "Управление", "Запуск" };
		for (int i = 0; i < 4; i++) {
			final int idx = i;
			Button b = button(names[i], COL_CARD, new View.OnClickListener() {
				public void onClick(View v) { showTab(idx); }
			});
			b.setTextSize(13);
			b.setPadding(0, 0, 0, 0);
			LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(44), 1f);
			lp.setMargins(dp(2), 0, dp(2), 0);
			tabs.addView(b, lp);
			tabButtons[i] = b;
		}
		root.addView(tabs, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

		content = new FrameLayout(this);
		root.addView(content, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

		Button play = button("ИГРАТЬ", COL_ACCENT, new View.OnClickListener() {
			public void onClick(View v) { launch(); }
		});
		play.setTextSize(18);
		play.setTypeface(play.getTypeface(), Typeface.BOLD);
		LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(56));
		plp.setMargins(dp(8), dp(6), dp(8), dp(10));
		root.addView(play, plp);

		setContentView(root);
	}

	LinearLayout card(String title) {
		LinearLayout c = new LinearLayout(this);
		c.setOrientation(LinearLayout.VERTICAL);
		c.setBackgroundColor(COL_CARD);
		c.setPadding(dp(12), dp(10), dp(12), dp(12));
		if (title != null) {
			TextView t = text(title, 15, COL_ACCENT, true);
			t.setPadding(0, 0, 0, dp(6));
			c.addView(t);
		}
		return c;
	}

	void addCard(LinearLayout page, LinearLayout card) {
		LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
		lp.setMargins(dp(8), dp(4), dp(8), dp(4));
		page.addView(card, lp);
	}

	void showTab(int idx) {
		curTab = idx;
		for (int i = 0; i < tabButtons.length; i++)
			tabButtons[i].setBackgroundColor(i == idx ? COL_ACCENT : COL_CARD);

		content.removeAllViews();
		GamePath = null;

		ScrollView sv = new ScrollView(this);
		LinearLayout page = new LinearLayout(this);
		page.setOrientation(LinearLayout.VERTICAL);
		page.setPadding(0, dp(4), 0, dp(12));
		sv.addView(page);
		content.addView(sv);

		building = true;
		switch (idx) {
			case 0: buildGameTab(page); break;
			case 1: buildGraphicsTab(page); break;
			case 2: buildControlsTab(page); break;
			default: buildLaunchTab(page); break;
		}
		building = false;
	}

	// ---------- общие виджеты ----------

	void slider(LinearLayout parent, final String title, final int min, final int max, int cur, final IntFmt fmt, final IntSet set) {
		final TextView label = text(title + ": " + fmt.fmt(cur), 14, COL_TEXT, false);
		label.setPadding(0, dp(6), 0, 0);
		parent.addView(label);

		SeekBar sb = new SeekBar(this);
		sb.setMax(max - min);
		sb.setProgress(Math.max(0, Math.min(max - min, cur - min)));
		sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
			public void onProgressChanged(SeekBar s, int progress, boolean fromUser) {
				int v = progress + min;
				label.setText(title + ": " + fmt.fmt(v));
				if (fromUser) {
					set.set(v);
					cfg.save(mPref);
				}
			}
			public void onStartTrackingTouch(SeekBar s) { }
			public void onStopTrackingTouch(SeekBar s) { }
		});
		parent.addView(sb);
	}

	EditText edit(String value, String hint) {
		EditText e = new EditText(this);
		e.setText(value);
		e.setHint(hint);
		e.setSingleLine(true);
		e.setTextColor(COL_TEXT);
		e.setHintTextColor(COL_DIM);
		e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
		return e;
	}

	int[] screenSize() {
		DisplayMetrics dm = new DisplayMetrics();
		getWindowManager().getDefaultDisplay().getRealMetrics(dm);
		return new int[] { dm.widthPixels, dm.heightPixels };
	}

	// ---------- вкладка «Игра» ----------

	void buildGameTab(LinearLayout page) {
		LinearLayout c = card("Папка с Counter-Strike: Source");
		c.addView(text("Укажи папку, внутри которой лежат cstrike и hl2 (например SteamLibrary/steamapps/common/Counter-Strike Source).", 12, COL_DIM, false));

		GamePath = edit(cfg.gamePath, "/sdcard/srceng");
		final TextView status = text("", 13, COL_TEXT, false);
		status.setPadding(0, dp(6), 0, 0);
		GamePath.addTextChangedListener(new TextWatcher() {
			public void beforeTextChanged(CharSequence s, int a, int b, int d) { }
			public void onTextChanged(CharSequence s, int a, int b, int d) { }
			public void afterTextChanged(Editable e) {
				if (building)
					return;
				cfg.gamePath = e.toString();
				cfg.save(mPref);
				updateStatus(status);
			}
		});
		c.addView(GamePath);

		LinearLayout row = new LinearLayout(this);
		row.setOrientation(LinearLayout.HORIZONTAL);
		Button browse = button("Обзор…", 0xFF3D3D3D, new View.OnClickListener() {
			public void onClick(View v) {
				Intent i = new Intent(LauncherActivity.this, DirchActivity.class);
				startActivity(i);
			}
		});
		Button auto = button("Найти автоматически", 0xFF3D3D3D, new View.OnClickListener() {
			public void onClick(View v) { autoFind(); }
		});
		LinearLayout.LayoutParams rl = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
		rl.setMargins(0, dp(4), dp(4), 0);
		row.addView(browse, rl);
		row.addView(auto, rl);
		c.addView(row);
		c.addView(status);
		addCard(page, c);

		LinearLayout adv = card("Дополнительно");
		adv.addView(text("Папка игры (gamedir)", 13, COL_DIM, false));
		final EditText gd = edit(cfg.gameDir, "cstrike");
		gd.addTextChangedListener(new TextWatcher() {
			public void beforeTextChanged(CharSequence s, int a, int b, int d) { }
			public void onTextChanged(CharSequence s, int a, int b, int d) { }
			public void afterTextChanged(Editable e) {
				if (building)
					return;
				String v = e.toString().trim();
				cfg.gameDir = v.isEmpty() ? "cstrike" : v;
				cfg.save(mPref);
			}
		});
		adv.addView(gd);
		adv.addView(text("Папка с библиотеками игры (libclient.so, libserver.so) — обычно пусто", 13, COL_DIM, false));
		final EditText lib = edit(cfg.gameLibDir, "");
		lib.addTextChangedListener(new TextWatcher() {
			public void beforeTextChanged(CharSequence s, int a, int b, int d) { }
			public void onTextChanged(CharSequence s, int a, int b, int d) { }
			public void afterTextChanged(Editable e) {
				if (building)
					return;
				cfg.gameLibDir = e.toString().trim();
				cfg.save(mPref);
			}
		});
		adv.addView(lib);
		addCard(page, adv);

		updateStatus(status);
	}

	void updateStatus(TextView status) {
		File root = new File(cfg.gamePath);
		File game = GameScanner.findChildIgnoreCase(root, cfg.gameDir);
		boolean okGameinfo = GameScanner.hasGameinfo(game);
		boolean okHl2 = GameScanner.findChildIgnoreCase(root, "hl2").isDirectory();
		boolean okPak = GameScanner.hasFileIgnoreCase(game, "cstrike_pak_dir.vpk");

		StringBuilder sb = new StringBuilder();
		sb.append(okGameinfo ? "✔ " : "✘ ").append(cfg.gameDir).append("/gameinfo.txt\n");
		sb.append(okHl2 ? "✔ " : "⚠ ").append("папка hl2\n");
		sb.append(okPak ? "✔ " : "⚠ ").append("cstrike_pak_dir.vpk");
		status.setText(sb.toString());
		status.setTextColor(okGameinfo ? COL_OK : COL_BAD);
	}

	void autoFind() {
		Toast.makeText(this, "Ищу игру…", Toast.LENGTH_SHORT).show();
		final String gameDir = cfg.gameDir;
		new Thread(new Runnable() {
			public void run() {
				final List<String> found = GameScanner.findCandidates(gameDir);
				runOnUiThread(new Runnable() {
					public void run() { showFound(found); }
				});
			}
		}).start();
	}

	void showFound(final List<String> found) {
		if (found.isEmpty()) {
			new AlertDialog.Builder(this)
				.setTitle("Игра не найдена")
				.setMessage("Не нашёл папку с " + cfg.gameDir + "/gameinfo.txt. Скопируй файлы Counter-Strike: Source на телефон и нажми «Обзор…».")
				.setPositiveButton("OK", null)
				.show();
			return;
		}
		final String[] items = found.toArray(new String[0]);
		new AlertDialog.Builder(this)
			.setTitle("Найдено")
			.setItems(items, new DialogInterface.OnClickListener() {
				public void onClick(DialogInterface d, int which) {
					cfg.gamePath = items[which];
					cfg.save(mPref);
					showTab(0);
				}
			})
			.show();
	}

	// ---------- вкладка «Графика» ----------

	void buildGraphicsTab(LinearLayout page) {
		LinearLayout presets = card("Быстрый пресет");
		LinearLayout row = new LinearLayout(this);
		String[] names = { "Слабый", "Средний", "Высокий" };
		for (int i = 0; i < 3; i++) {
			final int p = i;
			Button b = button(names[i], 0xFF3D3D3D, new View.OnClickListener() {
				public void onClick(View v) {
					cfg.applyPreset(p);
					cfg.save(mPref);
					showTab(1);
				}
			});
			LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
			lp.setMargins(0, 0, dp(4), 0);
			row.addView(b, lp);
		}
		presets.addView(row);
		addCard(page, presets);

		LinearLayout g = card("Картинка");
		final int[] scr = screenSize();
		slider(g, "Разрешение", 40, 100, cfg.resScale, new IntFmt() {
			public String fmt(int v) {
				LauncherConfig t = new LauncherConfig();
				t.resScale = v;
				int[] wh = ArgsBuilder.resolution(t, scr[0], scr[1]);
				return v + "%  (" + wh[0] + "×" + wh[1] + ")";
			}
		}, new IntSet() {
			public void set(int v) { cfg.resScale = (v / 5) * 5; }
		});
		slider(g, "Лимит FPS", 0, LauncherConfig.FPS_STEPS.length - 1, cfg.fpsIndex, new IntFmt() {
			public String fmt(int v) { return String.valueOf(LauncherConfig.FPS_STEPS[v]); }
		}, new IntSet() {
			public void set(int v) { cfg.fpsIndex = v; }
		});
		slider(g, "Качество текстур", 0, 2, cfg.picmip, new IntFmt() {
			public String fmt(int v) { return v == 0 ? "высокое" : (v == 1 ? "среднее" : "низкое"); }
		}, new IntSet() {
			public void set(int v) { cfg.picmip = v; }
		});
		slider(g, "Угол обзора (FOV)", 70, 110, cfg.fov, new IntFmt() {
			public String fmt(int v) { return String.valueOf(v); }
		}, new IntSet() {
			public void set(int v) { cfg.fov = v; }
		});
		addCard(page, g);

		LinearLayout d = card("Отладка");
		Switch con = new Switch(this);
		con.setText("Консоль разработчика (-console)");
		con.setTextColor(COL_TEXT);
		con.setChecked(cfg.console);
		con.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
			public void onCheckedChanged(CompoundButton b, boolean on) {
				if (building)
					return;
				cfg.console = on;
				cfg.save(mPref);
			}
		});
		d.addView(con);
		addCard(page, d);
	}

	// ---------- вкладка «Управление» ----------

	void buildControlsTab(LinearLayout page) {
		LinearLayout t = card("Сенсорные кнопки");
		Switch draw = new Switch(this);
		draw.setText("Показывать кнопки на экране");
		draw.setTextColor(COL_TEXT);
		draw.setChecked(cfg.touchDraw);
		draw.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
			public void onCheckedChanged(CompoundButton b, boolean on) {
				if (building)
					return;
				cfg.touchDraw = on;
				cfg.save(mPref);
			}
		});
		t.addView(draw);
		t.addView(text("Положение и размер кнопок меняются прямо в игре: нажми значок шестерёнки вверху экрана — откроется режим редактирования.", 12, COL_DIM, false));
		addCard(page, t);

		LinearLayout s = card("Чувствительность");
		IntFmt plain = new IntFmt() {
			public String fmt(int v) { return String.valueOf(v); }
		};
		slider(s, "Поворот по горизонтали", 30, 300, cfg.touchYaw, plain, new IntSet() {
			public void set(int v) { cfg.touchYaw = v; }
		});
		slider(s, "Поворот по вертикали", 30, 300, cfg.touchPitch, plain, new IntSet() {
			public void set(int v) { cfg.touchPitch = v; }
		});
		slider(s, "Зона джойстика (вперёд/назад)", 2, 20, cfg.touchFwdZone, new IntFmt() {
			public String fmt(int v) { return String.format(java.util.Locale.US, "%.2f", v / 100.0f); }
		}, new IntSet() {
			public void set(int v) { cfg.touchFwdZone = v; }
		});
		slider(s, "Зона джойстика (влево/вправо)", 2, 20, cfg.touchSideZone, new IntFmt() {
			public String fmt(int v) { return String.format(java.util.Locale.US, "%.2f", v / 100.0f); }
		}, new IntSet() {
			public void set(int v) { cfg.touchSideZone = v; }
		});
		addCard(page, s);

		LinearLayout p = card("Профили раскладки");
		final List<String> profiles = GameScanner.listTouchProfiles(cfg.gamePath, cfg.gameDir);
		Spinner sp = new Spinner(this);
		sp.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_spinner_dropdown_item, profiles));
		int sel = profiles.indexOf(cfg.touchProfile);
		sp.setSelection(sel < 0 ? 0 : sel);
		sp.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
			public void onItemSelected(AdapterView<?> parent, View v, int pos, long id) {
				if (building)
					return;
				cfg.touchProfile = profiles.get(pos);
				cfg.save(mPref);
			}
			public void onNothingSelected(AdapterView<?> parent) { }
		});
		p.addView(sp);
		p.addView(button("Сохранить копию текущей раскладки…", 0xFF3D3D3D, new View.OnClickListener() {
			public void onClick(View v) { askProfileName(); }
		}));
		p.addView(text("Файл touch.cfg появляется после первого запуска игры. Копии лежат в cfg/ внутри папки игры.", 12, COL_DIM, false));
		addCard(page, p);
	}

	void askProfileName() {
		final EditText name = edit("", "например: левша");
		new AlertDialog.Builder(this)
			.setTitle("Имя профиля")
			.setView(name)
			.setNegativeButton("Отмена", null)
			.setPositiveButton("Сохранить", new DialogInterface.OnClickListener() {
				public void onClick(DialogInterface d, int w) {
					copyProfile(name.getText().toString());
				}
			})
			.show();
	}

	void copyProfile(String rawName) {
		String clean = rawName.trim().replaceAll("[^A-Za-z0-9_-]", "");
		if (clean.isEmpty()) {
			Toast.makeText(this, "Имя: только латиница, цифры, - и _", Toast.LENGTH_LONG).show();
			return;
		}
		File cfgDir = new File(GameScanner.findChildIgnoreCase(new File(cfg.gamePath), cfg.gameDir), "cfg");
		File src = new File(cfgDir, cfg.touchProfile == null ? "touch.cfg" : cfg.touchProfile);
		File dst = new File(cfgDir, "touch_" + clean + ".cfg");
		if (!src.isFile()) {
			Toast.makeText(this, "Сначала запусти игру один раз — тогда появится " + src.getName(), Toast.LENGTH_LONG).show();
			return;
		}
		try {
			FileInputStream in = new FileInputStream(src);
			FileOutputStream out = new FileOutputStream(dst);
			byte[] buf = new byte[8192];
			int n;
			while ((n = in.read(buf)) > 0)
				out.write(buf, 0, n);
			in.close();
			out.close();
			cfg.touchProfile = dst.getName();
			cfg.save(mPref);
			Toast.makeText(this, "Сохранено: " + dst.getName(), Toast.LENGTH_SHORT).show();
			showTab(2);
		} catch (Exception e) {
			Toast.makeText(this, "Не удалось сохранить: " + e.getMessage(), Toast.LENGTH_LONG).show();
		}
	}

	// ---------- вкладка «Запуск» ----------

	void buildLaunchTab(LinearLayout page) {
		LinearLayout c = card("Командная строка движка");
		int[] scr = screenSize();
		TextView preview = text("-game " + cfg.gameDir + " " + ArgsBuilder.build(cfg, scr[0], scr[1]), 12, COL_TEXT, false);
		preview.setTypeface(Typeface.MONOSPACE);
		preview.setTextIsSelectable(true);
		c.addView(preview);
		addCard(page, c);

		LinearLayout e = card("Свои параметры");
		e.addView(text("Добавляются в конец строки, например: +cl_showfps 1", 12, COL_DIM, false));
		final EditText extra = edit(cfg.extraArgs, "+cl_showfps 1");
		extra.addTextChangedListener(new TextWatcher() {
			public void beforeTextChanged(CharSequence s, int a, int b, int d) { }
			public void onTextChanged(CharSequence s, int a, int b, int d) { }
			public void afterTextChanged(Editable ed) {
				if (building)
					return;
				cfg.extraArgs = ed.toString();
				cfg.save(mPref);
			}
		});
		e.addView(extra);
		e.addView(button("Обновить предпросмотр", 0xFF3D3D3D, new View.OnClickListener() {
			public void onClick(View v) { showTab(3); }
		}));
		addCard(page, e);

		LinearLayout r = card("Сброс");
		r.addView(button("Сбросить все настройки (кроме пути к игре)", 0xFF5A2A2A, new View.OnClickListener() {
			public void onClick(View v) {
				new AlertDialog.Builder(LauncherActivity.this)
					.setTitle("Сбросить настройки?")
					.setNegativeButton("Отмена", null)
					.setPositiveButton("Сбросить", new DialogInterface.OnClickListener() {
						public void onClick(DialogInterface d, int w) {
							cfg.resetKeepingPath();
							cfg.save(mPref);
							showTab(3);
						}
					})
					.show();
			}
		}));
		addCard(page, r);
	}

	// ---------- запуск ----------

	void launch() {
		cfg.save(mPref);

		File gameFolder = GameScanner.findChildIgnoreCase(new File(cfg.gamePath), cfg.gameDir);
		if (!GameScanner.hasGameinfo(gameFolder)) {
			new AlertDialog.Builder(this)
				.setTitle("Не найдены файлы игры")
				.setMessage("В папке " + gameFolder.getPath() + " нет gameinfo.txt. Проверь путь на вкладке «Игра».")
				.setPositiveButton("К настройкам", new DialogInterface.OnClickListener() {
					public void onClick(DialogInterface d, int w) { showTab(0); }
				})
				.show();
			return;
		}

		int[] scr = screenSize();
		String args = ArgsBuilder.build(cfg, scr[0], scr[1]);

		mPref.edit()
			.putString("argv", args)
			.putString("gamepath", cfg.gamePath)
			.putBoolean("immersive_mode", true)
			.commit();

		Intent intent = new Intent(this, SDLActivity.class);
		intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
		intent.putExtra("gamedir", cfg.gameDir);
		intent.putExtra("argv", args);
		if (cfg.gameLibDir != null && !cfg.gameLibDir.isEmpty())
			intent.putExtra("gamelibdir", cfg.gameLibDir);
		startActivity(intent);
	}
}
