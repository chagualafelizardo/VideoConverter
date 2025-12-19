package com.example.videoconveter;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.fragment.app.Fragment;
import java.io.File;

public class ConverterFragment extends Fragment {

    private Button btnSelectVideo, btnConvert;
    private ProgressBar progressBar;
    private TextView txtStatus, txtFileName;
    private File selectedFile;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_converter, container, false);

        btnSelectVideo = view.findViewById(R.id.btnSelectVideo);
        btnConvert = view.findViewById(R.id.btnConvert);
        progressBar = view.findViewById(R.id.progressBar);
        txtStatus = view.findViewById(R.id.txtStatus);
        txtFileName = view.findViewById(R.id.txtFileName);

        btnSelectVideo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // TODO: Abrir seletor de arquivos
                selectVideoFile();
            }
        });

        btnConvert.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (selectedFile != null) {
                    convertVideo();
                }
            }
        });

        return view;
    }

    private void selectVideoFile() {
        // Implementar seletor de arquivos
        // Por enquanto, apenas simular
        txtFileName.setText("video_exemplo.mp4");
        selectedFile = new File("/sdcard/Download/video_exemplo.mp4");
    }

    private void convertVideo() {
        progressBar.setVisibility(View.VISIBLE);
        btnConvert.setEnabled(false);
        txtStatus.setText("Convertendo vídeo...");

        VideoCompressor.compressForWhatsApp(selectedFile,
                new VideoCompressor.CompressListener() {
                    @Override
                    public void onSuccess(File compressedFile) {
                        requireActivity().runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                progressBar.setVisibility(View.GONE);
                                btnConvert.setEnabled(true);
                                txtStatus.setText("Conversão completa!");

                                // Aqui você pode adicionar opção para compartilhar
                            }
                        });
                    }

                    @Override
                    public void onError(String error) {
                        requireActivity().runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                progressBar.setVisibility(View.GONE);
                                btnConvert.setEnabled(true);
                                txtStatus.setText("Erro: " + error);
                            }
                        });
                    }

                    @Override
                    public void onProgress(float progress) {
                        // Atualizar progresso se necessário
                    }
                });
    }
}