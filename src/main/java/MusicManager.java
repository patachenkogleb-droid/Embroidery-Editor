import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import java.io.File;

public class MusicManager {

    private MediaPlayer mediaPlayer;
    private boolean isMuted = false;

    public MusicManager(String filePath) {
        try {
            File file = new File(filePath);
            if (file.exists()) {
                Media media = new Media(file.toURI().toString());
                mediaPlayer = new MediaPlayer(media);
                mediaPlayer.setCycleCount(MediaPlayer.INDEFINITE);
                mediaPlayer.setVolume(0.3);
            } else {
                System.out.println("Попередження: Аудіофайл не знайдено за шляхом: " + filePath);
            }
        } catch (Exception e) {
            System.out.println("Помилка ініціалізації аудіо: " + e.getMessage());
        }
    }

    public void startMusic() {
        if (mediaPlayer != null) {
            mediaPlayer.play();
        }
    }

    public void toggleMusic() {
        if (mediaPlayer != null) {
            isMuted = !isMuted;
            mediaPlayer.setMute(isMuted);
        }
    }
}