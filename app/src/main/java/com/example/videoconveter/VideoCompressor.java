package com.example.videoconveter;

import android.os.AsyncTask;
import com.arthenica.mobileffmpeg.FFmpeg;
import java.io.File;

public class VideoCompressor {

    public interface CompressListener {
        void onSuccess(File compressedFile);
        void onError(String error);
        void onProgress(float progress);
    }

    public static void compressForWhatsApp(File inputFile, CompressListener listener) {
        new CompressTask(inputFile, listener).execute();
    }

    private static class CompressTask extends AsyncTask<Void, Void, Boolean> {
        private File inputFile;
        private CompressListener listener;
        private File outputFile;
        private String errorMessage;

        public CompressTask(File inputFile, CompressListener listener) {
            this.inputFile = inputFile;
            this.listener = listener;

            // Criar nome do arquivo de saída
            String outputPath = inputFile.getParent() + "/whatsapp_" + inputFile.getName();
            this.outputFile = new File(outputPath);
        }

        @Override
        protected Boolean doInBackground(Void... voids) {
            try {
                // Comando FFmpeg para otimizar para WhatsApp
                String[] command = {
                        "-i", inputFile.getAbsolutePath(),
                        "-c:v", "libx264",
                        "-crf", "28",
                        "-preset", "fast",
                        "-c:a", "aac",
                        "-b:a", "128k",
                        "-movflags", "+faststart",
                        "-vf", "scale='min(1280,iw)':min'(720,ih)':force_original_aspect_ratio=decrease",
                        outputFile.getAbsolutePath()
                };

                int rc = FFmpeg.execute(command);
                return rc == 0;

            } catch (Exception e) {
                errorMessage = e.getMessage();
                return false;
            }
        }

        @Override
        protected void onPostExecute(Boolean success) {
            if (success && outputFile.exists()) {
                listener.onSuccess(outputFile);
            } else {
                listener.onError(errorMessage != null ? errorMessage : "Falha na compressão");
            }
        }
    }
}