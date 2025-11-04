package com.iia.integracion.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 *
 * @author tinog
 */
public final class ComandasSingleton {

    /**
     * UUID: id del mensaje original 
     */
    private final static ComandasSingleton comandasSingleton = new ComandasSingleton();
    private static Map<UUID, List<UUID>> comandas = new HashMap<UUID, List<UUID>>();
    
    public static ComandasSingleton obtener(){
        return comandasSingleton;
    }

    //***
    public static Map<UUID, List<UUID>> getInstancia() {
        return comandas;
    }

    /**
     * Este método sirve para añadir un nuevo mensaje original al Map
     *
     * @param id id del mensaje original
     * @return devolvemos si se ha añadido de forma correcta o no al Map
     */
    public static boolean addMensaje(UUID id) {
        List<UUID> listaVacia = new ArrayList<>();
        return comandas.putIfAbsent(id, listaVacia) == null;
    }

    public static boolean addMensajeFragmento(UUID id, UUID idFragmento) {
        return comandas.get(id).add(idFragmento);
    }
    
    /**
     * 
     * @param id del mensaje original
     * @return devuelve el número de fragmentos del mensaje original
     */
    public static int getNumFragmentos(UUID id){
        return comandas.get(id).size();
    }
    
    /**
     * Una vez se escribe el mensaje en el camarero se borra del sistema ??
     * @param id del mensaje original    
     */
    public static void deleteMensaje(UUID id){
        comandas.remove(id);
    }
}
