package com.mycompany.texteditor;

import java.awt.BorderLayout;
import java.awt.Color;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class TextEditorMatisse extends JFrame {
    private Path currentFile;
    private String savedText = "";

    public TextEditorMatisse() {
        initComponents();
        txtArea.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent event) { updateState(); }
            @Override public void removeUpdate(DocumentEvent event) { updateState(); }
            @Override public void changedUpdate(DocumentEvent event) { updateState(); }
        });
        updateState();
        setLocationRelativeTo(null);
    }

    private void initComponents() { //GEN-BEGIN:initComponents
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setTitle("Text Editor");
        getContentPane().setLayout(new BorderLayout());
        txtArea = new JTextArea(24, 64);
        txtArea.setLineWrap(true);
        txtArea.setWrapStyleWord(true);
        scrollPane = new JScrollPane(txtArea);
        getContentPane().add(scrollPane, BorderLayout.CENTER);
        fileMenu = new JMenu("File");
        menuNew = new JMenuItem("New");
        menuNew.addActionListener(this::menuNewActionPerformed);
        fileMenu.add(menuNew);
        menuOpen = new JMenuItem("Open…");
        menuOpen.addActionListener(this::menuOpenActionPerformed);
        fileMenu.add(menuOpen);
        menuSave = new JMenuItem("Save");
        menuSave.addActionListener(this::menuSaveActionPerformed);
        fileMenu.add(menuSave);
        menuBar = new JMenuBar();
        menuBar.add(fileMenu);
        setJMenuBar(menuBar);
        pack();
    } //GEN-END:initComponents

    private void menuNewActionPerformed(java.awt.event.ActionEvent event) {
        newFile();
    }

    private void menuOpenActionPerformed(java.awt.event.ActionEvent event) {
        openFile();
    }

    private void menuSaveActionPerformed(java.awt.event.ActionEvent event) {
        saveFile(false);
    }

    private void newFile() {
        currentFile = null;
        savedText = "";
        txtArea.setText("");
        updateState();
    }

    private JFileChooser createChooser() {
        JFileChooser chooser = new JFileChooser();
        return chooser;
    }

    private void openFile() {
        JFileChooser chooser = createChooser();
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        Path file = chooser.getSelectedFile().toPath();
        StringBuilder content = new StringBuilder();
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            char[] buffer = new char[4096];
            int count;
            while ((count = reader.read(buffer)) != -1) content.append(buffer, 0, count);
        } catch (IOException ex) {
            showError(ex);
            return;
        }
        currentFile = file;
        savedText = content.toString();
        txtArea.setText(savedText);
        txtArea.setCaretPosition(0);
        updateState();
    }

    private boolean saveFile(boolean choosePath) {
        Path target = null;
        if (target == null) {
            JFileChooser chooser = createChooser();
            if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return false;
            target = chooser.getSelectedFile().toPath();
        }
        String text = txtArea.getText();
        try {
            Files.writeString(target, text, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            showError(ex);
            return false;
        }
        currentFile = target;
        savedText = text;
        updateState();
        return true;
    }

    private void showError(IOException ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "File error", JOptionPane.ERROR_MESSAGE);
    }

    private void updateState() {
        String text = txtArea.getText();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TextEditorMatisse().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private JTextArea txtArea;
    private JScrollPane scrollPane;
    private JMenuBar menuBar;
    private JMenuItem menuNew;
    private JMenuItem menuOpen;
    private JMenuItem menuSave;
    private JMenu fileMenu;
    // End of variables declaration//GEN-END:variables
}
