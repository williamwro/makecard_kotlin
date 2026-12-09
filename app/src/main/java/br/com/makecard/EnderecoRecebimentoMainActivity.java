package br.com.makecard;

import androidx.fragment.app.Fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

public class EnderecoRecebimentoMainActivity extends Fragment {
    public EnderecoRecebimentoMainActivity(){
        // Este é um construtor publico vazio requerido pelo sistema
    }
    @Override
    public View onCreateView(LayoutInflater inflater, final ViewGroup container,
                             Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.activity_endereco_recebimento_main, container, false);
        return v;
    }
}
