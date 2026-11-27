package com.factory.builder;

import com.factory.model.Truck;

import java.util.Date;

public class TruckDirector {
    public Truck constructTruck(TruckBuilder builder, int id, String type, String model,
            double enginePower, int maxSpeed, Date productionDate, double price) {
        return builder
                .reset()
                .setId(id)
                .setType(type)
                .setModel(model)
                .setEnginePower(enginePower)
                .setMaxSpeed(maxSpeed)
                .setProductionDate(productionDate)
                .setPrice(price)
                .build();
    }

    public Truck constructStandardTruck(TruckBuilder builder, int id, String type, String model) {
        return builder
                .reset()
                .setId(id)
                .setType(type)
                .setModel(model)
                .setEnginePower(400)
                .setMaxSpeed(90)
                .setProductionDate(new Date())
                .setPrice(50000)
                .build();
    }
}
