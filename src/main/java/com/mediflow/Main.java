package com.mediflow;

import com.mediflow.client.cli.MediFlowCLI;

/** Point d'entrée de MediFlow. */
public class Main {

    /** Lance l'application. */
    public static void main(String[] args) {
        MediFlowCLI cli = new MediFlowCLI();
        cli.start();
    }
}