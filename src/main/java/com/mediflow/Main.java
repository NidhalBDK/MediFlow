package com.mediflow;

import com.mediflow.client.app.MediFlowApp;
import javafx.application.Application;

/** Point d'entree de MediFlow Healthcare Platform. */
public class Main {

    /** Lance l'application JavaFX. */
    public static void main(String[] args) {
        Application.launch(MediFlowApp.class, args);
    }
}