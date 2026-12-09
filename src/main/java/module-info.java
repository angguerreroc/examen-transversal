module cl.duoc.cineclubretro {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.duoc.cineclubretro to javafx.fxml;
    opens cl.duoc.cineclubretro.controller to javafx.fxml;
    opens cl.duoc.cineclubretro.model to javafx.base;

    exports cl.duoc.cineclubretro;
    exports cl.duoc.cineclubretro.model;
    exports cl.duoc.cineclubretro.dao;
    exports cl.duoc.cineclubretro.repository;
    exports cl.duoc.cineclubretro.controller;
    exports cl.duoc.cineclubretro.util;
}