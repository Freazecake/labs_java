package com.factory;

import com.factory.builder.ConcreteTruckBuilder;
import com.factory.builder.TruckBuilder;
import com.factory.builder.TruckDirector;
import com.factory.model.Truck;
import org.junit.jupiter.api.Test;

import java.text.SimpleDateFormat;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class BuilderTest {
    @Test
    void buildTruckWithAllSteps() throws Exception {
        Date date = new SimpleDateFormat("dd.MM.yyyy").parse("15.03.2020");
        TruckBuilder builder = new ConcreteTruckBuilder();
        Truck truck = new TruckDirector().constructTruck(builder,
                1, "Volvo", "FH16", 750, 120, date, 100000);

        assertEquals(1, truck.getId());
        assertEquals("Volvo", truck.getType());
        assertEquals("FH16", truck.getModel());
        assertEquals(750, truck.getEnginePower(), 0.001);
        assertEquals(120, truck.getMaxSpeed());
        assertEquals(date, truck.getProductionDate());
        assertEquals(100000, truck.getPrice(), 0.001);
    }

    @Test
    void builderCanBeReusedAfterBuild() {
        TruckBuilder builder = new ConcreteTruckBuilder();
        TruckDirector director = new TruckDirector();

        Truck first = director.constructStandardTruck(builder, 1, "MAN", "TGX");
        Truck second = director.constructStandardTruck(builder, 2, "Scania", "R500");

        assertEquals(1, first.getId());
        assertEquals("TGX", first.getModel());
        assertEquals(2, second.getId());
        assertEquals("R500", second.getModel());
    }

    @Test
    void buildValidatesRequiredFields() {
        TruckBuilder builder = new ConcreteTruckBuilder();
        builder.setId(1).setType("Volvo").setModel("FH16").setEnginePower(750)
                .setMaxSpeed(120).setPrice(100000);
        assertThrows(IllegalStateException.class, builder::build);

        builder.reset().setId(0).setType("Volvo").setModel("FH16")
                .setEnginePower(750).setMaxSpeed(120).setPrice(100000);
        assertThrows(IllegalStateException.class, builder::build);
    }
}
