package com.dadm.bicapp.ui;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.AsyncTask;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.dadm.bicapp.R;
import com.dadm.bicapp.model.Bien;
import com.dadm.bicapp.ui.adapter.BienAdapter;

import org.json.JSONArray;
import org.json.JSONObject;
import org.osmdroid.api.IMapController;
import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class MapActivity extends AppCompatActivity {

    private MapView mapView;
    private RecyclerView recycler;
    private BienAdapter adapter;
    private List<Bien> listaBienes = new ArrayList<>();

    private static final int REQ_PERMISSIONS = 1001;

    // 👉 Tu nueva URL de datos
    private static final String DATA_URL = "https://www.datos.gov.co/resource/te39-v28f.json";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Configuration.getInstance().setUserAgentValue(getPackageName());
        setContentView(R.layout.activity_map);

        mapView = findViewById(R.id.map);
        recycler = findViewById(R.id.recyclerBienes);

        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new BienAdapter(listaBienes);
        recycler.setAdapter(adapter);

        mapView.setTileSource(TileSourceFactory.MAPNIK);
        mapView.setMultiTouchControls(true);

        IMapController mapController = mapView.getController();
        mapController.setZoom(6.0);
        mapController.setCenter(new GeoPoint(4.7110, -74.0721)); // Bogotá

        requestPermissions();
    }

    private void requestPermissions() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    REQ_PERMISSIONS
            );
        } else {
            new LoadBICData().execute();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_PERMISSIONS) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                new LoadBICData().execute();
            } else {
                Toast.makeText(this, "Se necesita el permiso de ubicación.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private class LoadBICData extends AsyncTask<Void, Void, List<Bien>> {
        @Override
        protected List<Bien> doInBackground(Void... voids) {
            List<Bien> lista = new ArrayList<>();
            try {
                URL url = new URL(DATA_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.connect();

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder json = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) json.append(line);

                JSONArray array = new JSONArray(json.toString());

                for (int i = 0; i < array.length(); i++) {
                    JSONObject item = array.getJSONObject(i);

                    double lat = item.optDouble("latitud", 0);
                    double lon = item.optDouble("longitud", 0);
                    if (lat == 0 || lon == 0) continue;

                    String tipoLugar = item.optString("tipo_lugar", "");
                    String departamento = item.optString("departamento", "");
                    String municipio = item.optString("municipio", "");
                    String nombreLugar = item.optString("nombre_del_lugar", "");
                    String descripcion = item.optString("descripci_n", "");
                    String direccion = item.optString("direcci_n_f_sica", "");
                    String fuente = item.optString("fuente", "");

                    lista.add(new Bien(
                            tipoLugar, departamento, municipio,
                            nombreLugar, descripcion, direccion,
                            lat, lon, fuente
                    ));
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
            return lista;
        }

        @Override
        protected void onPostExecute(List<Bien> data) {
            if (data.isEmpty()) {
                Toast.makeText(MapActivity.this, "Error al cargar datos", Toast.LENGTH_SHORT).show();
                return;
            }

            listaBienes = data;
            adapter.setLista(data);

            for (Bien bien : data) {
                Marker marker = new Marker(mapView);
                marker.setPosition(new GeoPoint(bien.getLatitud(), bien.getLongitud()));
                marker.setTitle(bien.getNombreLugar());
                marker.setSubDescription(bien.getMunicipio() + ", " + bien.getDepartamento());
                mapView.getOverlays().add(marker);
            }
            mapView.invalidate();
        }
    }
}
