
package ao.co.isptec.aplm.lab4;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.AsyncTask;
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

        handler = new Handler(Looper.getMainLooper(), this);

        imageDownloader = () -> downloadImage(IMAGE_SOURCE);

        // Exercício 1.2 - Thread + Handler
        btnDownloadFile.setOnClickListener(v -> {
            statusTextView.setText(R.string.download_started);
            imageView.setImageBitmap(null);

            new Thread(imageDownloader, "Download thread").start();
        });

        // Exercício 1.3 - AsyncTask
        btnDownloadFileAsync.setOnClickListener(v -> {
            imageView.setImageBitmap(null);
            new ImageDownloadTask().execute(IMAGE_SOURCE);
        });
    }

    // Download utilizado no exercício 1.2
    private void downloadImage(String urlStr) {
        try {
            URL imageUrl = new URL(urlStr);
            Bitmap image = BitmapFactory.decodeStream(imageUrl.openStream());

            if (image != null) {
                Log.i(TAG, getString(R.string.download_success));

                handler.sendMessage(
                        handler.obtainMessage(STATUS_MESSAGE,
                                getString(R.string.download_success))
                );

                handler.sendMessage(
                        handler.obtainMessage(IMAGE_MESSAGE, image)
                );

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

    @Override
    public boolean handleMessage(Message msg) {
        switch (msg.what) {
            case STATUS_MESSAGE:
                statusTextView.setText((String) msg.obj);
                return true;

            case IMAGE_MESSAGE:
                imageView.setImageBitmap((Bitmap) msg.obj);
                return true;

            default:
                return false;
        }
    }

    // Exercício 1.3 - AsyncTask
    @SuppressWarnings("deprecation")
    private class ImageDownloadTask extends AsyncTask<String, Void, Bitmap> {

        @Override
        protected void onPreExecute() {
            statusTextView.setText(R.string.download_started);
        }

        @Override
        protected Bitmap doInBackground(String... urls) {
            try {
                URL imageUrl = new URL(urls[0]);
                return BitmapFactory.decodeStream(imageUrl.openStream());

            } catch (Exception e) {
                Log.e(TAG, "Erro no download com AsyncTask", e);
                return null;
            }
        }

        @Override
        protected void onPostExecute(Bitmap image) {
            if (image != null) {
                imageView.setImageBitmap(image);
                statusTextView.setText(R.string.download_success);
                Log.i(TAG, "AsyncTask: " + getString(R.string.download_success));

            } else {
                statusTextView.setText(R.string.download_failed);
                Log.e(TAG, "AsyncTask: " + getString(R.string.download_failed));
            }
        }
    }
}
