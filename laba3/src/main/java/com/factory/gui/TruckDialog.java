package com.factory.gui;

import com.factory.builder.ConcreteTruckBuilder;
import com.factory.builder.TruckDirector;
import com.factory.model.Truck;
import com.factory.util.Validator;

import javax.swing.*;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Диалоговое окно добавления/редактирования грузовика.
 */
public class TruckDialog extends JDialog {
    private static final SimpleDateFormat SDF = new SimpleDateFormat("dd.MM.yyyy");

    private final JTextField idField = new JTextField();
    private final JTextField typeField = new JTextField();
    private final JTextField modelField = new JTextField();
    private final JTextField powerField = new JTextField();
    private final JTextField speedField = new JTextField();
    private final JTextField dateField = new JTextField();
    private final JTextField priceField = new JTextField();

    private Truck result;

    public TruckDialog(Frame owner, Truck existing, int newId) {
        super(owner, existing == null ? "Новый грузовик" : "Редактирование грузовика", true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel fieldsPanel = new JPanel(new GridLayout(7, 2, 14, 14));
        fieldsPanel.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));
        for (JTextField field : new JTextField[]{
                idField, typeField, modelField, powerField, speedField, dateField, priceField}) {
            field.setPreferredSize(new Dimension(330, 38));
        }

        idField.setEditable(false);
        idField.setText(String.valueOf(existing == null ? newId : existing.getId()));
        if (existing != null) {
            idField.setEditable(false);
            typeField.setText(existing.getType());
            modelField.setText(existing.getModel());
            powerField.setText(String.valueOf(existing.getEnginePower()));
            speedField.setText(String.valueOf(existing.getMaxSpeed()));
            dateField.setText(existing.getProductionDate() != null
                    ? SDF.format(existing.getProductionDate()) : "");
            priceField.setText(String.valueOf(existing.getPrice()));
        } else {
            dateField.setText(SDF.format(new Date()));
        }

        fieldsPanel.add(new JLabel("ID:"));
        fieldsPanel.add(idField);
        fieldsPanel.add(new JLabel("Тип:"));
        fieldsPanel.add(typeField);
        fieldsPanel.add(new JLabel("Модель:"));
        fieldsPanel.add(modelField);
        fieldsPanel.add(new JLabel("Мощность:"));
        fieldsPanel.add(powerField);
        fieldsPanel.add(new JLabel("Макс. скорость:"));
        fieldsPanel.add(speedField);
        fieldsPanel.add(new JLabel("Дата выпуска (dd.MM.yyyy):"));
        fieldsPanel.add(dateField);
        fieldsPanel.add(new JLabel("Цена:"));
        fieldsPanel.add(priceField);

        JButton okButton = new JButton("OK");
        JButton cancelButton = new JButton("Отмена");
        okButton.setPreferredSize(new Dimension(140, 42));
        cancelButton.setPreferredSize(new Dimension(140, 42));
        okButton.addActionListener(e -> onOk());
        cancelButton.addActionListener(e -> {
            result = null;
            dispose();
        });

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        buttonsPanel.add(okButton);
        buttonsPanel.add(cancelButton);

        add(fieldsPanel, BorderLayout.CENTER);
        add(buttonsPanel, BorderLayout.SOUTH);

        GuiUtils.scaleFonts(this, 16f);
        pack();
        setSize(Math.max(getWidth(), 620), Math.max(getHeight(), 480));
        setMinimumSize(new Dimension(560, 460));
        setLocationRelativeTo(owner);
    }

    private void onOk() {
        try {
            int id = Integer.parseInt(idField.getText().trim());
            String type = typeField.getText().trim();
            String model = modelField.getText().trim();
            if (!Validator.isNotBlank(type) || !Validator.isNotBlank(model)) {
                throw new IllegalArgumentException("Тип и модель не могут быть пустыми");
            }
            if (!Validator.isPositiveDouble(powerField.getText())) {
                throw new IllegalArgumentException("Мощность должна быть положительным числом");
            }
            if (!Validator.isPositiveInt(speedField.getText())) {
                throw new IllegalArgumentException("Макс. скорость должна быть целым положительным числом");
            }
            if (!Validator.isValidDate(dateField.getText())) {
                throw new IllegalArgumentException("Дата должна быть в формате dd.MM.yyyy");
            }
            if (!Validator.isPositiveDouble(priceField.getText())) {
                throw new IllegalArgumentException("Цена должна быть положительным числом");
            }

            Date date = SDF.parse(dateField.getText().trim());
            result = new TruckDirector().constructTruck(new ConcreteTruckBuilder(),
                    id, type, model,
                    Double.parseDouble(powerField.getText().trim()),
                    Integer.parseInt(speedField.getText().trim()),
                    date,
                    Double.parseDouble(priceField.getText().trim()));
            dispose();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Ошибка ввода",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public Truck showDialog() {
        setVisible(true);
        return result;
    }
}
