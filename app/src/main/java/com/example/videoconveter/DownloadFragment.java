package com.example.videoconveter;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.PermissionToken;
import com.karumi.dexter.listener.PermissionDeniedResponse;
import com.karumi.dexter.listener.PermissionGrantedResponse;
import com.karumi.dexter.listener.PermissionRequest;
import com.karumi.dexter.listener.single.PermissionListener;
import java.io.File;

public class DownloadFragment extends Fragment {

    private EditText editUrl;
    private Button btnDownload, btnPaste, btnShare;
    private ProgressBar progressBar;
    private TextView txtStatus;

    private File downloadedFile;

    public DownloadFragment() {
        // Construtor vazio necessário
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_download, container, false);

        // Inicializar views
        editUrl = view.findViewById(R.id.editUrl);
        btnDownload = view.findViewById(R.id.btnDownload);
        btnPaste = view.findViewById(R.id.btnPaste);
        btnShare = view.findViewById(R.id.btnShare);
        progressBar = view.findViewById(R.id.progressBar);
        txtStatus = view.findViewById(R.id.txtStatus);

        // Configurar listeners
        btnDownload.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String url = editUrl.getText().toString().trim();
                if (!url.isEmpty()) {
                    downloadVideo(url);
                } else {
                    editUrl.setError("Insira uma URL válida");
                }
            }
        });

        btnPaste.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pasteFromClipboard();
            }
        });

        btnShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareVideo();
            }
        });

        return view;
    }

    private void pasteFromClipboard() {
        ClipboardManager clipboard = (ClipboardManager) requireContext()
                .getSystemService(Context.CLIPBOARD_SERVICE);

        if (clipboard.hasPrimaryClip()) {
            ClipData clipData = clipboard.getPrimaryClip();
            if (clipData != null && clipData.getItemCount() > 0) {
                String pasteData = clipData.getItemAt(0).getText().toString();
                editUrl.setText(pasteData);
            }
        }
    }

    private void downloadVideo(String url) {
        checkPermissions(new PermissionCallback() {
            @Override
            public void onGranted() {
                startDownload(url);
            }

            @Override
            public void onDenied() {
                Toast.makeText(requireContext(),
                        "Permissão negada. Não é possível baixar vídeos.",
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private void checkPermissions(PermissionCallback callback) {
        Dexter.withContext(requireContext())
                .withPermission(android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
                .withListener(new PermissionListener() {
                    @Override
                    public void onPermissionGranted(PermissionGrantedResponse response) {
                        callback.onGranted();
                    }

                    @Override
                    public void onPermissionDenied(PermissionDeniedResponse response) {
                        callback.onDenied();
                    }

                    @Override
                    public void onPermissionRationaleShouldBeShown(
                            PermissionRequest permission,
                            PermissionToken token) {
                        token.continuePermissionRequest();
                    }
                }).check();
    }

    private void startDownload(String url) {
        // Mostrar progresso
        progressBar.setVisibility(View.VISIBLE);
        btnDownload.setEnabled(false);
        txtStatus.setText("Iniciando download...");

        // TODO: Implementar lógica de download com youtube-dl
        // Por enquanto, simular download
        simulateDownload(url);
    }

    private void simulateDownload(String url) {
        // Esta é uma simulação - você precisa implementar o download real
        new android.os.Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                requireActivity().runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        progressBar.setVisibility(View.GONE);
                        btnDownload.setEnabled(true);

                        // Simular arquivo baixado
                        File downloadsDir = Environment.getExternalStoragePublicDirectory(
                                Environment.DIRECTORY_DOWNLOADS);
                        downloadedFile = new File(downloadsDir, "video_simulado.mp4");

                        txtStatus.setText("Download completo!");
                        btnShare.setVisibility(View.VISIBLE);
                        Toast.makeText(requireContext(),
                                "Pronto para compartilhar!",
                                Toast.LENGTH_SHORT).show();
                    }
                });
            }
        }, 3000);
    }

    private void shareVideo() {
        if (downloadedFile != null && downloadedFile.exists()) {
            try {
                Uri uri = FileProvider.getUriForFile(
                        requireContext(),
                        requireContext().getPackageName() + ".provider",
                        downloadedFile);

                Intent shareIntent = new Intent(Intent.ACTION_SEND);
                shareIntent.setType("video/*");
                shareIntent.putExtra(Intent.EXTRA_STREAM, uri);
                shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

                // Tentar abrir diretamente no WhatsApp
                shareIntent.setPackage("com.whatsapp");

                startActivity(Intent.createChooser(shareIntent, "Compartilhar vídeo"));

            } catch (Exception e) {
                Toast.makeText(requireContext(),
                        "Erro ao compartilhar: " + e.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        } else {
            Toast.makeText(requireContext(),
                    "Arquivo não encontrado",
                    Toast.LENGTH_SHORT).show();
        }
    }

    interface PermissionCallback {
        void onGranted();
        void onDenied();
    }
}