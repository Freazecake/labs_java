package com.factory;

import com.factory.io.DataFileManager;
import com.factory.menu.Menu;
import com.factory.model.Truck;
import com.factory.storage.ListStorage;
import com.factory.storage.MapStorage;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        ListStorage listStorage = new ListStorage();
        MapStorage mapStorage = new MapStorage();

        DataFileManager dataFileManager = DataFileManager.getInstance();
        List<Truck> loaded = dataFileManager.loadTrucks();
        for (Truck t : loaded) {
            listStorage.add(t);
            mapStorage.add(t);
        }

        new Menu(listStorage, mapStorage).show();
    }
}