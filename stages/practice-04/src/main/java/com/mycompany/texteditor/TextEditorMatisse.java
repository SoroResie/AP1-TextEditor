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
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        setTitle("Text Editor");
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent event) {
                formWindowClosing(event);
            }
        });
        getContentPane().setLayout(new BorderLayout());
        txtArea = new JTextArea(24, 64);
        txtArea.setLineWrap(true);
        txtArea.setWrapStyleWord(true);
        scrollPane = new JScrollPane(txtArea);
        getContentPane().add(scrollPane, BorderLayout.CENTER);
        fileMenu = new JMenu("File");
        menuNew = new JMenuItem("New");
        menuNew.setAccelerator(KeyStroke.getKeyStroke("ctrl N"));
        menuNew.addActionListener(this::menuNewActionPerformed);
        fileMenu.add(menuNew);
        menuOpen = new JMenuItem("Open…");
        menuOpen.setAccelerator(KeyStroke.getKeyStroke("ctrl O"));
        menuOpen.addActionListener(this::menuOpenActionPerformed);
        fileMenu.add(menuOpen);
        menuSave = new JMenuItem("Save");
        menuSave.setAccelerator(KeyStroke.getKeyStroke("ctrl S"));
        menuSave.addActionListener(this::menuSaveActionPerformed);
        fileMenu.add(menuSave);
        menuSaveAs = new JMenuItem("Save As…");
        menuSaveAs.setAccelerator(KeyStroke.getKeyStroke("ctrl shift S"));
        menuSaveAs.addActionListener(this::menuSaveAsActionPerformed);
        fileMenu.add(menuSaveAs);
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

    private void menuSaveAsActionPerformed(java.awt.event.ActionEvent event) {
        saveFile(true);
    }

    private boolean confirmReplacement() {
        if (txtArea.getText().equals(savedText)) return true;
        int answer = JOptionPane.showConfirmDialog(this, "Save changes?",
                "Unsaved changes", JOptionPane.YES_NO_CANCEL_OPTION);
        return answer == JOptionPane.NO_OPTION
                || (answer == JOptionPane.YES_OPTION && saveFile(false));
    }

    private void formWindowClosing(java.awt.event.WindowEvent event) {
        if (confirmReplacement()) dispose();
    }

    private void newFile() {
        if (!confirmReplacement()) return;
        currentFile = null;
        savedText = "";
        txtArea.setText("");
        updateState();
    }

    private JFileChooser createChooser() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Text files (*.txt)", "txt"));
        return chooser;
    }

    private void openFile() {
        if (!confirmReplacement()) return;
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
        Path target = choosePath || currentFile == null ? null : currentFile;
        if (target == null) {
            JFileChooser chooser = createChooser();
            if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return false;
            target = chooser.getSelectedFile().toPath();
            if (!target.getFileName().toString().toLowerCase(java.util.Locale.ROOT).endsWith(".txt")) {
                target = target.resolveSibling(target.getFileName().toString() + ".txt");
            }
            if (Files.exists(target) && JOptionPane.showConfirmDialog(this,
                    "Overwrite " + target.getFileName() + "?", "Confirm overwrite",
                    JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return false;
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
        String filename = currentFile == null ? "Untitled" : currentFile.getFileName().toString();
        setTitle("Text Editor - " + filename + (text.equals(savedText) ? "" : "*"));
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
    private JMenuItem menuSaveAs;
    private JMenu fileMenu;
    // End of variables declaration//GEN-END:variables
}
