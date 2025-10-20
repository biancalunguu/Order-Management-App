package DataAccess;

import Model.*;
import Connection.ConnectionFactory;

import java.beans.PropertyDescriptor;
import java.lang.reflect.*;
import java.sql.*;
import java.util.*;
import java.util.logging.Logger;
import java.util.logging.Level;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Abstract DAO
 * @param <T> the model type
 */

public class AbstractDAO<T> {
    protected static final Logger LOGGER = Logger.getLogger(AbstractDAO.class.getName());
    private final Class<T> type;

    @SuppressWarnings("unchecked")
    public AbstractDAO() {
        this.type = (Class<T>) ((ParameterizedType) getClass().getGenericSuperclass()).getActualTypeArguments()[0];
    }

    private String getTableName() {
        return type.getSimpleName().equalsIgnoreCase("Order") ? "orders" : type.getSimpleName();
    }

    private String createSelectQuery(String field) {
        return "SELECT * FROM " + getTableName() + " WHERE " + field + " = ?";
    }

    public List<T> findAll() {
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement stmt = connection.prepareStatement("SELECT * FROM " + getTableName());
             ResultSet rs = stmt.executeQuery()) {
            return createObjects(rs);
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Error in findAll", e);
            return new ArrayList<>();
        }
    }

    public T findById(int id) {
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement stmt = connection.prepareStatement(createSelectQuery("id"))) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            List<T> result = createObjects(rs);
            return result.isEmpty() ? null : result.get(0);
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Error in findById", e);
            return null;
        }
    }

    public T insert(T t) {
        try (Connection connection = ConnectionFactory.getConnection()) {
            Field[] fields = type.getDeclaredFields();

            String columns = Arrays.stream(fields)
                    .filter(f -> !f.getName().equals("id"))
                    .map(Field::getName)
                    .collect(Collectors.joining(","));

            String placeholders = Arrays.stream(fields)
                    .filter(f -> !f.getName().equals("id"))
                    .map(f -> "?")
                    .collect(Collectors.joining(","));

            String sql = "INSERT INTO " + getTableName() + " (" + columns + ") VALUES (" + placeholders + ")";
            PreparedStatement stmt = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);

            List<Field> nonIdFields = Arrays.stream(fields)
                    .filter(f -> !f.getName().equals("id"))
                    .peek(f -> f.setAccessible(true))
                    .collect(Collectors.toList());

            for (int i = 0; i < nonIdFields.size(); i++) {
                stmt.setObject(i + 1, nonIdFields.get(i).get(t));
            }

            stmt.executeUpdate();

            ResultSet generatedKeys = stmt.getGeneratedKeys();
            if (generatedKeys.next()) {
                Field idField = type.getDeclaredField("id");
                idField.setAccessible(true);
                idField.set(t, generatedKeys.getInt(1));
            }

        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Error in insert", e);
        }
        return t;
    }

    public T update(T t) {
        try (Connection connection = ConnectionFactory.getConnection()) {
            Field[] fields = type.getDeclaredFields();

            String setClause = Arrays.stream(fields)
                    .filter(f -> !f.getName().equals("id"))
                    .map(f -> f.getName() + " = ?")
                    .collect(Collectors.joining(", "));

            String sql = "UPDATE " + getTableName() + " SET " + setClause + " WHERE id = ?";
            PreparedStatement stmt = connection.prepareStatement(sql);

            Object idValue = null;
            int index = 1;

            for (Field f : fields) {
                f.setAccessible(true);
                if (!f.getName().equals("id")) {
                    stmt.setObject(index++, f.get(t));
                } else {
                    idValue = f.get(t);
                }
            }
            stmt.setObject(index, idValue);
            stmt.executeUpdate();

        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Error in update", e);
        }
        return t;
    }

    public void delete(int id) {
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement stmt = connection.prepareStatement("DELETE FROM " + getTableName() + " WHERE id = ?")) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Error in delete", e);
        }
    }

    private List<T> createObjects(ResultSet resultSet) throws Exception {
        Constructor<T> ctor = type.getDeclaredConstructor();
        List<T> list = new ArrayList<>();

        while (resultSet.next()) {
            T instance = ctor.newInstance();

            for (Field field : type.getDeclaredFields()) {
                field.setAccessible(true);
                Object value = resultSet.getObject(field.getName());
                PropertyDescriptor pd = new PropertyDescriptor(field.getName(), type);
                Method setter = pd.getWriteMethod();
                setter.invoke(instance, value);
            }

            list.add(instance);
        }
        return list;
    }
}
