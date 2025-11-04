/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit4TestClass.java to edit this template
 */
package com.iia.integracion.tareas;

import com.iia.integracion.model.ComandasSingleton;
import com.iia.integracion.model.mensaje.Mensaje;
import com.iia.integracion.model.mensaje.MensajeFragmento;
import com.iia.integracion.model.slot.Slot;
import java.io.IOException;
import java.io.StringReader;
import java.util.List;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import static org.junit.Assert.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

/**
 *
 * @author Enrique
 */
public class AggregatorTest {
    
    private Slot entrada;
    private Slot salida;
    private Aggregator aggregator;
    private ComandasSingleton comandas;
    
    private static final String fragmento1 = "<drink><name>cafe</name><type>hot</type></drink>";
    private static final String fragmento2 = "<drink><name>coca-cola</name><type>cold</type></drink>";
    private static final String fragmento3 = "<drink><name>chocolate</name><type>hot</type></drink>";
    private static final String fragmento4 = "<drink><name>agua</name><type>cold</type></drink>";
    
    private static final String raiz = "drinks";       
    
    @BeforeEach
    public void setUp() {
        entrada = new Slot();
        salida = new Slot();
        
        aggregator = new Aggregator(List.of(entrada), List.of(salida), raiz);
        comandas = ComandasSingleton.obtener();
        
        comandas.getInstancia().clear(); //??
    }
      
    @Test
    public void testAggregator() {
        
        //Crear mensajes y fragmentos      
        Mensaje msgOriginal = new Mensaje(null); //sin cuerpo solo para id
        Mensaje msgOriginal2 = new Mensaje(null); //sin cuerpo solo para id     
        
        MensajeFragmento msgFrag1 = new MensajeFragmento(msgOriginal, crearDocumentoDesdeString(fragmento1));
        MensajeFragmento msgFrag2 = new MensajeFragmento(msgOriginal, crearDocumentoDesdeString(fragmento2));        
        
        MensajeFragmento msgFrag3 = new MensajeFragmento(msgOriginal2, crearDocumentoDesdeString(fragmento3));
        MensajeFragmento msgFrag4 = new MensajeFragmento(msgOriginal2, crearDocumentoDesdeString(fragmento4));        
        
        //Registrar en map      
        comandas.addMensaje(msgOriginal.getId());
        comandas.addMensajeFragmento(msgOriginal.getId(), msgFrag1.getIdFragment());
        comandas.addMensajeFragmento(msgOriginal.getId(), msgFrag2.getIdFragment());
        
        comandas.addMensaje(msgOriginal2.getId());
        comandas.addMensajeFragmento(msgOriginal2.getId(), msgFrag3.getIdFragment());
        comandas.addMensajeFragmento(msgOriginal2.getId(), msgFrag4.getIdFragment());
        
        
        //Enviar Fragmentos
        entrada.escribirSlot(msgFrag1);
        aggregator.ejecuta();                            
        entrada.escribirSlot(msgFrag3);
        aggregator.ejecuta();
        entrada.escribirSlot(msgFrag2);
        aggregator.ejecuta();  
        
        //Comprobaciones
        assertEquals(1, salida.numMensajes());
        
        Mensaje msgFinal = salida.leerSlot();
        assertNotNull("El mensaje final no debe ser nulo.", msgFinal);
        
        System.out.println("\n--- Mensaje Final ---");
        System.out.println(msgFinal.toString());
        System.out.println("------------------------------\n");  
        
        
    }
    
    private Document crearDocumentoDesdeString(String xmlString) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            InputSource is = new InputSource(new StringReader(xmlString));
            return (Document) builder.parse(is);
        } catch (ParserConfigurationException | SAXException | IOException e) {
            throw new RuntimeException("Error al parsear XML de prueba", e);
        }
    }
    
}
