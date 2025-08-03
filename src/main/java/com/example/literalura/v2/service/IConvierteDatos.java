package com.example.literalura.v2.service;

public interface IConvierteDatos {
    <T> T obtenerDatos(String json, Class<T> clase);
}