package com.uca.gui;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.uca.entity.Depart;

import freemarker.template.TemplateException;

public class DepartGUI {
    
    public static String list(List<Depart> departs, int notrain) throws IOException, TemplateException {
        Map<String, Object> input = new HashMap<>();
        input.put("title", "Départs du train " + notrain);
        input.put("departs", departs);
        input.put("notrain", notrain);


        
        return AbstractGUI.callTemplate("depart.ftl", input);
    }

    // retourne la page du formulaire pour ajouter un arret
    public static String add( float heure, int notrain ) throws IOException, TemplateException {
        Map<String, Object> input = new HashMap<>();
        input.put("title", "Ajouter un arret pour le train " + notrain);
        input.put("heure", heure); 
        input.put("notrain", notrain); 

        return AbstractGUI.callTemplate("depart-add.ftl", input);
    }

}
