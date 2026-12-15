import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.SourceDataLine;
import java.io.File;

public class Sound {
    public static final String FOLDER = "Sound Effects/";
    public static final String MUSIC_FILE = "background_music.wav";
    public static final float MUSIC_VOLUME_DB = -6f;

    private static volatile boolean musicOn = true;
    private static volatile boolean musicPlaying;
    private static Thread musicThread;

    public static synchronized void startMusic() {
        if (musicThread != null && musicThread.isAlive()) {
            return;
        }
        musicPlaying = true;
        musicThread = new Thread(Sound::loopMusic, "background-music");
        musicThread.setDaemon(true);
        musicThread.start();
    }

    public static void stopMusic() {
        musicPlaying = false;
    }

    public static boolean isMusicOn() {
        return musicOn;
    }

    public static void toggleMusic() {
        musicOn = !musicOn;
    }

    private static void loopMusic() {
        File file = new File(FOLDER + MUSIC_FILE);
        SourceDataLine line = null;
        byte[] buffer = new byte[16384];
        try {
            while (musicPlaying) {
                try (AudioInputStream in = AudioSystem.getAudioInputStream(file)) {
                    if (line == null) {
                        line = AudioSystem.getSourceDataLine(in.getFormat());
                        line.open(in.getFormat());
                        setVolume(line, MUSIC_VOLUME_DB);
                    }
                    int read;
                    while (musicPlaying && (read = in.read(buffer)) > 0) {
                        while (!musicOn && musicPlaying) {
                            line.stop();
                            Thread.sleep(100);
                        }
                        line.start();
                        line.write(buffer, 0, read);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Background music stopped: " + e);
        } finally {
            if (line != null) {
                line.stop();
                line.flush();
                line.close();
            }
        }
    }

    private static void setVolume(SourceDataLine line, float db) {
        if (line.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            FloatControl gain = (FloatControl) line.getControl(FloatControl.Type.MASTER_GAIN);
            gain.setValue(Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), db)));
        }
    }
}
