package com.mycompany.texteditor;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.undo.UndoManager;

/**
 * Простой текстовый редактор на базе Java Swing.
 * Реализует работу с файлами (создание, открытие, сохранение, сохранение как),
 * стандартные операции редактирования, отмену/повтор, подсчёт слов и символов,
 * а также переключение светлой и тёмной темы.
 */
public class TextEditorUI extends JFrame {

    // --- Компоненты интерфейса ---
    private final JTextArea txtArea = new JTextArea();
    private final JLabel lblCounts = new JLabel();
    private final JPanel statusBarPanel = new JPanel(new BorderLayout());
    private final JMenuBar menuBar = new JMenuBar();
    private final JScrollPane scrollPane = new JScrollPane(txtArea);
    private JMenuItem menuItemToggleTheme;

    // --- Состояние приложения ---
    private File currentFile = null;          // текущий открытый файл
    private boolean modified = false;         // есть ли несохранённые изменения
    private boolean isDarkMode = false;       // признак тёмной темы
    private final UndoManager undoManager = new UndoManager(); // история правок

    private static final String APP_NAME = "Text Editor";

    public TextEditorUI() {
        initUI();
        updateWindowTitle();
    }

    // ------------------------------------------------------------------
    //  Инициализация графического интерфейса
    // ------------------------------------------------------------------
    private void initUI() {
        setTitle(APP_NAME);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);

        // текстовая область с переносом по словам
        txtArea.setLineWrap(true);
        txtArea.setWrapStyleWord(true);

        // история правок для отмены/повтора
        txtArea.getDocument().addUndoableEditListener(
                e -> undoManager.addEdit(e.getEdit()));

