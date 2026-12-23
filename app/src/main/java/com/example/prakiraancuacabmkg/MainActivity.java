package com.example.prakiraancuacabmkg;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    // Kode wilayah adm4: Kel. Kendangsari, Kec. Tenggilis Mejoyo, Kota Surabaya
    private static final String KODE_ADM4 = "35.78.24.1002";

    private TextView tvLokasi;
    private ProgressBar progressBar;
    private RecyclerView rvCuaca;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        final int paddingDasar = Math.round(16 * getResources().getDisplayMetrics().density);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(paddingDasar + systemBars.left, paddingDasar + systemBars.top,
                    paddingDasar + systemBars.right, paddingDasar + systemBars.bottom);
            return insets;
        });

        tvLokasi = findViewById(R.id.tvLokasi);
        progressBar = findViewById(R.id.progressBar);
        rvCuaca = findViewById(R.id.rvCuaca);
        rvCuaca.setLayoutManager(new LinearLayoutManager(this));

        ambilDataCuaca(KODE_ADM4);
    }

    private void ambilDataCuaca(String kodeAdm4) {
        progressBar.setVisibility(View.VISIBLE);

        RetrofitClient.getService().getPrakiraanCuaca(kodeAdm4)
                .enqueue(new Callback<WeatherResponse>() {
                    @Override
                    public void onResponse(Call<WeatherResponse> call, Response<WeatherResponse> response) {
                        progressBar.setVisibility(View.GONE);

                        if (response.isSuccessful() && response.body() != null) {
                            WeatherResponse data = response.body();

                            WeatherResponse.Lokasi lok = data.getLokasi();
                            if (lok != null) {
                                tvLokasi.setText(lok.getDesa() + ", " + lok.getKecamatan()
                                        + "\n" + lok.getKotkab());
                            }

                            // Ratakan (flatten) list cuaca harian menjadi satu list
                            List<WeatherResponse.Cuaca> semuaJadwal = new ArrayList<>();
                            if (data.getData() != null && !data.getData().isEmpty()
                                    && data.getData().get(0).getCuaca() != null) {
                                for (List<WeatherResponse.Cuaca> hari : data.getData().get(0).getCuaca()) {
                                    if (hari != null) {
                                        semuaJadwal.addAll(hari);
                                    }
                                }
                            }
                            rvCuaca.setAdapter(new CuacaAdapter(semuaJadwal));
                        } else {
                            Toast.makeText(MainActivity.this,
                                    "Gagal memuat data: " + response.code(),
                                    Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<WeatherResponse> call, Throwable t) {
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(MainActivity.this,
                                "Error koneksi: " + t.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }
}
