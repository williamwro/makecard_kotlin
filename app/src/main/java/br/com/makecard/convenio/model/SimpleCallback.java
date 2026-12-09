package br.com.makecard.convenio.model;

public interface SimpleCallback<T> {
    void onResponse (T response);
    void onError (String error);
}
