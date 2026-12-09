package br.com.makecard;

import android.annotation.SuppressLint;
import android.content.Context;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.Priority;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.RequestOptions;

import java.lang.String;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;

public class contaAdapter extends ArrayAdapter<conta> {
    private final Context context;
    private final ArrayList<conta> elementos;

    public contaAdapter(Context context, ArrayList<conta> elementos){
        super(context, R.layout.linha,elementos);
        this.context = context;
        this.elementos = elementos;

    }
    //vinculando os elementos visuais aos atributos da classe
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        String razaosocial_dado;
        double valor_dado;
        String razaosocial_exibir;
        String data_exibir;
        String uri_cupon;
        String hora_exibir;
        String parcela_exibir;

        LayoutInflater inflater = (LayoutInflater) context
                .getSystemService(Context.LAYOUT_INFLATER_SERVICE);

        assert inflater != null;
        @SuppressLint("RecyclerItemViewHolder") View rowview = inflater.inflate(R.layout.linha, parent, false);

        //ProgressBar progressBar = rowview.findViewById(R.id.progressBar);
        TextView razaosocial = rowview.findViewById(R.id.textViewConvenio);
        TextView valor = rowview.findViewById(R.id.textViewValor);
        TextView data = rowview.findViewById(R.id.textViewData);
        TextView hora = rowview.findViewById(R.id.textViewHora);
        TextView parcela = rowview.findViewById(R.id.textViewParcela);
        ImageView imgCupom = rowview.findViewById(R.id.iconeVerCupom);


        razaosocial_dado = elementos.get(position).getRazaoSocial();
        valor_dado = Double.parseDouble(elementos.get(position).getValor());
        data_exibir = elementos.get(position).getDia();
        hora_exibir = elementos.get(position).getHora();
        parcela_exibir = elementos.get(position).getParcela();
        uri_cupon = elementos.get(position).getUri_cupom();

        if(razaosocial_dado.length() > 40 ) {
            razaosocial_exibir = razaosocial_dado.substring(0, 40);
        }else{
            razaosocial_exibir = razaosocial_dado;
        }

        //NumberFormat value = NumberFormat.getInstance(new Locale("pt", "BR"));
        NumberFormat currency = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"));
        String valor_exibir = currency.format(valor_dado);
        String valor_exibir2 = valor_exibir.replace("R$","");

        // atribui os valores aos controles
        razaosocial.setText(razaosocial_exibir);
        valor.setText(valor_exibir2);
        String []data_exibir_correto = data_exibir.split("-");
        String data_formatada = data_exibir_correto[2] + "/" + data_exibir_correto[1] + "/" + data_exibir_correto[0];
        data.setText(data_formatada);
        String hora_formatada = hora_exibir.substring(0,5);
        hora.setText(hora_formatada);
        parcela.setText(parcela_exibir);
        RequestOptions options = new RequestOptions()
                .centerCrop()
                .placeholder(R.drawable.progress_animation)
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .priority(Priority.HIGH)
                .dontTransform();

        if (!uri_cupon.equals("")){
            Glide.with(getContext()).load(uri_cupon).apply(options).override(90,120).into(imgCupom);
        }
        return rowview;
    }
}
