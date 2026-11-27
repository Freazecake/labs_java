package com.factory.builder;

import com.factory.model.Truck;

import java.util.Date;

public abstract class TruckBuilder {
    public abstract TruckBuilder reset();

    public abstract TruckBuilder setId(int id);

    public abstract TruckBuilder setType(String type);

    public abstract TruckBuilder setModel(String model);

    public abstract TruckBuilder setEnginePower(double enginePower);

    public abstract TruckBuilder setMaxSpeed(int maxSpeed);

    public abstract TruckBuilder setProductionDate(Date productionDate);

    public abstract TruckBuilder setPrice(double price);

    public abstract Truck build();
}
