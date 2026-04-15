package com.schedule;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.ArrayList;

public class Main {

    private DefaultListModel<String> model;
    private DefaultListModel<String> filteredModel;
    private JList<String> taskList;
    private JTextField inputField;
    private JTextField deadlineField;
    private JTextField searchField;
    private int taskCount = 1;

    private final String FILE_NAME = "tasks.txt";

    private Color bgColor = new Color(255, 240, 245);
    private Color buttonColor = new Color(255, 182, 193);

    public Main() {
        JFrame frame = new JFrame("To-Do List 💖");
        frame.setSize(450, 650);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());
        frame.getContentPane().setBackground(bgColor);

        inputField = new JTextField();
        deadlineField = new JTextField();
        searchField = new JTextField();

        JButton addButton = createButton("Добавить");
        addButton.addActionListener(e -> addTask());

        JPanel topPanel = new JPanel(new GridLayout(3, 2, 5, 5));
        topPanel.setBackground(bgColor);
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        topPanel.add(new JLabel("Задача:"));
        topPanel.add(inputField);
        topPanel.add(new JLabel("Дедлайн:"));
        topPanel.add(deadlineField);
        topPanel.add(new JLabel("Поиск:"));
        topPanel.add(searchField);

        model = new DefaultListModel<>();
        filteredModel = new DefaultListModel<>();
        taskList = new JList<>(filteredModel);

        JScrollPane scrollPane = new JScrollPane(taskList);

        JButton doneButton = createButton("✔ Выполнено");
        doneButton.addActionListener(e -> markDone());

        JButton deleteButton = createButton("Удалить");
        deleteButton.addActionListener(e -> deleteTask());

        JButton clearButton = createButton("Очистить всё");
        clearButton.addActionListener(e -> clearAll());

        JPanel bottomPanel = new JPanel(new GridLayout(1, 3, 10, 10));
        bottomPanel.setBackground(bgColor);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        bottomPanel.add(doneButton);
        bottomPanel.add(deleteButton);
        bottomPanel.add(clearButton);

        frame.add(topPanel, BorderLayout.NORTH);
        frame.add(scrollPane, BorderLayout.CENTER);
        frame.add(addButton, BorderLayout.WEST);
        frame.add(bottomPanel, BorderLayout.SOUTH);

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filter(); }
            public void removeUpdate(DocumentEvent e) { filter(); }
            public void changedUpdate(DocumentEvent e) { filter(); }
        });

        loadTasks();
        filter();

        frame.addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                saveTasks();
            }
        });

        frame.setVisible(true);
    }

    private JButton createButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(buttonColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        return btn;
    }

    private void addTask() {
        String task = inputField.getText().trim();
        String deadline = deadlineField.getText().trim();

        if (!task.isEmpty()) {
            String fullTask = taskCount + ". " + task;
            if (!deadline.isEmpty()) fullTask += " (до " + deadline + ")";
            model.addElement(fullTask);
            taskCount++;
            inputField.setText("");
            deadlineField.setText("");
            filter();
        }
    }

    private void markDone() {
        int index = taskList.getSelectedIndex();
        if (index != -1) {
            String value = filteredModel.get(index);
            for (int i = 0; i < model.size(); i++) {
                if (model.get(i).equals(value) && !value.startsWith("✔")) {
                    model.set(i, "✔ " + value);
                    break;
                }
            }
            filter();
        }
    }

    private void deleteTask() {
        int index = taskList.getSelectedIndex();
        if (index != -1) {
            String value = filteredModel.get(index);
            for (int i = 0; i < model.size(); i++) {
                if (model.get(i).equals(value)) {
                    model.remove(i);
                    break;
                }
            }
            filter();
        }
    }

    private void clearAll() {
        model.clear();
        taskCount = 1;
        filter();
    }

    private void filter() {
        String text = searchField.getText().toLowerCase();
        filteredModel.clear();

        for (int i = 0; i < model.size(); i++) {
            String task = model.get(i).toLowerCase();
            if (task.contains(text)) {
                filteredModel.addElement(model.get(i));
            }
        }
    }

    private void saveTasks() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME))) {
            for (int i = 0; i < model.size(); i++) {
                writer.write(model.get(i));
                writer.newLine();
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Ошибка сохранения!");
        }
    }

    private void loadTasks() {
        File file = new File(FILE_NAME);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            int max = 0;

            while ((line = reader.readLine()) != null) {
                model.addElement(line);
                String num = line.replaceAll("[^0-9]", "");
                if (!num.isEmpty()) {
                    int n = Integer.parseInt(num);
                    if (n > max) max = n;
                }
            }
            taskCount = max + 1;

        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Ошибка загрузки!");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::new);
    }
}