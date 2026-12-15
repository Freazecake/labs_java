package com.factory.gui;

import com.factory.model.Truck;

import javax.swing.table.AbstractTableModel;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

public class TruckTableModel extends AbstractTableModel {
    private static final String[] COLUMNS = {
            "ID", "Тип", "Модель", "Мощность", "Макс. скорость", "Дата выпуска", "Цена"
    };
    private static final SimpleDateFormat SDF = new SimpleDateFormat("dd.MM.yyyy");

    private List<Truck> trucks = new ArrayList<>();

    public void setTrucks(List<Truck> newTrucks) {
        trucks = new ArrayList<>(newTrucks);
        fireTableDataChanged();
    }

    public Truck getTruckAt(int row) {
        if (row < 0 || row >= trucks.size())
            return null;
        return trucks.get(row);
    }

    @Override
    public int getRowCount() {
        return trucks.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMNS.length;
    }

    @Override
    public String getColumnName(int column) {
        return COLUMNS[column];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Truck t = trucks.get(rowIndex);
        switch (columnIndex) {
            case 0:
                return t.getId();
            case 1:
                return t.getType();
            case 2:
                return t.getModel();
            case 3:
                return t.getEnginePower();
            case 4:
                return t.getMaxSpeed();
            case 5:
                return t.getProductionDate() != null ? SDF.format(t.getProductionDate()) : "";
            case 6:
                return t.getPrice();
            default:
                return "";
        }
    }
}
