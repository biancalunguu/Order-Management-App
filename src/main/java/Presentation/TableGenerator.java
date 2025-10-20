package Presentation;

import javax.swing.table.DefaultTableModel;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;

/**
 * Table header generator
 */

public class TableGenerator {
    public static <T> DefaultTableModel generateTableModel(List<T> list) {
        if (list == null || list.isEmpty()) {
            return new DefaultTableModel();
        }

        Class<?> clazz = list.get(0).getClass();
        Field[] fields = clazz.getDeclaredFields();

        String[] colNames = Arrays.stream(fields)
                .map(Field::getName)
                .toArray(String[]::new);

        DefaultTableModel model = new DefaultTableModel(colNames, 0);

        list.stream().map(obj -> Arrays.stream(fields).map(field -> {
            try {
                field.setAccessible(true);
                return field.get(obj);
            } catch (IllegalAccessException e) {
                return "ERR";
            }
        }).toArray()).forEach(model::addRow);

        return model;
    }
}
