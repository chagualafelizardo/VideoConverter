package com.example.videoconveter;

import android.content.Context;
import android.os.AsyncTask;
import android.os.Handler;
import android.os.Looper;
import com.yausername.youtubedl_android.YoutubeDL;
import com.yausername.youtubedl_android.YoutubeDLRequest;
import com.yausername.youtubedl_android.YoutubeDLResponse;
import java.io.File;

public class VideoDownloader {

    public interface DownloadListener {
        void onProgress(float progress, long etaInSeconds);
        void onComplete(File outputFile);
        void onError(String error);
    }

    public static void downloadVideo(Context context, String url, DownloadListener listener) {
        new DownloadTask(context, url, listener).execute();
    }

    private static class DownloadTask extends AsyncTask<Void, Void, Void> {
        private Context context;
        private String url;
        private DownloadListener listener;
        private Exception exception;
        private File outputFile;

        public DownloadTask(Context context, String url, DownloadListener listener) {
            this.context = context;
            this.url = url;
            this.listener = listener;
        }

        @Override
        protected Void doInBackground(Void... voids) {
            try {
                // Inicializar youtube-dl
                YoutubeDL.getInstance().init(context);

                // Criar diretório para downloads
                File downloadsDir = new File(
                        context.getExternalFilesDir(null),
                        "VideosWhatsApp");
                if (!downloadsDir.exists()) {
                    downloadsDir.mkdirs();
                }

                // Configurar request
                YoutubeDLRequest request = new YoutubeDLRequest(url);
                request.addOption("-f", "best[ext=mp4]");
                request.addOption("-o",
                        downloadsDir.getAbsolutePath() + "/%(title)s.%(ext)s");

                // Executar download
                YoutubeDLResponse response = YoutubeDL.getInstance().execute(
                        request,
                        new com.yausername.youtubedl_android.DownloadProgressCallback() {
                            @Override
                            public void onProgressUpdate(float progress, long etaInSeconds) {
                                new Handler(Looper.getMainLooper()).post(new Runnable() {
                                    @Override
                                    public void run() {
                                        listener.onProgress(progress, etaInSeconds);
                                    }
                                });
                            }
                        });

                outputFile = new File(response.getOut());

            } catch (Exception e) {
                exception = e;
            }
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            if (exception != null) {
                listener.onError(exception.getMessage());
            } else if (outputFile != null) {
                listener.onComplete(outputFile);
            }
        }
    }
}