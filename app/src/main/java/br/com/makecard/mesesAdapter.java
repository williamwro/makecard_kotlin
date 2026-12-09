package br.com.makecard;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.NetworkError;
import com.android.volley.NoConnectionError;
import com.android.volley.ParseError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.ServerError;
import com.android.volley.TimeoutError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONArray;
import org.json.JSONException;


import java.util.ArrayList;
import java.lang.String;
import java.util.List;
import java.util.Objects;


public class mesesAdapter extends ArrayAdapter<meses_db> {
    private final Context context;
    private final List<meses_db> elementos;
    private String Mes_Corrente = "";
    RequestQueue requestQueue;

    public mesesAdapter(Context context, ArrayList<meses_db> elementos){
        super(context, R.layout.linha_spinner,elementos);
        this.context = context;
        this.elementos = elementos;
        caputra_mescorrente();
    }
    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        String abreviacao_dado;
        String periodo_dado;

        LayoutInflater inflater = (LayoutInflater)context
                .getSystemService(Context.LAYOUT_INFLATER_SERVICE);

        assert inflater != null;
        @SuppressLint("RecyclerItemViewHolder") View rowview = inflater.inflate(R.layout.linha_spinner, parent, false);

        TextView abreviacao = rowview.findViewById(R.id.textViewMes);
        TextView periodo = rowview.findViewById(R.id.textViewPeriodo);

        abreviacao_dado = elementos.get(position).getABREVIACAO();
        periodo_dado = elementos.get(position).getPERIODO();

        abreviacao.setText(abreviacao_dado);
        periodo.setText(periodo_dado);

        return rowview;
    }

    @Override
    public View getDropDownView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        String abreviacao_dado;
        String periodo_dado;

        LayoutInflater inflater = (LayoutInflater)context
                .getSystemService(Context.LAYOUT_INFLATER_SERVICE);

        View rowview = Objects.requireNonNull(inflater).inflate(R.layout.linha_spinner, parent, false);

        TextView abreviacao = rowview.findViewById(R.id.textViewMes);
        TextView periodo = rowview.findViewById(R.id.textViewPeriodo);

        abreviacao_dado = elementos.get(position).getABREVIACAO();
        periodo_dado = elementos.get(position).getPERIODO();

        abreviacao.setText(abreviacao_dado);
        periodo.setText(periodo_dado);
        if(position%2 == 1) {
            // Set the item text color
            abreviacao.setTextColor(Color.parseColor("#FFFFFF"));
            periodo.setTextColor(Color.parseColor("#FFFFFF"));
            // Set the item background color
            abreviacao.setBackgroundColor(Color.parseColor("#37474F"));
            periodo.setBackgroundColor(Color.parseColor("#37474F"));

        }
        else {
            // Set the alternate item text color
            abreviacao.setTextColor(Color.parseColor("#FFFFFF"));
            periodo.setTextColor(Color.parseColor("#FFFFFF"));
            // Set the alternate item background color
            abreviacao.setBackgroundColor(Color.parseColor("#546E7A"));
            periodo.setBackgroundColor(Color.parseColor("#546E7A"));
        }
        if(abreviacao_dado.equals(Mes_Corrente)){
            // Set the item text color
            abreviacao.setTextColor(ContextCompat.getColor(context,R.color.md_theme_light_shadow));
            periodo.setTextColor(ContextCompat.getColor(context,R.color.md_theme_light_shadow));
            // Set the item background color
            abreviacao.setBackgroundColor(ContextCompat.getColor(context,R.color.md_theme_light_onPrimary));
            periodo.setBackgroundColor(ContextCompat.getColor(context,R.color.md_theme_light_onPrimary));
        }
        return rowview;
    }
    public void caputra_mescorrente(){
        String urlm = getContext().getResources().getString(R.string.HOST) + "meses_corrente_app.php";
        requestQueue = Volley.newRequestQueue(getContext());
        StringRequest stringRequest = new StringRequest(Request.Method.POST, urlm,
                response -> {
                    try {
                        JSONArray arr = new JSONArray(response);
                        for(int i=0;i<arr.length();i++){
                            Mes_Corrente = arr.getJSONObject(i).getString("abreviacao");
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }, volleyError -> {
            String message = null; // error message, show it in toast or dialog, whatever you want
            if (volleyError instanceof NetworkError || volleyError instanceof AuthFailureError || volleyError instanceof NoConnectionError || volleyError instanceof TimeoutError) {
                message = "Sua internet pode estar lenta ou não está conectado a Internet";
            } else if (volleyError instanceof ServerError) {
                message = "Servidor indisponivel. por favor tente dentro de alguns minutos";
            } else if (volleyError instanceof ParseError) {
                message = "Erro gerado! por favor, tente mais tarde";
            }
            Toast.makeText(getContext(), message, Toast.LENGTH_LONG).show();
        }
        );
        requestQueue.add(stringRequest);
    }
}
