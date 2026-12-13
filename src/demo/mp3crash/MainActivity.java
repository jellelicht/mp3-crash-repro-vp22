package demo.mp3crash;

import android.app.Activity;
import android.content.res.AssetFileDescriptor;
import android.media.SoundPool;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.Log;

import java.io.IOException;

// Loads assets/clip.mp3 into a SoundPool in a loop. Each load() creates,
// runs and releases one audio/mpeg decoder.
// Extras: --ei pools N (SoundPools in parallel, default 1)
//         --ei repeat N (loads per pool per round, default 1)
public class MainActivity extends Activity {
	private static final String TAG = "Mp3CrashDemo";
	private static final long ROUND_MS = 1500;

	private SoundPool[] pools;
	private int repeat;
	private volatile boolean running = true;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		int n = getIntent().getIntExtra("pools", 1);
		repeat = getIntent().getIntExtra("repeat", 1);
		Log.i(TAG, "pools=" + n + " repeat=" + repeat);
		pools = new SoundPool[n];
		for (int i = 0; i < n; i++) {
			pools[i] = new SoundPool.Builder().setMaxStreams(8).build();
			pools[i].setOnLoadCompleteListener((p, id, st) -> p.unload(id));
		}
		new Thread(this::loop, "loader").start();
	}

	private void loop() {
		for (int round = 1; running; round++) {
			Log.i(TAG, "round " + round);
			for (SoundPool pool : pools) {
				for (int r = 0; r < repeat; r++) {
					try (AssetFileDescriptor fd = getAssets().openFd("clip.mp3")) {
						pool.load(fd, 1);
					} catch (IOException e) {
						throw new RuntimeException(e);
					}
				}
			}
			SystemClock.sleep(ROUND_MS);
		}
	}

	@Override
	protected void onDestroy() {
		running = false;
		for (SoundPool pool : pools) pool.release();
		super.onDestroy();
	}
}
