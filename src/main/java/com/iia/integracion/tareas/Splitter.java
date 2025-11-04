package com.iia.integracion.tareas;

import com.iia.integracion.model.ComandasSingleton;
import com.iia.integracion.model.mensaje.Mensaje;
import com.iia.integracion.model.mensaje.MensajeFragmento;
import com.iia.integracion.model.slot.Slot;
import java.io.StringWriter;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/**
 *
 * @author tinog
 */
public class Splitter extends Tarea {
    
    private ComandasSingleton comandasSingleton = ComandasSingleton.obtener();

    public Splitter(List<Slot> entradas, List<Slot> salidas, String xPathEspression) {
        super(entradas, salidas, xPathEspression);        
    }

    @Override
    public void ejecuta() {
        try {
            Mensaje msg = entradas.getFirst().leerSlot();
            Document doc = msg.getCuerpo();
            
            //Añadir mensaje
            comandasSingleton.addMensaje(msg.getId());

            XPathFactory xPathFactory = XPathFactory.newInstance();
            XPath xpath = xPathFactory.newXPath();
            NodeList nodes = (NodeList) xpath.evaluate(xpathExpression, doc, XPathConstants.NODESET);

            for (int i = 0; i < nodes.getLength(); i++) {
                Node node = nodes.item(i);
                
                //Cambio para que todos los fragmentos mantengan el mismo id del mensaje original
                MensajeFragmento fragmento = new MensajeFragmento(msg, crearDocumentoDesdeNodo(node));   
                
                //Asociar el mensaje orginal con sus fragmentos
                comandasSingleton.addMensajeFragmento(msg.getId(), fragmento.getIdFragment());
                
                System.out.println(fragmento.toString());
                salidas.getFirst().escribirSlot(fragmento);
            }
        } catch (XPathExpressionException ex) {
            Logger.getLogger(Splitter.class.getName()).log(Level.SEVERE, null, ex);
        } catch (Exception ex) {
            Logger.getLogger(Splitter.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    private Document crearDocumentoDesdeNodo(Node node) throws Exception {
        Document nuevoDoc = javax.xml.parsers.DocumentBuilderFactory
                .newInstance()
                .newDocumentBuilder()
                .newDocument();

        Node importado = nuevoDoc.importNode(node, true);
        nuevoDoc.appendChild(importado);

        return nuevoDoc;
    }
}