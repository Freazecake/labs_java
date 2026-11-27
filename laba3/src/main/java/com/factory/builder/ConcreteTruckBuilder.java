package com.factory.builder;

import com.factory.model.Truck;
import com.factory.util.Validator;

import java.util.Date;

public class ConcreteTruckBuilder extends TruckBuilder {
    private Truck truck = new Truck();

    @Override
    public TruckBuilder reset() {
        truck = new Truck();
        return this;
    }

    @Override
    public TruckBuilder setId(int id) {
        truck.setId(id);
        return this;
    }

    @Override
    public TruckBuilder setType(String type) {
        truck.setType(type);
        return this;
    }

    @Override
    public TruckBuilder setModel(String model) {
        truck.setModel(model);
        return this;
    }

    @Override
    public TruckBuilder setEnginePower(double enginePower) {
        truck.setEnginePower(enginePower);
        return this;
    }

    @Override
    public TruckBuilder setMaxSpeed(int maxSpeed) {
        truck.setMaxSpeed(maxSpeed);
        return this;
    }

    @Override
    public TruckBuilder setProductionDate(Date productionDate) {
        truck.setProductionDate(productionDate);
        return this;
    }

    @Override
    public TruckBuilder setPrice(double price) {
        truck.setPrice(price);
        return this;
    }

    @Override
    public Truck build() {
        if (truck.getId() <= 0) {
            throw new IllegalStateException("ID грузовика должен быть положительным");
        }
        if (!Validator.isNotBlank(truck.getType())) {
            throw new IllegalStateException("Тип грузовика не может быть пустым");
        }
        if (!Validator.isNotBlank(truck.getModel())) {
            throw new IllegalStateException("Модель грузовика не может быть пустой");
        }
        if (truck.getEnginePower() <= 0) {
            throw new IllegalStateException("Мощность двигателя должна быть положительной");
        }
        if (truck.getMaxSpeed() <= 0) {
            throw new IllegalStateException("Максимальная скорость должна быть положительной");
        }
        if (truck.getProductionDate() == null) {
            throw new IllegalStateException("Дата выпуска не указана");
        }
        if (truck.getPrice() < 0) {
            throw new IllegalStateException("Цена не может быть отрицательной");
        }
        Truck result = truck;
        reset();
        return result;
    }
}
