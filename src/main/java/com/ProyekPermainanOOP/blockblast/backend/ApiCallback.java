package com.ProyekPermainanOOP.blockblast.backend;

public interface ApiCallback<T> {
    void onSuccess(T result);
    void onFailure(String message);
}
