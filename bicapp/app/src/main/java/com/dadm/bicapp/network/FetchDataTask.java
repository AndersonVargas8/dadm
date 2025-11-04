package com.dadm.bicapp.network;

import android.content.Context;
import android.os.AsyncTask;
import android.widget.Toast;

import com.dadm.bicapp.model.Bien;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class FetchDataTask extends AsyncTask<String, Void, List<Bien>> {

    public interface OnDataLoadedListener {
        void onDataLoaded(List<Bien> bienes);
    }

    private Context context;
    private OnDataLoadedListener listener;

    public FetchDataTask(Context context, OnDataLoadedListener listener) {
        this.context = context;
        this.listener = listener;
    }

    @Override
    protected List<Bien> doInBackground(String... urls) {
        List<Bien> lista = new ArrayList<>();
        HttpURLConnection conn = null;
        BufferedReader reader = null;

        try {
            URL url = new URL(urls[0]);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.connect();

            if (conn.getResponseCode() != 200) {
                return lista;
            }

            reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder result = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                result.append(line);
            }

            JSONArray jsonArray = new JSONArray(result.toString());
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject obj = jsonArray.getJSONObject(i);

                String tipoLugar = obj.optString("tipo_lugar");
                String departamento = obj.optString("departamento");
                String municipio = obj.optString("municipio");
                String nombreLugar = obj.optString("nombre_del_lugar");
                String descripcion = obj.optString("descripci_n");
                String direccion = obj.optString("direcci_n_f_sica");
                double lat = obj.optDouble("latitud", 0);
                double lon = obj.optDouble("longitud", 0);
                String fuente = obj.optString("fuente");

                if (lat != 0 && lon != 0) {
                    lista.add(new Bien(tipoLugar, departamento, municipio,
                            nombreLugar, descripcion, direccion, lat, lon, fuente));
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try { if (reader != null) reader.close(); } catch (Exception ignored) {}
            if (conn != null) conn.disconnect();
        }

        return lista;
    }

    @Override
    protected void onPostExecute(List<Bien> bienes) {
        if (bienes.isEmpty()) {
            Toast.makeText(context, "No se cargaron datos o hubo un error", Toast.LENGTH_SHORT).show();
        } else {
            listener.onDataLoaded(bienes);
        }
    }
}
