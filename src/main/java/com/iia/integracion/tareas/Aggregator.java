package com.iia.integracion.tareas;

import com.iia.integracion.model.ComandasSingleton;
import com.iia.integracion.model.mensaje.Mensaje;
import com.iia.integracion.model.mensaje.MensajeFragmento;
import com.iia.integracion.model.slot.Slot;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.w3c.dom.Document;
import org.w3c.dom.Node;

/**
 * 
 * @author Quique
 */
public class Aggregator extends Tarea{
    
    private Map<UUID, List<MensajeFragmento>> mapaFragmentos; //asocia los fragmentps al mensaje original
    private ComandasSingleton comandasSingleton = ComandasSingleton.obtener();

    public Aggregator(List<Slot> entradas, List<Slot> salidas, String xpath) {
        super(entradas, salidas, xpath);
        
        this.mapaFragmentos = new HashMap<>();
    }    

    @Override
    public void ejecuta() {
        
        //Todos los mensajes que llegan al agrregator son fragmentados ???       
        Mensaje msg = entradas.getFirst().leerSlot();
        
        if(msg instanceof MensajeFragmento fragmento){
            UUID idMsg = fragmento.getId();                      
            
            // Almacenar el fragmento
            List<MensajeFragmento> listaFrag = mapaFragmentos.computeIfAbsent(idMsg, k -> new ArrayList<>());
            listaFrag.add(fragmento);
            
            if(listaFrag.size() == comandasSingleton.getNumFragmentos(idMsg)){
                
                Document infoCompleta = unirFragmentos(listaFrag, this.xpathExpression, idMsg);
                
                Mensaje msgFinal = new Mensaje(infoCompleta, idMsg);
                
                salidas.getFirst().escribirSlot(msgFinal);
                
                mapaFragmentos.remove(idMsg);
                comandasSingleton.deleteMensaje(idMsg);
                
            }
            
        } else{ // si es un mensaje completo no hace nada
            
            
          comandasSingleton.deleteMensaje(msg.getId());
        }                                                                                                                   
    }
    
    /**
     * Crea un nuevo documento XML con los fragmentos de la lista.
     * @param fragmentos Lista de fragmentos
     * @param xpath Nombre del elemento raíz del nuevo documento.
     * @return El Documento XML completo
     */    
    private Document unirFragmentos(List<MensajeFragmento> fragmentos, String raíz, UUID id){
        
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            
            Document nuevoDoc = builder.newDocument();
            Node raiz = nuevoDoc.createElement(raíz);
            nuevoDoc.appendChild(raiz);  
                        
            Node orderId = nuevoDoc.createElement("order_id");
            orderId.setTextContent(id.toString());
            raiz.appendChild(orderId);
            
            Node drinks = nuevoDoc.createElement("drinks");
            raiz.appendChild(drinks);                                            
            
            for(MensajeFragmento fragmento: fragmentos){
                Node raizFrag = fragmento.getCuerpo().getDocumentElement();
                Node nodoimport = nuevoDoc.importNode(raizFrag, true);
                drinks.appendChild(nodoimport);
            }
            
            return nuevoDoc;
            
        } catch (ParserConfigurationException ex) {
            Logger.getLogger(Aggregator.class.getName()).log(Level.SEVERE, null, ex);
            return null;
        }
    }
}
