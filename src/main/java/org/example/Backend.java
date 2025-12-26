package org.example;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Backend {
    private static final String URL = "jdbc:mysql://localhost:3306/db";
    private static final String USER = "admin";
    private static final String PASSWORD = "1234";

    public static Connection connect() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    private void doSQLRequest(String sql, String desc){
        try (Connection conn = connect();
             Statement stmt = conn.createStatement()){
            stmt.execute(sql);
            System.out.println(desc);
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public void initializationDataBase() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS `Items` (\n" +
                " `id` int NOT NULL, \n" +
                " `name` varchar(255) NOT NULL, \n" +
                " `isFragile` tinyint(1) NOT NULL, \n" +
                " `count` int NOT NULL DEFAULT '0' \n" +
                ")";

        try (Connection conn = connect();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            System.out.println("Таблица Items создана или уже существует");

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        sql = "CREATE TABLE IF NOT EXISTS `ManagementStorage` (\n" +
                "  `id` int NOT NULL,\n" +
                "  `operation_type` enum('IN','OUT') NOT NULL,\n" +
                "  `item_id` int DEFAULT NULL,\n" +
                "  `package_id` int DEFAULT NULL,\n" +
                "  `quantity` int NOT NULL,\n" +
                "  `date` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP\n" +
                ")";

        doSQLRequest(sql, "Table ManagementStorage exist or create");

        doSQLRequest("CREATE TABLE IF NOT EXISTS `ItemsPackages` (\n" +
                "  `item_id` int NOT NULL,\n" +
                "  `package_id` int NOT NULL\n" +
                ")", "Table ItemsPackages exist or create");

        doSQLRequest("CREATE TABLE IF NOT EXISTS `Packages` (\n" +
                "  `id` int NOT NULL,\n" +
                "  `name` varchar(255) NOT NULL,\n" +
                "  `count` int NOT NULL DEFAULT '0'\n" +
                ")", "Table Packages exist or create");

        try (Connection conn = connect()) {
            conn.setAutoCommit(false);

            try (Statement stmt = conn.createStatement()) {

                stmt.executeUpdate("ALTER TABLE `Items` ADD PRIMARY KEY (`id`);");
                stmt.executeUpdate("ALTER TABLE `ItemsPackages` ADD PRIMARY KEY (`item_id`,`package_id`), ADD KEY `package_id` (`package_id`);");
                stmt.executeUpdate("ALTER TABLE `ManagementStorage` ADD PRIMARY KEY (`id`), ADD KEY `item_id` (`item_id`), ADD KEY `package_id` (`package_id`);");
                stmt.executeUpdate("ALTER TABLE `Packages` ADD PRIMARY KEY (`id`);");
                stmt.executeUpdate("ALTER TABLE `Items` MODIFY `id` int NOT NULL AUTO_INCREMENT;");
                stmt.executeUpdate("ALTER TABLE `ManagementStorage` MODIFY `id` int NOT NULL AUTO_INCREMENT;");
                stmt.executeUpdate("ALTER TABLE `Packages` MODIFY `id` int NOT NULL AUTO_INCREMENT;");
                stmt.executeUpdate("ALTER TABLE `ItemsPackages` ADD CONSTRAINT `ItemsPackages_ibfk_1` FOREIGN KEY (`item_id`) REFERENCES `Items` (`id`) ON DELETE CASCADE, ADD CONSTRAINT `ItemsPackages_ibfk_2` FOREIGN KEY (`package_id`) REFERENCES `Packages` (`id`) ON DELETE CASCADE;");
                stmt.executeUpdate("ALTER TABLE `ManagementStorage` ADD CONSTRAINT `ManagementStorage_ibfk_1` FOREIGN KEY (`item_id`) REFERENCES `Items` (`id`) ON DELETE CASCADE, ADD CONSTRAINT `ManagementStorage_ibfk_2` FOREIGN KEY (`package_id`) REFERENCES `Packages` (`id`) ON DELETE CASCADE;");

                conn.commit();

            } catch (SQLException err) {
                conn.rollback();
                System.out.println("Ошибка создание свзяей  " + err.getMessage());

            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException err) {
            System.out.println("Ошибка создание свзяей " + err.getMessage());
        }
    }

    public static void getAllItems(){
        try (Connection conn = connect();
             Statement stmt = conn.createStatement()){

            ResultSet resultSet;
            String sql = "SELECT * FROM `Items`;";
            resultSet = stmt.executeQuery(sql);

            while(resultSet.next()) {
                System.out.println(resultSet.getString("name"));
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public Item getItem(int id){
            Item item = new Item();
            String sql = "SELECT * FROM `Items` WHERE `Items`.id = ?;";

            try (Connection conn = connect();
                 PreparedStatement ps = conn.prepareStatement(sql)){

                ps.setInt(1, id);

                try(ResultSet rs = ps.executeQuery()){
                    while (rs.next()){

                        item.name = rs.getString("name");
                        item.isFragile = rs.getInt("isFragile");
                        item.count = rs.getInt("count");
                    }
                }

            } catch (SQLException e) {
                System.out.println("Ошибка getItem" + e.getMessage());
            }

            return item;
    }

    public Package getPackage(int id){
        Package pack = new Package();
        String sql = "SELECT * FROM `Packages` WHERE `Packages`.id = ?;";

        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(sql)){

            ps.setInt(1, id);

            try(ResultSet rs = ps.executeQuery()){
                while (rs.next()){

                    pack.name = rs.getString("name");
                    pack.count = rs.getInt("count");
                }
            }

        } catch (SQLException e) {
            System.out.println("Ошибка getPackage" + e.getMessage());
        }

        return pack;
    }

    public void doPackage(int id_item) throws SQLException {
        List<Integer> packageOfItemeList = new ArrayList<>();
        String sql = "SELECT `package_id` FROM `ItemsPackages` WHERE `ItemsPackages`.item_id = ?;";

        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(sql)){

            ps.setInt(1, id_item);

            try(ResultSet rs = ps.executeQuery()){

                while (rs.next()){
                    packageOfItemeList.add(rs.getInt("package_id"));
                }
                System.out.println(packageOfItemeList);
            }

        } catch (SQLException e) {
            System.out.println("Ошибка getPackageItems" + e.getMessage());
        }

        try (Connection conn = connect();
            Statement statement = conn.createStatement()) {

                for (Integer id_pack : packageOfItemeList) {
                    sql = "UPDATE `Packages` SET `Packages`.`count` = `Packages`.`count` - 1 WHERE `Packages`.`id` = " + id_pack;
                    statement.executeUpdate(sql);
                    createZapisInManagementStorage(id_item,id_pack );
                }

            } catch (SQLException err) {
                System.out.println("Error spisaniya package  " + err.getMessage());
            }

            for (Integer id_pack: packageOfItemeList){
                createZapisInManagementStorage(id_item,id_pack);
                changeStatusItem(id_item);
            }

    }

    public void createZapisInManagementStorage (int id_item, int id_package){
        String sql = "INSERT INTO `ManagementStorage` ( `item_id`, `package_id`, `quantity`) VALUES (?, ?, ?);";

        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1,id_item);
            ps.setInt(2, id_package);
            ps.setInt(3, -1);

            ps.executeUpdate();

        } catch (SQLException err) {
            System.out.println("Ошибка createZapisInManagementStorage  " + err.getMessage());
        }
    }

    public void changeStatusItem(int id_item) {

        try (Connection conn = connect()) {
            conn.setAutoCommit(false);

            try (Statement statement = conn.createStatement()) {

                String sql = "UPDATE product_status \n" +
                        "SET count = CASE \n" +
                        "    WHEN status = 'not_pack' THEN GREATEST(count - 1, 0)\n" +
                        "    WHEN status = 'pack' THEN count + 1\n" +
                        "    ELSE count\n" +
                        "END\n" +
                        "WHERE id_item = " + id_item +" \n" +
                        "AND status IN ('not_pack', 'pack');";
                statement.executeUpdate(sql);

                conn.commit();

            } catch (SQLException err) {
                conn.rollback();
                System.out.println("Ошибка changeStatusItem " + err.getMessage());

            } finally {
                conn.setAutoCommit(true);
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}

