package com.encima;
import com.encima.app.R;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.StatFs;
import android.provider.MediaStore;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import java.util.List;
import java.util.UUID;

public class MainActivity extends Activity {
    private SharedPreferences prefs;
    private String nodeId;
    private TextView tvList, tvStorage, tvProfileCard;
    private EditText etProfileName, etPeerIp, etMsg;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            setContentView(R.layout.activity_main);
            prefs = getSharedPreferences("encima_prefs", MODE_PRIVATE);
            nodeId = prefs.getString("node_id", null);
            if (nodeId == null) {
                nodeId = UUID.randomUUID().toString().substring(0, 8);
                prefs.edit().putString("node_id", nodeId).apply();
            }
            bindViews();
            refreshProfile();
            refreshStorage();
            requestMediaPerms();
        } catch (Throwable t) {
            TextView err = new TextView(this);
            err.setText("Error al iniciar: " + t.getClass().getSimpleName() + ": " + t.getMessage());
            setContentView(err);
        }
    }

    private void requestMediaPerms() {
        try {
            if (Build.VERSION.SDK_INT >= 33) {
                requestPermissions(new String[]{
                    android.Manifest.permission.READ_MEDIA_IMAGES,
                    android.Manifest.permission.READ_MEDIA_VIDEO,
                    android.Manifest.permission.READ_MEDIA_AUDIO
                }, 101);
            } else {
                requestPermissions(new String[]{android.Manifest.permission.READ_EXTERNAL_STORAGE}, 101);
            }
        } catch (Throwable ignored) {
        }
    }

    private void bindViews() {
        final View tabHome = findViewById(R.id.tab_home);
        final View tabDownload = findViewById(R.id.tab_download);
        final View tabMe = findViewById(R.id.tab_me);
        tvList = (TextView) findViewById(R.id.tv_list);
        tvStorage = (TextView) findViewById(R.id.tv_storage);
        tvProfileCard = (TextView) findViewById(R.id.tv_profile_card);
        etProfileName = (EditText) findViewById(R.id.et_profile_name);
        etPeerIp = (EditText) findViewById(R.id.et_peer_ip);
        etMsg = (EditText) findViewById(R.id.et_msg);

        findViewById(R.id.nav_home).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                tabHome.setVisibility(View.VISIBLE);
                tabDownload.setVisibility(View.GONE);
                tabMe.setVisibility(View.GONE);
            }
        });
        findViewById(R.id.nav_download).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                tabHome.setVisibility(View.GONE);
                tabDownload.setVisibility(View.VISIBLE);
                tabMe.setVisibility(View.GONE);
                refreshStorage();
            }
        });
        findViewById(R.id.nav_me).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                tabHome.setVisibility(View.GONE);
                tabDownload.setVisibility(View.GONE);
                tabMe.setVisibility(View.VISIBLE);
                refreshProfile();
            }
        });

        findViewById(R.id.btn_photos).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                showItems("Fotos", MediaScanner.scanMedia(getContentResolver(), MediaStore.Images.Media.EXTERNAL_CONTENT_URI));
            }
        });
        findViewById(R.id.btn_videos).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                showItems("Videos", MediaScanner.scanMedia(getContentResolver(), MediaStore.Video.Media.EXTERNAL_CONTENT_URI));
            }
        });
        findViewById(R.id.btn_music).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                showItems("Música", MediaScanner.scanMedia(getContentResolver(), MediaStore.Audio.Media.EXTERNAL_CONTENT_URI));
            }
        });
        findViewById(R.id.btn_apks).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                showItems("APKs en Descargas", MediaScanner.scanApks());
            }
        });

        findViewById(R.id.btn_save_profile).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                String nm = etProfileName.getText().toString().trim();
                if (!nm.isEmpty()) {
                    prefs.edit().putString("name", nm).apply();
                    refreshProfile();
                    Toast.makeText(MainActivity.this, "Perfil guardado", Toast.LENGTH_SHORT).show();
                }
            }
        });
        findViewById(R.id.btn_create_group).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                Toast.makeText(MainActivity.this, "Grupo listo · Comparte tu IP local", Toast.LENGTH_SHORT).show();
            }
        });
        findViewById(R.id.btn_join_group).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                Toast.makeText(MainActivity.this, "Conectando a " + etPeerIp.getText().toString().trim(), Toast.LENGTH_SHORT).show();
            }
        });
        findViewById(R.id.btn_send_msg).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                String m = etMsg.getText().toString().trim();
                if (!m.isEmpty()) {
                    etMsg.setText("");
                    Toast.makeText(MainActivity.this, "En cola para relevo: " + m, Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void showItems(String title, List<String> items) {
        StringBuilder sb = new StringBuilder(title + " (" + items.size() + "):\n");
        for (String s : items) sb.append("• ").append(s).append("\n");
        tvList.setText(items.isEmpty() ? title + ": sin elementos" : sb.toString());
    }

    private void refreshProfile() {
        String nm = prefs.getString("name", "Vecino-" + nodeId.substring(0, 4));
        etProfileName.setText(nm);
        tvProfileCard.setText("Nombre: " + nm + "\nID de nodo: " + nodeId + "\nPásamelo por Encima");
    }

    private void refreshStorage() {
        StatFs st = new StatFs(Environment.getDataDirectory().getPath());
        long availGb = st.getAvailableBytes() / (1024L * 1024L * 1024L);
        long totalGb = st.getTotalBytes() / (1024L * 1024L * 1024L);
        tvStorage.setText("Memoria interna: " + availGb + " GB libres de " + totalGb + " GB");
    }
}
