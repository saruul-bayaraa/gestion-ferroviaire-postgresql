package com.uca.gui;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.uca.entity.Ligne;

import freemarker.template.TemplateException;

public class LigneGUI {
    public static String list(List<Ligne> lignes) throws IOException, TemplateException {
        Map<String, Object> input = new HashMap<>();
        input.put("title", "Lignes");
        input.put("lignes", lignes);
        
        return AbstractGUI.callTemplate("ligne.ftl", input);
    }

    // retourne la page du formulaire pour ajouter un train
    public static String add() throws IOException, TemplateException {
        Map<String, Object> input = new HashMap<>();
        input.put("title", "Ajouter une ligne");

        return AbstractGUI.callTemplate("ligne-add.ftl", input);
    }

}