        // отслеживание любых изменений текста (счётчики + признак изменений)
        txtArea.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                onTextChanged();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                onTextChanged();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                onTextChanged();
            }
        });

        // центральная область с прокруткой
        add(scrollPane, BorderLayout.CENTER);

        // нижняя панель состояния
        lblCounts.setText("Words: 0 | Characters: 0");
        statusBarPanel.add(lblCounts, BorderLayout.WEST);
        add(statusBarPanel, BorderLayout.SOUTH);

        // строка меню
        setJMenuBar(buildMenuBar());

        // перехват закрытия окна
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                exitApplication();
            }
        });

        updateCounts();
    }

    // ------------------------------------------------------------------
    //  Построение строки меню
    // ------------------------------------------------------------------
    private JMenuBar buildMenuBar() {
        // --- меню «Файл» ---
        JMenu fileMenu = new JMenu("File");
        fileMenu.add(item("New", KeyEvent.VK_N, false, this::newFile));
        fileMenu.add(item("Open...", KeyEvent.VK_O, false, this::openFile));
        fileMenu.addSeparator();
        fileMenu.add(item("Save", KeyEvent.VK_S, false, this::saveFile));
        fileMenu.add(item("Save As...", KeyEvent.VK_S, true, this::saveFileAs));

        // --- меню «Правка» ---
        JMenu editMenu = new JMenu("Edit");
        editMenu.add(item("Undo", KeyEvent.VK_Z, false, this::undo));
        editMenu.add(item("Redo", KeyEvent.VK_Y, false, this::redo));
        editMenu.addSeparator();
        editMenu.add(item("Cut", KeyEvent.VK_X, false, () -> txtArea.cut()));
        editMenu.add(item("Copy", KeyEvent.VK_C, false, () -> txtArea.copy()));
        editMenu.add(item("Paste", KeyEvent.VK_V, false, () -> txtArea.paste()));
        editMenu.add(item("Clear All", KeyEvent.VK_DELETE, false,
                () -> txtArea.setText("")));
        editMenu.addSeparator();
        menuItemToggleTheme = item("Toggle Dark Mode", KeyEvent.VK_T, false,
                this::toggleTheme);
        editMenu.add(menuItemToggleTheme);

        menuBar.add(fileMenu);
        menuBar.add(editMenu);
        return menuBar;
    }

    // Вспомогательный метод создания пункта меню с «горячей клавишей»
    private JMenuItem item(String text, int key, boolean shift, Runnable action) {
        JMenuItem mi = new JMenuItem(text);
        int mods = InputEvent.CTRL_DOWN_MASK | (shift ? InputEvent.SHIFT_DOWN_MASK : 0);
        mi.setAccelerator(KeyStroke.getKeyStroke(key, mods));
        mi.addActionListener(e -> action.run());
        return mi;
    }

    // ------------------------------------------------------------------
    //  Файловые операции
    // ------------------------------------------------------------------
    // «Новый»: при несохранённых изменениях спрашивает подтверждение
    private void newFile() {
        if (modified) {
            int response = JOptionPane.showConfirmDialog(this,
                    "You have unsaved changes. Save them before creating a new file?",
                    "Unsaved Changes",
                    JOptionPane.YES_NO_CANCEL_OPTION,
                    JOptionPane.WARNING_MESSAGE);
            if (response == JOptionPane.YES_OPTION) {
                saveFile();
                if (modified) {
                    return; // пользователь отменил сохранение
                }
            } else if (response != JOptionPane.NO_OPTION) {
                return; // Отмена или закрытие диалога
            }
        }
        txtArea.setText("");
        currentFile = null;
        modified = false;
        undoManager.discardAllEdits();
        updateWindowTitle();
        updateCounts();
    }

    // «Открыть»: загрузка текстового файла в редактор
    private void openFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Text files (*.txt)", "txt"));
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = chooser.getSelectedFile();
        try (BufferedReader reader = new BufferedReader(new FileReader(file, java.nio.charset.StandardCharsets.UTF_8))) {
            StringBuilder content = new StringBuilder();
            char[] buffer = new char[4096];
            int count;
            while ((count = reader.read(buffer)) != -1) content.append(buffer, 0, count);
            txtArea.setText(content.toString());
            currentFile = file;
            modified = false;
            undoManager.discardAllEdits();
            updateWindowTitle();
            updateCounts();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error opening file: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // «Сохранить»: если файла ещё нет — ведёт себя как «Сохранить как...»
    private void saveFile() {
        if (currentFile == null) {
            saveFileAs();
        } else {
            executeSave(currentFile);
        }
    }

    // «Сохранить как...»: выбор файла с подтверждением перезаписи
    private void saveFileAs() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Text files (*.txt)", "txt"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = chooser.getSelectedFile();
        if (file.exists()) {
            int response = JOptionPane.showConfirmDialog(this,
                    "File already exists. Overwrite it?",
                    "Confirm Overwrite",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
            if (response != JOptionPane.YES_OPTION) {
                return;
            }
        }
        currentFile = file;
        executeSave(currentFile);
        updateWindowTitle();
    }

    // Непосредственная запись текста в файл
    private void executeSave(File file) {
        try (FileWriter writer = new FileWriter(file, java.nio.charset.StandardCharsets.UTF_8)) {
            writer.write(txtArea.getText());
            modified = false;
            updateWindowTitle();
            JOptionPane.showMessageDialog(this,
                    "File saved successfully!",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                    "Error saving file: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ------------------------------------------------------------------
    //  Правка: отмена / повтор
    // ------------------------------------------------------------------
    private void undo() {
        if (undoManager.canUndo()) {
            undoManager.undo();
        }
    }

    private void redo() {
        if (undoManager.canRedo()) {
            undoManager.redo();
        }
    }

    // ------------------------------------------------------------------
    //  Темы оформления
    // ------------------------------------------------------------------
    private void toggleTheme() {
        isDarkMode = !isDarkMode;
        menuItemToggleTheme.setText(isDarkMode ? "Toggle Light Mode" : "Toggle Dark Mode");
        applyTheme();
    }

    private void applyTheme() {
        Color bg = isDarkMode ? new Color(43, 43, 43) : Color.WHITE;
        Color fg = isDarkMode ? new Color(187, 187, 187) : Color.BLACK;
        Color caret = isDarkMode ? Color.WHITE : Color.BLACK;

        txtArea.setBackground(bg);
        txtArea.setForeground(fg);
        txtArea.setCaretColor(caret);

        statusBarPanel.setBackground(bg);
        lblCounts.setForeground(fg);

        menuBar.setBackground(bg);
        menuBar.setForeground(fg);

        scrollPane.setBackground(bg);
        scrollPane.getViewport().setBackground(bg);

        repaint();
    }

    // ------------------------------------------------------------------
    //  Служебные методы
    // ------------------------------------------------------------------
    // Реакция на изменение текста: обновление счётчиков и пометка «изменено»
    private void onTextChanged() {
        updateCounts();
        if (!modified) {
            modified = true;
            updateWindowTitle();
        }
    }

    // Обновление заголовка окна (имя файла + «*» при несохранённых изменениях)
    private void updateWindowTitle() {
        String name = (currentFile == null) ? "Untitled" : currentFile.getName();
        setTitle(APP_NAME + " - " + name + (modified ? "*" : ""));
    }

    // Пересчёт количества слов и символов в строке состояния
    private void updateCounts() {
        String text = txtArea.getText();
        int charCount = text.length();
        int wordCount = text.trim().isEmpty()
                ? 0
                : text.trim().split("\\s+").length;
        lblCounts.setText("Words: " + wordCount + " | Characters: " + charCount);
    }

    // Закрытие приложения с проверкой несохранённых изменений
    private void exitApplication() {
        if (modified) {
            int response = JOptionPane.showConfirmDialog(this,
                    "You have unsaved text. Are you sure you want to exit?",
                    "Exit Warning",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
            if (response != JOptionPane.YES_OPTION) {
                return;
            }
        }
        dispose();
        System.exit(0);
    }

    // Демонстрационный метод для тестирования и создания снимка экрана
    public void setEditorText(String text) {
        txtArea.setText(text);
        modified = false;
        updateWindowTitle();
        updateCounts();
    }

    // ------------------------------------------------------------------
    //  Точка входа
    // ------------------------------------------------------------------
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            TextEditorUI editor = new TextEditorUI();
            editor.setVisible(true);
        });
    }
}
