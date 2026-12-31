/*
 * Copyright 2015-2016 Nickolay Savchenko
 * Copyright 2017-2018 Nikita Shakarun
 * Copyright 2019-2022 Yury Kharchenko
 * Copyright 2022-2024 Arman Jussupgaliyev
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package javax.microedition.shell;

import static ru.playsoftware.j2meloader.util.Constants.*;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.content.res.TypedArray;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.method.DigitsKeyListener;
import android.util.TypedValue;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView.AdapterContextMenuInfo;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.AppCompatCheckBox;
import androidx.preference.PreferenceManager;

import org.acra.ACRA;
import org.acra.ErrorReporter;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Objects;

import javax.microedition.lcdui.Alert;
import javax.microedition.lcdui.Canvas;
import javax.microedition.lcdui.Displayable;
import javax.microedition.lcdui.Form;
import javax.microedition.lcdui.List;
import javax.microedition.lcdui.ViewHandler;
import javax.microedition.lcdui.event.SimpleEvent;
import javax.microedition.lcdui.Screen;
import javax.microedition.lcdui.commands.ScreenSoftBar;
import javax.microedition.lcdui.keyboard.VirtualKeyboard;

import id.sahallab.phantom.PhantomButton;
import id.sahallab.phantom.PhantomKeyMap;
import javax.microedition.location.LocationProviderImpl;
import javax.microedition.util.ContextHolder;

import io.reactivex.SingleObserver;
import io.reactivex.disposables.Disposable;
import id.sahallab.phantom.BuildConfig;
import id.sahallab.phantom.R;
import ru.playsoftware.j2meloader.config.Config;
import id.sahallab.phantom.databinding.ActivityMicroBinding;
import ru.playsoftware.j2meloader.util.Constants;
import ru.playsoftware.j2meloader.util.LogUtils;

public class MicroActivity extends AppCompatActivity {
	private static final int ORIENTATION_DEFAULT = 0;
	private static final int ORIENTATION_AUTO = 1;
	private static final int ORIENTATION_PORTRAIT = 2;
	private static final int ORIENTATION_LANDSCAPE = 3;

	private Displayable current;
	private boolean visible;
	private boolean actionBarEnabled;
	private boolean statusBarEnabled;
	private MicroLoader microLoader;
	private String appName;
	private InputMethodManager inputMethodManager;
	private int menuKey;
	private String appPath;

	public ActivityMicroBinding binding;

	// Phantom shell
	private boolean userPaused;
	private boolean numpadOpen;

	@Override
	public void onCreate(Bundle savedInstanceState) {
		lockNightMode();
		super.onCreate(savedInstanceState);
		ContextHolder.setCurrentActivity(this);

		binding = ActivityMicroBinding.inflate(getLayoutInflater());
		View view = binding.getRoot();
		setContentView(view);
		setSupportActionBar(binding.toolbar);
		setupPhantomShell();

		SharedPreferences sp = PreferenceManager.getDefaultSharedPreferences(getApplicationContext());
		actionBarEnabled = sp.getBoolean(PREF_TOOLBAR, false);
		statusBarEnabled = sp.getBoolean(PREF_STATUSBAR, false);
		if (sp.getBoolean(PREF_ADD_CUTOUT_AREA, false) && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
			getWindow().getAttributes().layoutInDisplayCutoutMode =
					WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
		}
		if (sp.getBoolean(PREF_KEEP_SCREEN, false)) {
			getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
		}
		ContextHolder.setVibration(sp.getBoolean(PREF_VIBRATION, true));
		Canvas.setScreenshotRawMode(sp.getBoolean(PREF_SCREENSHOT_SWITCH, false));
		Intent intent = getIntent();
		if (BuildConfig.FULL_EMULATOR) {
			appName = intent.getStringExtra(KEY_MIDLET_NAME);
			Uri data = intent.getData();
			if (data == null) {
				showErrorDialog("Invalid intent: app path is null");
				return;
			}
			appPath = data.toString();
		} else {
			appName = getTitle().toString();
			appPath = getApplicationInfo().dataDir + "/files/converted/midlet";
			File dir = new File(appPath);
			if (!dir.exists() && !dir.mkdirs()) {
				throw new RuntimeException("Can't access file system");
			}
		}
		String arguments = intent.getStringExtra(KEY_START_ARGUMENTS);
		if (arguments != null) {
			MidletSystem.setProperty("com.nokia.mid.cmdline", arguments);
			String[] arr = arguments.split(";");
			for (String s: arr) {
				if (s.length() == 0) {
					continue;
				}
				if (s.contains("=")) {
					int i = s.indexOf('=');
					String k = s.substring(0, i);
					String v = s.substring(i + 1);
					MidletSystem.setProperty(k, v);
				} else {
					MidletSystem.setProperty(s, "");
				}
			}
		}
		MidletSystem.setProperty("com.nokia.mid.cmdline.instance", "1");
		microLoader = new MicroLoader(this, appPath);
		if (!microLoader.init()) {
			Config.startApp(this, appName, appPath, true, arguments);
			finish();
			return;
		}
		microLoader.applyConfiguration();
		VirtualKeyboard vk = ContextHolder.getVk();
		int orientation = microLoader.getOrientation();
		if (vk != null) {
			vk.setView(binding.overlayView);
			binding.overlayView.addLayer(vk);
			if (vk.isPhone()) {
				orientation = ORIENTATION_PORTRAIT;
			}
		}
		// Phantom shell dirancang portrait (mockup Ungu-Biru).
		setOrientation(ORIENTATION_PORTRAIT);
		updatePhantomLcd();
		menuKey = microLoader.getMenuKeyCode();
		inputMethodManager = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);

		try {
			loadMIDlet();
		} catch (Exception e) {
			e.printStackTrace();
			showErrorDialog(e.toString());
		}
	}

	public void lockNightMode() {
		int current = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
		if (current == Configuration.UI_MODE_NIGHT_YES) {
			AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
		} else {
			AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
		}
	}

	@Override
	public void onResume() {
		super.onResume();
		visible = true;
		if (!userPaused) {
			MidletThread.resumeApp();
		}
	}

	@Override
	public void onPause() {
		visible = false;
		hideSoftInput();
		MidletThread.pauseApp();
		super.onPause();
	}

	private void hideSoftInput() {
		if (inputMethodManager != null) {
			IBinder windowToken = binding.displayableContainer.getWindowToken();
			inputMethodManager.hideSoftInputFromWindow(windowToken, 0);
		}
	}

	@Override
	public void onWindowFocusChanged(boolean hasFocus) {
		super.onWindowFocusChanged(hasFocus);
		if (hasFocus && Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT &&
				current instanceof Canvas) {
			hideSystemUI();
		}
	}

	@SuppressLint("SourceLockedOrientationActivity")
	private void setOrientation(int orientation) {
		switch (orientation) {
			case ORIENTATION_AUTO:
				setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR);
				break;
			case ORIENTATION_PORTRAIT:
				setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT);
				break;
			case ORIENTATION_LANDSCAPE:
				setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE);
				break;
			case ORIENTATION_DEFAULT:
			default:
				setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
				break;
		}
	}

	private void loadMIDlet() throws Exception {
		LinkedHashMap<String, String> midlets = microLoader.loadMIDletList();
		int size = midlets.size();
		String[] midletsNameArray = midlets.values().toArray(new String[0]);
		String[] midletsClassArray = midlets.keySet().toArray(new String[0]);
		if (size == 0) {
			throw new Exception("No MIDlets found");
		} else if (size == 1) {
			MidletThread.create(microLoader, midletsClassArray[0]);
		} else {
			showMidletDialog(midletsNameArray, midletsClassArray);
		}
	}

	private void showMidletDialog(String[] names, final String[] classes) {
		AlertDialog.Builder builder = new AlertDialog.Builder(this)
				.setTitle(R.string.select_dialog_title)
				.setItems(names, (d, n) -> {
					String clazz = classes[n];
					ErrorReporter errorReporter = ACRA.getErrorReporter();
					String report = errorReporter.getCustomData(Constants.KEY_APPCENTER_ATTACHMENT);
					StringBuilder sb = new StringBuilder();
					if (report != null) {
						sb.append(report).append("\n");
					}
					sb.append("Begin app: ").append(names[n]).append(", ").append(clazz);
					errorReporter.putCustomData(Constants.KEY_APPCENTER_ATTACHMENT, sb.toString());
					MidletThread.create(microLoader, clazz);
					MidletThread.resumeApp();
				})
				.setOnCancelListener(d -> {
					d.dismiss();
					MidletThread.notifyDestroyed();
				});
		builder.show();
	}

	void showErrorDialog(String message) {
		AlertDialog.Builder builder = new AlertDialog.Builder(this)
				.setIcon(android.R.drawable.ic_dialog_alert)
				.setTitle(R.string.error)
				.setMessage(message)
				.setPositiveButton(android.R.string.ok, (d, w) -> MidletThread.notifyDestroyed());
		builder.setOnCancelListener(dialogInterface -> MidletThread.notifyDestroyed());
		builder.show();
	}

	private int getToolBarHeight() {
		int[] attrs = new int[]{androidx.appcompat.R.attr.actionBarSize};
		TypedArray ta = obtainStyledAttributes(attrs);
		int toolBarHeight = ta.getDimensionPixelSize(0, -1);
		ta.recycle();
		return toolBarHeight;
	}

	private void hideSystemUI() {
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
			int flags = View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
			if (!statusBarEnabled) {
				flags |= View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
						| View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_FULLSCREEN;
			}
			getWindow().getDecorView().setSystemUiVisibility(flags);
		} else if (!statusBarEnabled) {
			getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
					WindowManager.LayoutParams.FLAG_FULLSCREEN);
		}
	}

	private void showSystemUI() {
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
			getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_VISIBLE);
		} else {
			getWindow().clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
		}
	}

	public void setCurrent(Displayable displayable) {
		ViewHandler.postEvent(new SetCurrentEvent(current, displayable));
		current = displayable;
	}

	public Displayable getCurrent() {
		return current;
	}

	public boolean isVisible() {
		return visible;
	}

	public void showExitConfirmation() {
		AlertDialog.Builder alertBuilder = new AlertDialog.Builder(this);
		alertBuilder.setTitle(R.string.CONFIRMATION_REQUIRED)
				.setMessage(R.string.FORCE_CLOSE_CONFIRMATION)
				.setPositiveButton(android.R.string.ok, (d, w) -> {
					hideSoftInput();
					MidletThread.destroyApp();
				})
				.setNeutralButton(R.string.action_settings, (d, w) -> {
					hideSoftInput();
					Config.startApp(this, appName, appPath, true);
					MidletThread.destroyApp();
				})
				.setNegativeButton(android.R.string.cancel, null);
		alertBuilder.create().show();
	}

	@Override
	public boolean dispatchKeyEvent(KeyEvent event) {
		if (event.getKeyCode() == KeyEvent.KEYCODE_MENU)
			if (current instanceof Canvas && binding.displayableContainer.dispatchKeyEvent(event)) {
				return true;
			} else if (event.getAction() == KeyEvent.ACTION_DOWN) {
				if (event.getRepeatCount() == 0) {
					event.startTracking();
					return true;
				} else if (event.isLongPress()) {
					return onKeyLongPress(event.getKeyCode(), event);
				}
			} else if (event.getAction() == KeyEvent.ACTION_UP) {
				return onKeyUp(event.getKeyCode(), event);
			}
		return super.dispatchKeyEvent(event);
	}

	@Override
	public void openOptionsMenu() {
		if (!actionBarEnabled &&
				Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT && current instanceof Canvas) {
			showSystemUI();
		}
		super.openOptionsMenu();
	}

	@Override
	public boolean onKeyLongPress(int keyCode, KeyEvent event) {
		if (keyCode == menuKey || keyCode == KeyEvent.KEYCODE_BACK || keyCode == KeyEvent.KEYCODE_MENU) {
			showExitConfirmation();
			return true;
		}
		return super.onKeyLongPress(keyCode, event);
	}

	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		if (keyCode == KeyEvent.KEYCODE_MENU) {
			return false;
		}
		return super.onKeyDown(keyCode, event);
	}

	@Override
	public boolean onKeyUp(int keyCode, KeyEvent event) {
		if ((keyCode == menuKey || keyCode == KeyEvent.KEYCODE_BACK || keyCode == KeyEvent.KEYCODE_MENU)
				&& (event.getFlags() & (KeyEvent.FLAG_LONG_PRESS | KeyEvent.FLAG_CANCELED)) == 0) {
			openOptionsMenu();
			return true;
		}
		return super.onKeyUp(keyCode, event);
	}

	@Override
	public void onBackPressed() {
		// Intentionally overridden by empty due to support for back-key remapping.
	}

	@Override
	public boolean onCreateOptionsMenu(Menu menu) {
		MenuInflater inflater = getMenuInflater();
		inflater.inflate(R.menu.midlet_displayable, menu);
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2) {
			menu.findItem(R.id.action_lock_orientation).setVisible(true);
		}
		if (actionBarEnabled) {
			menu.findItem(R.id.action_ime_keyboard).setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS);
			menu.findItem(R.id.action_take_screenshot).setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS);
		}
		if (inputMethodManager == null) {
			menu.findItem(R.id.action_ime_keyboard).setVisible(false);
		}
		if (ContextHolder.getVk() == null) {
			menu.findItem(R.id.action_submenu_vk).setVisible(false);
		}
		return true;
	}

	@Override
	public boolean onPrepareOptionsMenu(Menu menu) {
		if (current instanceof Canvas) {
			menu.setGroupVisible(R.id.action_group_canvas, true);
			VirtualKeyboard vk = ContextHolder.getVk();
			if (vk != null) {
				boolean visible = vk.getLayoutEditMode() != VirtualKeyboard.LAYOUT_EOF;
				menu.findItem(R.id.action_layout_edit_finish).setVisible(visible);
			}
		} else {
			menu.setGroupVisible(R.id.action_group_canvas, false);
		}
		return true;
	}

	@Override
	public boolean onOptionsItemSelected(@NonNull MenuItem item) {
		int id = item.getItemId();
		if (id == R.id.action_exit_midlet) {
			showExitConfirmation();
		} else if (id == R.id.action_save_log) {
			saveLog();
		} else if (id == R.id.action_lock_orientation) {
			if (item.isChecked()) {
				VirtualKeyboard vk = ContextHolder.getVk();
				int orientation = vk != null && vk.isPhone() ? ORIENTATION_PORTRAIT : microLoader.getOrientation();
				setOrientation(orientation);
				item.setChecked(false);
			} else {
				item.setChecked(true);
				setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LOCKED);
			}
		} else if (id == R.id.action_ime_keyboard) {
			inputMethodManager.toggleSoftInputFromWindow(binding.displayableContainer.getWindowToken(),
					InputMethodManager.SHOW_FORCED, 0);
		} else if (id == R.id.action_take_screenshot) {
			takeScreenshot();
		} else if (id == R.id.action_limit_fps) {
			showLimitFpsDialog();
		} else if (ContextHolder.getVk() != null) {
			// Handled only when virtual keyboard is enabled
			handleVkOptions(id);
		}
		return true;
	}

	private void handleVkOptions(int id) {
		VirtualKeyboard vk = ContextHolder.getVk();
		if (id == R.id.action_layout_edit_mode) {
			vk.setLayoutEditMode(VirtualKeyboard.LAYOUT_KEYS);
			Toast.makeText(this, R.string.layout_edit_mode, Toast.LENGTH_SHORT).show();
		} else if (id == R.id.action_layout_scale_mode) {
			vk.setLayoutEditMode(VirtualKeyboard.LAYOUT_SCALES);
			Toast.makeText(this, R.string.layout_scale_mode, Toast.LENGTH_SHORT).show();
		} else if (id == R.id.action_layout_edit_finish) {
			vk.setLayoutEditMode(VirtualKeyboard.LAYOUT_EOF);
			Toast.makeText(this, R.string.layout_edit_finished, Toast.LENGTH_SHORT).show();
			showSaveVkAlert(false);
		} else if (id == R.id.action_layout_switch) {
			showSetLayoutDialog();
		} else if (id == R.id.action_hide_buttons) {
			showHideButtonDialog();
		}
	}

	@SuppressLint("CheckResult")
	private void takeScreenshot() {
		microLoader.takeScreenshot((Canvas) current, new SingleObserver<String>() {
			@Override
			public void onSubscribe(@NonNull Disposable d) {
			}

			@Override
			public void onSuccess(@NonNull String s) {
				Toast.makeText(MicroActivity.this, getString(R.string.screenshot_saved)
						+ " " + s, Toast.LENGTH_LONG).show();
			}

			@Override
			public void onError(@NonNull Throwable e) {
				e.printStackTrace();
				Toast.makeText(MicroActivity.this, R.string.error, Toast.LENGTH_SHORT).show();
			}
		});
	}

	private void saveLog() {
		try {
			LogUtils.writeLog();
			Toast.makeText(this, R.string.log_saved, Toast.LENGTH_SHORT).show();
		} catch (IOException e) {
			e.printStackTrace();
			Toast.makeText(this, R.string.error, Toast.LENGTH_SHORT).show();
		}
	}

	private void showHideButtonDialog() {
		final VirtualKeyboard vk = ContextHolder.getVk();
		boolean[] states = vk.getKeysVisibility();
		boolean[] changed = states.clone();
		new AlertDialog.Builder(this)
				.setTitle(R.string.hide_buttons)
				.setMultiChoiceItems(vk.getKeyNames(), changed, (dialog, which, isChecked) -> {})
				.setPositiveButton(android.R.string.ok, (dialog, which) -> {
					if (!Arrays.equals(states, changed)) {
						vk.setKeysVisibility(changed);
						showSaveVkAlert(true);
					}
				}).show();
	}

	private void showSaveVkAlert(boolean keepScreenPreferred) {
		AlertDialog.Builder builder = new AlertDialog.Builder(this);
		builder.setTitle(R.string.CONFIRMATION_REQUIRED);
		builder.setMessage(R.string.pref_vk_save_alert);
		builder.setNegativeButton(android.R.string.no, null);
		AlertDialog dialog = builder.create();

		final VirtualKeyboard vk = ContextHolder.getVk();
		if (vk.isPhone()) {
			AppCompatCheckBox cb = new AppCompatCheckBox(this);
			cb.setText(R.string.opt_save_screen_params);
			cb.setChecked(keepScreenPreferred);

			TypedValue out = new TypedValue();
			getTheme().resolveAttribute(androidx.appcompat.R.attr.dialogPreferredPadding, out, true);
			int paddingH = getResources().getDimensionPixelOffset(out.resourceId);
			int paddingT = getResources().getDimensionPixelOffset(androidx.appcompat.R.dimen.abc_dialog_padding_top_material);
			dialog.setView(cb, paddingH, paddingT, paddingH, 0);

			dialog.setButton(dialog.BUTTON_POSITIVE, getText(android.R.string.yes), (d, w) -> {
				if (cb.isChecked()) {
					vk.saveScreenParams();
				}
				vk.onLayoutChanged(VirtualKeyboard.TYPE_CUSTOM);
			});
		} else {
			dialog.setButton(dialog.BUTTON_POSITIVE, getText(android.R.string.yes), (d, w) ->
					ContextHolder.getVk().onLayoutChanged(VirtualKeyboard.TYPE_CUSTOM));
		}
		dialog.show();
	}

	private void showSetLayoutDialog() {
		final VirtualKeyboard vk = ContextHolder.getVk();
		AlertDialog.Builder builder = new AlertDialog.Builder(this)
				.setTitle(R.string.layout_switch)
				.setSingleChoiceItems(R.array.PREF_VK_TYPE_ENTRIES, vk.getLayout(), null)
				.setPositiveButton(android.R.string.ok, (d, w) -> {
					vk.setLayout(((AlertDialog) d).getListView().getCheckedItemPosition());
					if (vk.isPhone()) {
						setOrientation(ORIENTATION_PORTRAIT);
					} else {
						setOrientation(microLoader.getOrientation());
					}
				});
		builder.show();
	}

	private void showLimitFpsDialog() {
		EditText editText = new EditText(this);
		editText.setHint(R.string.unlimited);
		editText.setInputType(InputType.TYPE_CLASS_NUMBER);
		editText.setKeyListener(DigitsKeyListener.getInstance("0123456789"));
		editText.setMaxLines(1);
		editText.setSingleLine(true);
		float density = getResources().getDisplayMetrics().density;
		LinearLayout linearLayout = new LinearLayout(this);
		LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
				ViewGroup.LayoutParams.WRAP_CONTENT);
		int margin = (int) (density * 20);
		params.setMargins(margin, 0, margin, 0);
		linearLayout.addView(editText, params);
		int paddingVertical = (int) (density * 16);
		int paddingHorizontal = (int) (density * 8);
		editText.setPadding(paddingHorizontal, paddingVertical, paddingHorizontal, paddingVertical);
		new AlertDialog.Builder(this)
				.setTitle(R.string.PREF_LIMIT_FPS)
				.setView(linearLayout)
				.setPositiveButton(android.R.string.ok, (d, w) -> {
					Editable text = editText.getText();
					int fps = 0;
					try {
						fps = TextUtils.isEmpty(text) ? 0 : Integer.parseInt(text.toString().trim());
					} catch (NumberFormatException ignored) {
					}
					microLoader.setLimitFps(fps);
				})
				.setNegativeButton(android.R.string.cancel, null)
				.setNeutralButton(R.string.reset, ((d, which) -> microLoader.setLimitFps(-1)))
				.show();
	}

	@Override
	public boolean onContextItemSelected(@NonNull MenuItem item) {
		if (current instanceof Form) {
			((Form) current).contextMenuItemSelected(item);
		} else if (current instanceof List) {
			AdapterContextMenuInfo info = (AdapterContextMenuInfo) item.getMenuInfo();
			((List) current).contextMenuItemSelected(item, info.position);
		}

		return super.onContextItemSelected(item);
	}

	public void onActivityResult(int requestCode, int resultCode, Intent data) {
		super.onActivityResult(requestCode, resultCode, data);
		ContextHolder.notifyOnActivityResult(requestCode, resultCode, data);
	}

	public String getAppName() {
		return appName;
	}

	private class SetCurrentEvent extends SimpleEvent {
		private final Displayable current;
		private final Displayable next;

		private SetCurrentEvent(Displayable current, Displayable next) {
			this.current = current;
			this.next = next;
		}

		@Override
		public void process() {
			closeOptionsMenu();
			if (current != null) {
				current.clearDisplayableView();
			}
			if (next instanceof Alert) {
				return;
			}
			binding.displayableContainer.removeAllViews();
			ActionBar actionBar = Objects.requireNonNull(getSupportActionBar());
			LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) binding.toolbar.getLayoutParams();
			int toolbarHeight = 0;
			if (next instanceof Canvas) {
				hideSystemUI();
				if (!actionBarEnabled) {
					actionBar.hide();
				} else {
					final String title = next.getTitle();
					actionBar.setTitle(title == null ? appName : title);
					toolbarHeight = (int) (getToolBarHeight() / 1.5);
					layoutParams.height = toolbarHeight;
				}
			} else {
				showSystemUI();
				actionBar.show();
				final String title = next != null ? next.getTitle() : null;
				actionBar.setTitle(title == null ? appName : title);
				toolbarHeight = getToolBarHeight();
				layoutParams.height = toolbarHeight;
			}
			binding.overlayView.setLocation(0, 0);
			layoutParams.height = 0;
			binding.toolbar.setLayoutParams(layoutParams);
			invalidateOptionsMenu();
			if (next != null) {
				binding.displayableContainer.addView(next.getDisplayableView());
			}
			updatePhantomLcd();
			updatePhantomSoftLabels();
		}
	}


	// ---------- Phantom shell ungu-biru ----------

	private void setupPhantomShell() {
		// Lebar game 640px pada layar 720px (89%) + padding bezel.
		int screenW = getResources().getDisplayMetrics().widthPixels;
		int gameW = PhantomKeyMap.gameWidthPx(screenW);
		int pad = binding.gameFrame.getPaddingLeft()
				+ binding.gameFrame.getPaddingRight();
		android.view.ViewGroup.LayoutParams lp = binding.gameFrame.getLayoutParams();
		lp.width = gameW + pad;
		// Tinggi frame = aspek game persis, tidak ada area hitam sisa.
		int vw = Displayable.getVirtualWidth();
		int vh = Displayable.getVirtualHeight();
		if (vw > 0 && vh > 0 && lp instanceof LinearLayout.LayoutParams) {
			LinearLayout.LayoutParams llp = (LinearLayout.LayoutParams) lp;
			llp.height = gameW * vh / vw + pad;
			llp.weight = 0;
		}
		binding.gameFrame.setLayoutParams(lp);

		PhantomButton.Listener listener = new PhantomButton.Listener() {
			@Override
			public void onPhantomPress(int action) {
				phantomPress(action);
			}

			@Override
			public void onPhantomRelease(int action) {
				phantomRelease(action);
			}
		};
		binding.btnUp.setup(PhantomKeyMap.UP, PhantomButton.SHAPE_TAP, "", "", false, listener);
		binding.btnLeft.setup(PhantomKeyMap.LEFT, PhantomButton.SHAPE_TAP, "", "", false, listener);
		binding.btnRight.setup(PhantomKeyMap.RIGHT, PhantomButton.SHAPE_TAP, "", "", false, listener);
		binding.btnDown.setup(PhantomKeyMap.DOWN, PhantomButton.SHAPE_TAP, "", "", false, listener);
		// Hub tengah D-pad bukan tombol (tidak mengirim key apa pun).
		binding.btnHub.setup(-1, PhantomButton.SHAPE_TAP, "", "", false, null);
		binding.btnHub.setClickable(false);
		binding.btnOk.setup(PhantomKeyMap.OK_FIRE, PhantomButton.SHAPE_TAP, "", "", true, listener);
		binding.btnSoftLeft.setup(PhantomKeyMap.SOFT_LEFT,
				PhantomButton.SHAPE_PILL, "", "", false, listener);
		binding.btnSoftRight.setup(PhantomKeyMap.SOFT_RIGHT,
				PhantomButton.SHAPE_PILL, "", "", false, listener);
		binding.btnMenu.setup(PhantomKeyMap.MENU_EMULATOR, PhantomButton.SHAPE_TAP, "", "", true, listener);
		binding.btnNumpadToggle.setup(PhantomKeyMap.NUMPAD_TOGGLE,
				PhantomButton.SHAPE_PILL, "123", "", false, listener);

		// Numpad 1-9 * 0 #, dibuat programatis 4 baris.
		int[] numActions = {
				PhantomKeyMap.NUM_1, PhantomKeyMap.NUM_2, PhantomKeyMap.NUM_3,
				PhantomKeyMap.NUM_4, PhantomKeyMap.NUM_5, PhantomKeyMap.NUM_6,
				PhantomKeyMap.NUM_7, PhantomKeyMap.NUM_8, PhantomKeyMap.NUM_9,
				PhantomKeyMap.STAR, PhantomKeyMap.NUM_0, PhantomKeyMap.POUND};
		for (int row = 0; row < 4; row++) {
			LinearLayout rowLayout = new LinearLayout(this);
			rowLayout.setOrientation(LinearLayout.HORIZONTAL);
			rowLayout.setMotionEventSplittingEnabled(true);
			rowLayout.setLayoutParams(new LinearLayout.LayoutParams(
					android.view.ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
			for (int col = 0; col < 3; col++) {
				int action = numActions[row * 3 + col];
				PhantomButton b = new PhantomButton(this);
				b.setup(action, PhantomButton.SHAPE_RECT,
						PhantomKeyMap.label(action), "", false, listener);
				b.setLayoutParams(new LinearLayout.LayoutParams(0,
						android.view.ViewGroup.LayoutParams.MATCH_PARENT, 1f));
				rowLayout.addView(b);
			}
			binding.numpadPanel.addView(rowLayout);
		}

		// Y/X/B/A = diagonal 1/3/7/9, START = jeda, SELECT = screenshot.
		binding.btnY.setup(PhantomKeyMap.NUM_1, PhantomButton.SHAPE_TAP, "", "", false, listener);
		binding.btnX.setup(PhantomKeyMap.NUM_3, PhantomButton.SHAPE_TAP, "", "", false, listener);
		binding.btnB.setup(PhantomKeyMap.NUM_7, PhantomButton.SHAPE_TAP, "", "", false, listener);
		binding.btnA.setup(PhantomKeyMap.NUM_9, PhantomButton.SHAPE_TAP, "", "", false, listener);
		binding.btnStart.setup(PhantomKeyMap.PAUSE, PhantomButton.SHAPE_TAP, "", "", false, listener);
		binding.btnSelect.setup(PhantomKeyMap.SCREENSHOT, PhantomButton.SHAPE_TAP, "", "", false, listener);
		positionPhantomTapAreas();

		Canvas.softLabelsChanged = this::updatePhantomSoftLabels;
		ScreenSoftBar.softLabelsChanged = this::updatePhantomSoftLabels;
		updatePhantomLcd();
	}

	/** Area tap tepat di atas tombol gambar referensi (fraksi layar). */
	private void positionPhantomTapAreas() {
		int w = getResources().getDisplayMetrics().widthPixels;
		int h = getResources().getDisplayMetrics().heightPixels;
		place(binding.btnMenu, w, h, 0.287f, 0.556f, 0.380f, 0.591f);
		place(binding.btnNumpadToggle, w, h, 0.395f, 0.556f, 0.490f, 0.591f);
		place(binding.btnSoftRight, w, h, 0.502f, 0.556f, 0.596f, 0.591f);
		place(binding.btnSoftLeft, w, h, 0.608f, 0.556f, 0.715f, 0.591f);
		place(binding.btnUp, w, h, 0.202f, 0.638f, 0.304f, 0.696f);
		place(binding.btnLeft, w, h, 0.103f, 0.693f, 0.204f, 0.751f);
		place(binding.btnRight, w, h, 0.303f, 0.693f, 0.405f, 0.751f);
		place(binding.btnDown, w, h, 0.202f, 0.748f, 0.304f, 0.808f);
		place(binding.btnHub, w, h, 0.204f, 0.693f, 0.303f, 0.751f);
		place(binding.btnOk, w, h, 0.466f, 0.697f, 0.641f, 0.795f);
		place(binding.btnY, w, h, 0.640f, 0.648f, 0.754f, 0.712f);
		place(binding.btnX, w, h, 0.790f, 0.640f, 0.901f, 0.702f);
		place(binding.btnA, w, h, 0.789f, 0.710f, 0.905f, 0.775f);
		place(binding.btnB, w, h, 0.662f, 0.754f, 0.776f, 0.818f);
		place(binding.btnStart, w, h, 0.294f, 0.855f, 0.480f, 0.900f);
		place(binding.btnSelect, w, h, 0.519f, 0.855f, 0.705f, 0.900f);
	}

	private void place(View v, int w, int h, float x0, float y0, float x1, float y1) {
		android.widget.FrameLayout.LayoutParams lp =
				new android.widget.FrameLayout.LayoutParams(
						Math.round((x1 - x0) * w), Math.round((y1 - y0) * h));
		lp.leftMargin = Math.round(x0 * w);
		lp.topMargin = Math.round(y0 * h);
		v.setLayoutParams(lp);
	}

	private void phantomPress(int action) {
		if (action < 0) return;
		if (action == PhantomKeyMap.PAUSE) {
			userPaused = !userPaused;
			if (userPaused) MidletThread.pauseApp();
			else MidletThread.resumeApp();
			updatePhantomLcd();
			return;
		}
		if (action == PhantomKeyMap.SCREENSHOT) {
			if (current instanceof Canvas) takeScreenshot();
			return;
		}
		if (action == PhantomKeyMap.MENU_EMULATOR) {
			showPhantomMenu();
			return;
		}
		if (action == PhantomKeyMap.NUMPAD_TOGGLE) {
			numpadOpen = !numpadOpen;
			binding.numpadPanel.setVisibility(
					numpadOpen ? View.VISIBLE : View.GONE);
			binding.btnNumpadToggle.setLabel(numpadOpen ? "Tutup" : "123");
			// Area game berubah tinggi: hitung ulang ukuran Canvas.
			binding.displayableContainer.post(() -> {
				if (current instanceof Canvas) {
					((Canvas) current).updateSize();
				}
			});
			return;
		}
		if (current instanceof Canvas) {
			((Canvas) current).postKeyPressed(PhantomKeyMap.midpKeyCode(action));
		} else if (PhantomKeyMap.isSoftKey(action)) {
			if (current != null
					&& current.getSoftBar() instanceof ScreenSoftBar) {
				ScreenSoftBar bar = (ScreenSoftBar) current.getSoftBar();
				if (action == PhantomKeyMap.SOFT_LEFT) bar.fireLeft();
				else bar.fireRight();
			}
		} else {
			int androidKey = PhantomKeyMap.androidKeyCode(action);
			if (androidKey != PhantomKeyMap.NO_KEY) {
				binding.displayableContainer.dispatchKeyEvent(new KeyEvent(
						KeyEvent.ACTION_DOWN, androidKey));
			}
		}
	}

	private void phantomRelease(int action) {
		if (action < 0 || PhantomKeyMap.isShellAction(action)) return;
		if (current instanceof Canvas) {
			((Canvas) current).postKeyReleased(PhantomKeyMap.midpKeyCode(action));
		} else if (!PhantomKeyMap.isSoftKey(action)) {
			int androidKey = PhantomKeyMap.androidKeyCode(action);
			if (androidKey != PhantomKeyMap.NO_KEY) {
				binding.displayableContainer.dispatchKeyEvent(new KeyEvent(
						KeyEvent.ACTION_UP, androidKey));
			}
		}
	}

	private void updatePhantomSoftLabels() {
		if (binding == null) return;
		String left = null, right = null;
		if (current instanceof Canvas) {
			left = ((Canvas) current).getSoftLeftLabel();
			right = ((Canvas) current).getSoftRightLabel();
		} else if (current != null
				&& current.getSoftBar() instanceof ScreenSoftBar) {
			ScreenSoftBar bar = (ScreenSoftBar) current.getSoftBar();
			left = bar.getLeftLabel();
			right = bar.getRightLabel();
		}
		binding.btnSoftLeft.setLabel(left == null ? "" : left);
		binding.btnSoftRight.setLabel(right == null ? "" : right);
	}

	private void updatePhantomLcd() {
		if (binding == null) return;
		String title = current != null && current.getTitle() != null
				? current.getTitle() : appName;
		String text = (title == null ? "PHANTOM" : title)
				+ "  " + Displayable.getVirtualWidth()
				+ "x" + Displayable.getVirtualHeight()
				+ (userPaused ? "  JEDA" : "");
		binding.phantomLcd.setText(text);
		// Frame setinggi aspek game (240x320 -> 640x853 di lebar 720).
		int vw = Displayable.getVirtualWidth();
		int vh = Displayable.getVirtualHeight();
		if (vw > 0 && vh > 0) {
			int screenW = getResources().getDisplayMetrics().widthPixels;
			int gameW = PhantomKeyMap.gameWidthPx(screenW);
			int pad = binding.gameFrame.getPaddingLeft()
					+ binding.gameFrame.getPaddingRight();
			LinearLayout.LayoutParams lp =
					(LinearLayout.LayoutParams) binding.gameFrame.getLayoutParams();
			lp.width = gameW + pad;
			lp.height = gameW * vh / vw + pad;
			lp.weight = 0;
			binding.gameFrame.setLayoutParams(lp);
		}
	}

	private void showPhantomMenu() {
		String[] items = {
				userPaused ? "Lanjutkan" : "Jeda",
				"Tangkapan layar",
				numpadOpen ? "Tutup numpad" : "Buka numpad",
				"Pengaturan game",
				"Keluar"};
		new AlertDialog.Builder(this)
				.setTitle("Menu Phantom")
				.setItems(items, (d, which) -> {
					switch (which) {
						case 0:
							userPaused = !userPaused;
							if (userPaused) MidletThread.pauseApp();
							else MidletThread.resumeApp();
							updatePhantomLcd();
							break;
						case 1:
							if (current instanceof Canvas) takeScreenshot();
							else Toast.makeText(this,
									"Tangkapan layar hanya di layar game",
									Toast.LENGTH_SHORT).show();
							break;
						case 2:
							phantomPress(PhantomKeyMap.NUMPAD_TOGGLE);
							break;
						case 3:
							hideSoftInput();
							Config.startApp(this, appName, appPath, true);
							MidletThread.destroyApp();
							break;
						case 4:
							showExitConfirmation();
							break;
					}
				})
				.show();
	}

	@Override
	protected void onDestroy() {
		Canvas.softLabelsChanged = null;
		ScreenSoftBar.softLabelsChanged = null;
		binding = null;
		super.onDestroy();
	}

	@Override
	public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
		super.onRequestPermissionsResult(requestCode, permissions, grantResults);
		if (requestCode == 1) {
			synchronized (LocationProviderImpl.permissionLock) {
				LocationProviderImpl.permissionLock.notify();
			}
			LocationProviderImpl.permissionResult = grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED;
		}
	}
}
