package com.uca.gui;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.uca.entity.Arret;

import freemarker.template.TemplateException;

public class ArretGUI {
    
    public static String list(List<Arret> arrets, int rang, int noligne) throws IOException, TemplateException {
        Map<String, Object> input = new HashMap<>();
        input.put("title", "Arrêts");
        input.put("arrets", arrets);
        input.put("rang", rang);
        input.put("noligne", noligne);
        
        return AbstractGUI.callTemplate("arret.ftl", input);
    }

    // retourne la page du formulaire pour ajouter un arret
    public static String add(int noligne, int rang) throws IOException, TemplateException {
        Map<String, Object> input = new HashMap<>();
        input.put("title", "Ajouter un arret");
        input.put("noligne", noligne);
        input.put("rang", rang); 

        return AbstractGUI.callTemplate("arret-add.ftl", input);
    }
}
