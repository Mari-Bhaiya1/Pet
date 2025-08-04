package com.digitalworld.pets.Constants;

import java.util.ArrayList;
import java.util.List;

public class Const {
    public static final String USER_TYPE_CLIENT = "Client";
    public static final String USER_TYPE_DOCTOR = "Doctor";
    public static final String USER_TYPE_CLINIC = "Clinic";

    public static final String SELECT = "Select";

    // Singleton
    private Const() {
    }

    private static Const _INSTANCE;

    public static Const getInstance() {
        if (_INSTANCE == null) {
            _INSTANCE = new Const();
        }
        return _INSTANCE;
    }

    public List<String> getPetsTypes() {
        List<String> list = new ArrayList<>();
        list.add("Dog");
        list.add("Cat");
        return list;
    }

    public List<String> getListSelect() {
        List<String> list = new ArrayList<>();
        list.add(Const.SELECT);
        return list;
    }

}
