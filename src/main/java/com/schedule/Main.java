package com.schedule;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;

public class Main {

    private DefaultListModel<String> model;
    private JList<String> taskList;
    private JTextField inputField;
    private JTextField deadlineField;
    private int taskCount = 1;

    private final String FILE_NAME = "tasks.txt";

    private Color bgColor = new Color(255, 240, 245);
    private Color buttonColor = new Color(255, 182, 193);
    private Color textColor = new Color(80, 80, 80);

    public Main() {
        JFrame frame = new JFrame("To-Do List 💖");
        frame.setSize(450, 600);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());
        frame.getContentPane().setBackground(bgColor);

        inputField = new JTextField();
        inputField.setFont(new Font("Arial", Font.PLAIN, 14));

        deadlineField = new JTextField();
        deadlineField.setFont(new Font("Arial", Font.PLAIN, 14));
        deadlineField.setToolTipText("Дедлайн (например: 20.04)");

        inputField.addActionListener(e -> addTask());

        JButton addButton = createButton("Добавить");
        addButton.addActionListener(e -> addTask());

        JPanel topPanel = new JPanel(new GridLayout(2, 2, 5, 5));
        topPanel.setBackground(bgColor);
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        topPanel.add(new JLabel("Задача:"));
        topPanel.add(inputField);
        topPanel.add(new JLabel("Дедлайн:"));
        topPanel.add(deadlineField);

        JPanel addPanel = new JPanel(new BorderLayout());
        addPanel.setBackground(bgColor);
        addPanel.add(topPanel, BorderLayout.CENTER);
        addPanel.add(addButton, BorderLayout.SOUTH);

        model = new DefaultListModel<>();
        taskList = new JList<>(model);
        taskList.setFont(new Font("Arial", Font.PLAIN, 14));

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

        frame.add(addPanel, BorderLayout.NORTH);
        frame.add(scrollPane, BorderLayout.CENTER);
        frame.add(bottomPanel, BorderLayout.SOUTH);

        loadTasks();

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

            if (!deadline.isEmpty()) {
                fullTask += " (до " + deadline + ")";
            }

            model.addElement(fullTask);
            taskCount++;
            inputField.setText("");
            deadlineField.setText("");
        } else {
            JOptionPane.showMessageDialog(null, "Введите задачу!");
        }
    }

    private void markDone() {
        int index = taskList.getSelectedIndex();

        if (index != -1) {
            String task = model.get(index);

            if (!task.startsWith("✔")) {
                model.set(index, "✔ " + task);
            }
        } else {
            JOptionPane.showMessageDialog(null, "Выберите задачу!");
        }
    }

    private void deleteTask() {
        int index = taskList.getSelectedIndex();

        if (index != -1) {
            model.remove(index);
        } else {
            JOptionPane.showMessageDialog(null, "Выберите задачу!");
        }
    }

    private void clearAll() {
        model.clear();
        taskCount = 1;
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