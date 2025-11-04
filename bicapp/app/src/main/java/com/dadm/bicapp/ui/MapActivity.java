package com.dadm.bicapp.ui;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.AsyncTask;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.dadm.bicapp.R;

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

public class MapActivity extends AppCompatActivity {

    private MapView mapView;
    private static final int REQ_PERMISSIONS = 1001;

    // Nueva URL con tus datos reales
    private static final String DATA_URL = "https://www.datos.gov.co/resource/te39-v28f.json";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Configuration.getInstance().setUserAgentValue(getPackageName());
        setContentView(R.layout.activity_map);

        mapView = findViewById(R.id.map);
        mapView.setTileSource(TileSourceFactory.MAPNIK);
        mapView.setMultiTouchControls(true);

        IMapController mapController = mapView.getController();
        mapController.setZoom(6.0); // vista general de Colombia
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

    // ✅ AsyncTask que lee el nuevo formato del JSON (array plano)
    private class LoadBICData extends AsyncTask<Void, Void, JSONArray> {
        @Override
        protected JSONArray doInBackground(Void... voids) {
            try {
                URL url = new URL(DATA_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.connect();

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder json = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    json.append(line);
                }

                // ✅ ahora la raíz es un ARRAY, no un objeto
                return new JSONArray(json.toString());

            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }

        @Override
        protected void onPostExecute(JSONArray data) {
            if (data == null) {
                Toast.makeText(MapActivity.this, "Error al cargar datos", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                for (int i = 0; i < data.length(); i++) {
                    JSONObject item = data.getJSONObject(i);

                    // Extraer valores del JSON (ajustado al formato de tu fuente)
                    double lat = item.optDouble("latitud", 0);
                    double lon = item.optDouble("longitud", 0);
                    String nombre = item.optString("nombre_del_lugar", "Sin nombre");
                    String municipio = item.optString("municipio", "Sin municipio");
                    String departamento = item.optString("departamento", "");
                    String direccion = item.optString("direcci_n_f_sica", "");

                    // Validar coordenadas
                    if (lat == 0 || lon == 0) continue;

                    Marker marker = new Marker(mapView);
                    marker.setPosition(new GeoPoint(lat, lon));
                    marker.setTitle(nombre);
                    marker.setSubDescription(
                            municipio + ", " + departamento + "\n" +
                                    (direccion.isEmpty() ? "" : "📍 " + direccion)
                    );
                    marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
                    mapView.getOverlays().add(marker);
                }

                mapView.invalidate();
                Toast.makeText(MapActivity.this, "Se cargaron " + data.length() + " puntos", Toast.LENGTH_SHORT).show();

            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(MapActivity.this, "Error al procesar datos JSON", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
