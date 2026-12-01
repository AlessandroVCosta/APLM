
package ao.co.isptec.aplm.lab4;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import java.net.URL;

public class MainActivity extends Activity implements Handler.Callback {

    public static final String KEY_HANDLER_MSG = "status";

    private static final String TAG = "DL";
    private static final String IMAGE_SOURCE =
        "https://upload.wikimedia.org/wikipedia/commons/3/3f/JPEG_example_flower.jpg";

    private static final int STATUS_MESSAGE = 1;
    private static final int IMAGE_MESSAGE = 2;

    private Button btnDownloadFile;
    private Button btnDownloadFileAsync;
    private TextView statusTextView;
    private ImageView imageView;

    private Handler handler;
    private Runnable imageDownloader;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnDownloadFile = findViewById(R.id.btnDownloadFile);
        btnDownloadFileAsync = findViewById(R.id.btnDownloadFileAsync);
        imageView = findViewById(R.id.image_view);
        statusTextView = findViewById(R.id.status);

        // Handler associado à UI Thread
        handler = new Handler(Looper.getMainLooper(), this);

        // Trabalho executado pela Worker Thread
        imageDownloader = () -> downloadImage(IMAGE_SOURCE);

        btnDownloadFile.setOnClickListener(v -> {
            statusTextView.setText(R.string.download_started);
            imageView.setImageBitmap(null);

            new Thread(imageDownloader, "Download thread").start();
        });

        // Será implementado no exercício do AsyncTask
        btnDownloadFileAsync.setOnClickListener(v -> {
            statusTextView.setText("AsyncTask ainda não implementado.");
        });
    }

    private void downloadImage(String urlStr) {
        try {
            URL imageUrl = new URL(urlStr);
            Bitmap image = BitmapFactory.decodeStream(imageUrl.openStream());

            if (image != null) {
                Log.i(TAG, getString(R.string.download_success));

                Message statusMessage = handler.obtainMessage(
                        STATUS_MESSAGE,
                        getString(R.string.download_success)
                );
                handler.sendMessage(statusMessage);

                Message imageMessage = handler.obtainMessage(
                        IMAGE_MESSAGE,
                        image
                );
                handler.sendMessage(imageMessage);

            } else {
                Log.i(TAG, getString(R.string.download_failed_stream));
                sendStatus(getString(R.string.download_failed_stream));
            }

        } catch (Exception e) {
            Log.e(TAG, getString(R.string.download_failed), e);
            sendStatus(getString(R.string.download_failed));
        }
    }

    private void sendStatus(String status) {
        Message message = handler.obtainMessage(STATUS_MESSAGE, status);
        handler.sendMessage(message);
    }

    // Recebe as mensagens na UI Thread
    @Override
    public boolean handleMessage(Message msg) {

        switch (msg.what) {

            case STATUS_MESSAGE:
                statusTextView.setText((String) msg.obj);
                return true;

            case IMAGE_MESSAGE:
                Bitmap image = (Bitmap) msg.obj;
                imageView.setImageBitmap(image);
                return true;

            default:
                return false;
        }
    }
}
