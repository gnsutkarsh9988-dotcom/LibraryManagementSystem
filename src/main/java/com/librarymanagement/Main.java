package com.librarymanagement;

import javax.swing.SwingUtilities;
public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            LibraryManagementUI app = new LibraryManagementUI();
            app.setVisible(true);
        });
    }
}  