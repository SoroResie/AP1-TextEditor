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
    private final javax.swing.undo.UndoManager undo = new javax.swing.undo.UndoManager();
    private boolean dark;

    public TextEditorMatisse() {
        initComponents();
        txtArea.getDocument().addUndoableEditListener(undo);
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
        status = new JLabel();
        getContentPane().add(status, BorderLayout.SOUTH);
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
        editMenu = new JMenu("Edit");
        menuCut = new JMenuItem("Cut");
        menuCut.setAccelerator(KeyStroke.getKeyStroke("ctrl X"));
        menuCut.addActionListener(this::menuCutActionPerformed);
        editMenu.add(menuCut);
        menuCopy = new JMenuItem("Copy");
        menuCopy.setAccelerator(KeyStroke.getKeyStroke("ctrl C"));
        menuCopy.addActionListener(this::menuCopyActionPerformed);
        editMenu.add(menuCopy);
        menuPaste = new JMenuItem("Paste");
        menuPaste.setAccelerator(KeyStroke.getKeyStroke("ctrl V"));
        menuPaste.addActionListener(this::menuPasteActionPerformed);
        editMenu.add(menuPaste);
        menuClear = new JMenuItem("Clear All");
        menuClear.setAccelerator(KeyStroke.getKeyStroke("ctrl DELETE"));
        menuClear.addActionListener(this::menuClearActionPerformed);
        editMenu.add(menuClear);
        menuUndo = new JMenuItem("Undo");
        menuUndo.setAccelerator(KeyStroke.getKeyStroke("ctrl Z"));
        menuUndo.addActionListener(this::menuUndoActionPerformed);
        editMenu.add(menuUndo);
        menuRedo = new JMenuItem("Redo");
        menuRedo.setAccelerator(KeyStroke.getKeyStroke("ctrl Y"));
        menuRedo.addActionListener(this::menuRedoActionPerformed);
        editMenu.add(menuRedo);
        menuTheme = new JMenuItem("Toggle Dark Mode");
        menuTheme.setAccelerator(KeyStroke.getKeyStroke("ctrl T"));
        menuTheme.addActionListener(this::menuThemeActionPerformed);
        editMenu.add(menuTheme);
        menuBar = new JMenuBar();
        menuBar.add(fileMenu);
        menuBar.add(editMenu);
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

    private void menuCutActionPerformed(java.awt.event.ActionEvent event) {
        txtArea.cut();
    }

    private void menuCopyActionPerformed(java.awt.event.ActionEvent event) {
        txtArea.copy();
    }

    private void menuPasteActionPerformed(java.awt.event.ActionEvent event) {
        txtArea.paste();
    }

    private void menuClearActionPerformed(java.awt.event.ActionEvent event) {
        txtArea.setText("");
    }

    private void menuUndoActionPerformed(java.awt.event.ActionEvent event) {
        { if (undo.canUndo()) undo.undo(); }
    }

    private void menuRedoActionPerformed(java.awt.event.ActionEvent event) {
        { if (undo.canRedo()) undo.redo(); }
    }

    private void menuThemeActionPerformed(java.awt.event.ActionEvent event) {
        toggleTheme();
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
        undo.discardAllEdits();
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
        undo.discardAllEdits();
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
        int words = text.isBlank() ? 0 : text.strip().split("(?U)\\s+").length;
        status.setText("Words: " + words + " | Characters: " + text.codePointCount(0, text.length()));
    }

    private void toggleTheme() {
        dark = !dark;
        txtArea.setBackground(dark ? new Color(43, 43, 43) : Color.WHITE);
        txtArea.setForeground(dark ? Color.WHITE : Color.BLACK);
        txtArea.setCaretColor(txtArea.getForeground());
        menuTheme.setText(dark ? "Toggle Light Mode" : "Toggle Dark Mode");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TextEditorMatisse().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private JTextArea txtArea;
    private JScrollPane scrollPane;
    private JMenuBar menuBar;
    private JLabel status;
    private JMenuItem menuNew;
    private JMenuItem menuOpen;
    private JMenuItem menuSave;
    private JMenuItem menuSaveAs;
    private JMenuItem menuCut;
    private JMenuItem menuCopy;
    private JMenuItem menuPaste;
    private JMenuItem menuClear;
    private JMenuItem menuUndo;
    private JMenuItem menuRedo;
    private JMenuItem menuTheme;
    private JMenu fileMenu;
    private JMenu editMenu;
    // End of variables declaration//GEN-END:variables
}
