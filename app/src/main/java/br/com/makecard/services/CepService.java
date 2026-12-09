package br.com.makecard.services;

import br.com.makecard.viacep.ViaCEP;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;

public interface CepService {
    @GET("{id}/json")
    Call<ViaCEP> select(@Path("id") int id);
}
