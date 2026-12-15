package com.factory.gui;

import com.factory.io.DataFileManager;
import com.factory.io.DataFileManager.DataFormat;
import com.factory.model.Truck;
import com.factory.storage.ListStorage;
import com.factory.storage.MapStorage;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.function.Consumer;

public class MainFrame extends JFrame {
    private static final SimpleDateFormat TIME_FORMAT = new SimpleDateFormat("HH:mm:ss");

    private final ListStorage listStorage = new ListStorage();
    private final MapStorage mapStorage = new MapStorage();
    private final TruckTableModel tableModel = new TruckTableModel();
    private final JTable table = new JTable(tableModel);
    private final DefaultListModel<String> logModel = new DefaultListModel<>();
    private final JList<String> logList = new JList<>(logModel);
    private final JComboBox<DataFormat> formatCombo = new JComboBox<>(DataFormat.values());
    private final JTextField fileField = new JTextField(26);
    private final JProgressBar progressBar = new JProgressBar();
    private final FileTaskService taskService = new FileTaskService();
    private final List<JComponent> busyComponents = new ArrayList<>();

    public MainFrame() {
        super("Фабрика грузовиков");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setLayout(new BorderLayout());
        setSize(1440, 900);
        setMinimumSize(new Dimension(1150, 750));

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                taskService.close();
                dispose();
                System.exit(0);
            }
        });

        add(createToolbar(), BorderLayout.NORTH);
        add(createCenter(), BorderLayout.CENTER);
        add(createFilePanel(), BorderLayout.SOUTH);

        formatCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof DataFormat format) {
                    setText(format.getTitle());
                }
                return this;
            }
        });
        formatCombo.addActionListener(e -> {
            DataFormat selected = (DataFormat) formatCombo.getSelectedItem();
            if (selected != null) {
                fileField.setText(selected.getDefaultFileName());
            }
        });
        fileField.setText(DataFormat.TXT.getDefaultFileName());

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(32);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    editTruck();
                }
            }
        });

        applyColumnWidths();
        GuiUtils.scaleFonts(this, 16f);
        progressBar.setPreferredSize(new Dimension(0, 30));

        loadInitialData();
        setLocationRelativeTo(null);
    }

    private void applyColumnWidths() {
        int[] widths = {70, 140, 160, 140, 170, 160, 130};
        for (int i = 0; i < widths.length && i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    private JButton createButton(String text, int width) {
        JButton button = new JButton(text);
        button.setPreferredSize(new Dimension(width, 42));
        return button;
    }

    private JPanel createToolbar() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 12));
        JButton addButton = createButton("Добавить", 160);
        JButton editButton = createButton("Редактировать", 180);
        JButton deleteButton = createButton("Удалить", 160);
        JButton sortButton = createButton("Сортировать", 180);
        JButton refreshButton = createButton("Обновить", 160);

        addButton.addActionListener(e -> addTruck());
        editButton.addActionListener(e -> editTruck());
        deleteButton.addActionListener(e -> deleteTruck());
        sortButton.addActionListener(e -> sortTrucks());
        refreshButton.addActionListener(e -> refreshTable());

        panel.add(addButton);
        panel.add(editButton);
        panel.add(deleteButton);
        panel.add(sortButton);
        panel.add(refreshButton);
        busyComponents.add(addButton);
        busyComponents.add(editButton);
        busyComponents.add(deleteButton);
        busyComponents.add(sortButton);
        busyComponents.add(refreshButton);
        return panel;
    }

    private JSplitPane createCenter() {
        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createTitledBorder("Список грузовиков"));

        JScrollPane logScroll = new JScrollPane(logList);
        logScroll.setBorder(BorderFactory.createTitledBorder("Журнал операций"));
        logScroll.setPreferredSize(new Dimension(460, 0));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, tableScroll, logScroll);
        split.setResizeWeight(0.72);
        return split;
    }

    private JPanel createFilePanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 14, 14, 14));

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 6));
        formatCombo.setPreferredSize(new Dimension(210, 40));
        fileField.setPreferredSize(new Dimension(280, 40));
        controls.add(new JLabel("Формат:"));
        controls.add(formatCombo);
        controls.add(new JLabel("Файл:"));
        controls.add(fileField);

        JButton saveButton = createButton("Сохранить", 160);
        JButton loadButton = createButton("Загрузить", 160);

        saveButton.addActionListener(e -> saveData());
        loadButton.addActionListener(e -> loadData());

        controls.add(saveButton);
        controls.add(loadButton);

        busyComponents.add(formatCombo);
        busyComponents.add(fileField);
        busyComponents.add(saveButton);
        busyComponents.add(loadButton);

        progressBar.setStringPainted(true);
        progressBar.setVisible(false);

        panel.add(controls, BorderLayout.CENTER);
        panel.add(progressBar, BorderLayout.SOUTH);
        return panel;
    }

    private void loadInitialData() {
        try {
            List<Truck> loaded = DataFileManager.getInstance().loadTrucks();
            for (Truck t : loaded) {
                listStorage.add(t);
                mapStorage.add(t);
            }
            refreshTable();
            appendLog("Начальная загрузка: " + loaded.size() + " записей");
        } catch (Exception e) {
            appendLog("Ошибка начальной загрузки: " + e.getMessage());
        }
    }

    private void refreshTable() {
        tableModel.setTrucks(listStorage.getAll());
        setTitle("Фабрика грузовиков — " + listStorage.size() + " записей");
    }

    private int generateNewId() {
        int max = 0;
        for (Truck t : listStorage.getAll()) {
            if (t.getId() > max)
                max = t.getId();
        }
        return max + 1;
    }

    private void addTruck() {
        TruckDialog dialog = new TruckDialog(this, null, generateNewId());
        Truck truck = dialog.showDialog();
        if (truck == null)
            return;
        listStorage.add(truck);
        mapStorage.add(truck);
        refreshTable();
        appendLog("Добавлен грузовик id=" + truck.getId());
    }

    private void editTruck() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Выберите грузовик в таблице",
                    "Редактирование", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Truck existing = tableModel.getTruckAt(row);
        if (existing == null)
            return;
        TruckDialog dialog = new TruckDialog(this, existing, existing.getId());
        Truck updated = dialog.showDialog();
        if (updated == null)
            return;
        listStorage.update(updated);
        mapStorage.update(updated);
        refreshTable();
        appendLog("Изменён грузовик id=" + updated.getId());
    }

    private void deleteTruck() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Выберите грузовик в таблице",
                    "Удаление", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Truck truck = tableModel.getTruckAt(row);
        if (truck == null)
            return;
        int answer = JOptionPane.showConfirmDialog(this,
                "Удалить грузовик id=" + truck.getId() + " (" + truck.getModel() + ")?",
                "Подтверждение удаления", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION)
            return;
        listStorage.delete(truck.getId());
        mapStorage.delete(truck.getId());
        refreshTable();
        appendLog("Удалён грузовик id=" + truck.getId());
    }

    private void sortTrucks() {
        String[] options = {"Цена", "Мощность", "Скорость", "Дата выпуска", "ID"};
        String choice = (String) JOptionPane.showInputDialog(this, "Сортировать по:",
                "Сортировка", JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
        if (choice == null)
            return;
        Comparator<Truck> comparator;
        switch (choice) {
            case "Цена":
                comparator = Comparator.comparingDouble(Truck::getPrice);
                break;
            case "Мощность":
                comparator = Comparator.comparingDouble(Truck::getEnginePower);
                break;
            case "Скорость":
                comparator = Comparator.comparingInt(Truck::getMaxSpeed);
                break;
            case "Дата выпуска":
                comparator = Comparator.comparing(Truck::getProductionDate,
                        Comparator.nullsLast(Comparator.naturalOrder()));
                break;
            case "ID":
                comparator = Comparator.comparingInt(Truck::getId);
                break;
            default:
                return;
        }
        listStorage.getAll().sort(comparator);
        refreshTable();
        appendLog("Сортировка: " + choice);
    }

    private void saveData() {
        DataFormat format = (DataFormat) formatCombo.getSelectedItem();
        String fileName = fileField.getText().trim();
        if (format == null || fileName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Выберите формат и укажите имя файла",
                    "Сохранение", JOptionPane.WARNING_MESSAGE);
            return;
        }
        List<Truck> snapshot = new ArrayList<>(listStorage.getAll());
        runAsync("Сохранение " + format.getTitle() + " в " + fileName,
                taskService.saveAsync(fileName, format, snapshot),
                result -> {
                });
    }

    private void loadData() {
        DataFormat format = (DataFormat) formatCombo.getSelectedItem();
        String fileName = fileField.getText().trim();
        if (format == null || fileName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Выберите формат и укажите имя файла",
                    "Загрузка", JOptionPane.WARNING_MESSAGE);
            return;
        }
        runAsync("Загрузка " + format.getTitle() + " из " + fileName,
                taskService.loadAsync(fileName, format),
                loaded -> {
                    reloadStorages(loaded);
                    appendLog("Загружено " + loaded.size() + " записей из " + fileName);
                });
    }

    private void reloadStorages(List<Truck> trucks) {
        listStorage.clear();
        mapStorage.clear();
        for (Truck t : trucks) {
            listStorage.add(t);
            mapStorage.add(t);
        }
        refreshTable();
    }

    private <T> void runAsync(String description, CompletableFuture<T> future,
            Consumer<T> onSuccess) {
        setBusy(true);
        appendLog("Запущено: " + description);
        future.whenComplete((result, error) -> SwingUtilities.invokeLater(() -> {
            setBusy(false);
            if (error != null) {
                Throwable cause = rootCause(error);
                String message = cause.getMessage() != null
                        ? cause.getMessage() : cause.getClass().getSimpleName();
                appendLog("Ошибка: " + description + ": " + message);
                JOptionPane.showMessageDialog(this, "Ошибка: " + message,
                        "Ошибка выполнения", JOptionPane.ERROR_MESSAGE);
            } else {
                onSuccess.accept(result);
                appendLog("Завершено: " + description);
            }
        }));
    }

    private Throwable rootCause(Throwable error) {
        Throwable current = error;
        while ((current instanceof CompletionException || current instanceof java.util.concurrent.ExecutionException)
                && current.getCause() != null) {
            current = current.getCause();
        }
        return current;
    }

    private void setBusy(boolean busy) {
        for (JComponent component : busyComponents) {
            component.setEnabled(!busy);
        }
        progressBar.setVisible(busy);
        progressBar.setIndeterminate(busy);
        progressBar.setString(busy ? "Выполняется..." : "");
    }

    private void appendLog(String message) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> appendLog(message));
            return;
        }
        logModel.addElement(TIME_FORMAT.format(new Date()) + "  " + message);
        logList.ensureIndexIsVisible(logModel.size() - 1);
    }
}
