package com.api.gestionInventario.model.Enums;

public enum NivelStock {
    SIN_STOCK, // cuando stock_actual = 0
    BAJO, //cuando stockActual <= stockMinimo
    NORMAL, // cuando stockActual > stockMinimo
    ALTO // cuando stockActual > stockMinimo*2
}
