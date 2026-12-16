import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class Futska extends JFrame {

    String url = "jdbc:sqlserver://localhost:1433;"
            + "databaseName=FUTSKA;"
            + "encrypt=true;"
            + "trustServerCertificate=true;";

    String user = "sa";
    String password;

    JTable table;
    DefaultTableModel model;

    public Futska(String password) {

        this.password = password;

        setTitle("FUTSKA - Управление на резервации");
        setSize(900, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JMenuBar menuBar = new JMenuBar();
        JMenu menu = new JMenu("Резервации");

        JMenuItem add = new JMenuItem("Добавяне");
        JMenuItem show = new JMenuItem("Показване");
        JMenuItem delete = new JMenuItem("Изтриване");
        JMenuItem edit = new JMenuItem("Редактиране");
        JMenuItem exit = new JMenuItem("Изход");

        menu.add(add);
        menu.add(show);
        menu.add(delete);
        menu.add(edit);
        menu.addSeparator();
        menu.add(exit);

        JMenu info = new JMenu("Информация");
        JMenuItem about = new JMenuItem("За проекта");

        info.add(about);
        menuBar.add(menu);
        menuBar.add(info);

        setJMenuBar(menuBar);

        String[] columns = {
            "ID", "Клиент", "Апартамент",
            "Настаняване", "Напускане", "Цена"
        };

        model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(25);

        JLabel title = new JLabel(
            "FUTSKA - Sunny Beach",
            SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 24));

        add(title, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        add.addActionListener(e -> addReservation());
        show.addActionListener(e -> showReservations());
        delete.addActionListener(e -> deleteReservation());
        edit.addActionListener(e -> editReservation());
        exit.addActionListener(e -> System.exit(0));

        about.addActionListener(e ->
            JOptionPane.showMessageDialog(this,
                "Курсова работа\n"
                + "Основи на програмирането\n"
                + "Антония Маринова\n"
                + "Факултетен номер: 24180338\n"
                + "Тема: Система за управление на резервации"
            )
        );

        showReservations();
    }

    Connection connect() throws SQLException {
        return DriverManager.getConnection(
            url, user, password
        );
    }

    void showReservations() {

        model.setRowCount(0);

        String sql = "SELECT * FROM Reservations ORDER BY ID";

        try (Connection con = connect();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {

                model.addRow(new Object[] {
                    rs.getInt("ID"),
                    rs.getString("GuestName"),
                    rs.getString("Apartment"),
                    rs.getDate("CheckIn"),
                    rs.getDate("CheckOut"),
                    rs.getBigDecimal("Price")
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "Грешка: " + e.getMessage());
        }
    }

    void addReservation() {

        JTextField name = new JTextField();

        JComboBox<String> apartment = new JComboBox<>(
            new String[] {
                "Апартамент 1",
                "Апартамент 2",
                "Студио 1"
            }
        );

        JTextField checkIn = new JTextField();
        JTextField checkOut = new JTextField();
        JTextField price = new JTextField();

        Object[] fields = {
            "Име на клиент:", name,
            "Апартамент:", apartment,
            "Настаняване (YYYY-MM-DD):", checkIn,
            "Напускане (YYYY-MM-DD):", checkOut,
            "Обща цена (EUR):", price
        };

        int result = JOptionPane.showConfirmDialog(
            this, fields, "Нова резервация",
            JOptionPane.OK_CANCEL_OPTION
        );

        if (result == JOptionPane.OK_OPTION) {

            String sql = "INSERT INTO Reservations "
                + "(GuestName, Apartment, CheckIn, CheckOut, Price) "
                + "VALUES (?, ?, ?, ?, ?)";

            try (Connection con = connect();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                Date start = Date.valueOf(checkIn.getText().trim());
                Date end = Date.valueOf(checkOut.getText().trim());

                java.math.BigDecimal amount =
                    new java.math.BigDecimal(price.getText().trim());

                if (name.getText().trim().isEmpty()
                    || !end.after(start)
                    || amount.signum() < 0) {

                    JOptionPane.showMessageDialog(this,
                        "Проверете въведените данни!");
                    return;
                }

                ps.setString(1, name.getText().trim());
                ps.setString(2, apartment.getSelectedItem().toString());
                ps.setDate(3, start);
                ps.setDate(4, end);
                ps.setBigDecimal(5, amount);

                ps.executeUpdate();

                JOptionPane.showMessageDialog(this,
                    "Резервацията е добавена!");

                showReservations();

            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                    "Грешка: " + e.getMessage());
            }
        }
    }

    void deleteReservation() {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                "Изберете резервация от таблицата!");
            return;
        }

        int id = (int) model.getValueAt(row, 0);

        int answer = JOptionPane.showConfirmDialog(
            this,
            "Сигурни ли сте, че искате да изтриете резервацията?",
            "Изтриване",
            JOptionPane.YES_NO_OPTION
        );

        if (answer == JOptionPane.YES_OPTION) {

            String sql = "DELETE FROM Reservations WHERE ID = ?";

            try (Connection con = connect();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, id);
                ps.executeUpdate();

                JOptionPane.showMessageDialog(this,
                    "Резервацията е изтрита!");

                showReservations();

            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this,
                    "Грешка: " + e.getMessage());
            }
        }
    }

    void editReservation() {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                "Изберете резервация от таблицата!");
            return;
        }

        int id = (int) model.getValueAt(row, 0);

        JTextField name = new JTextField(
            model.getValueAt(row, 1).toString()
        );

        JComboBox<String> apartment = new JComboBox<>(
            new String[] {
                "Апартамент 1",
                "Апартамент 2",
                "Студио 1"
            }
        );

        apartment.setSelectedItem(model.getValueAt(row, 2));

        JTextField checkIn = new JTextField(
            model.getValueAt(row, 3).toString()
        );

        JTextField checkOut = new JTextField(
            model.getValueAt(row, 4).toString()
        );

        JTextField price = new JTextField(
            model.getValueAt(row, 5).toString()
        );

        Object[] fields = {
            "Име на клиент:", name,
            "Апартамент:", apartment,
            "Настаняване:", checkIn,
            "Напускане:", checkOut,
            "Обща цена (EUR):", price
        };

        int result = JOptionPane.showConfirmDialog(
            this, fields, "Редактиране",
            JOptionPane.OK_CANCEL_OPTION
        );

        if (result == JOptionPane.OK_OPTION) {

            String sql = "UPDATE Reservations SET "
                + "GuestName = ?, Apartment = ?, "
                + "CheckIn = ?, CheckOut = ?, Price = ? "
                + "WHERE ID = ?";

            try (Connection con = connect();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                Date start = Date.valueOf(checkIn.getText().trim());
                Date end = Date.valueOf(checkOut.getText().trim());

                java.math.BigDecimal amount =
                    new java.math.BigDecimal(price.getText().trim());

                if (name.getText().trim().isEmpty()
                    || !end.after(start)
                    || amount.signum() < 0) {

                    JOptionPane.showMessageDialog(this,
                        "Проверете въведените данни!");
                    return;
                }

                ps.setString(1, name.getText().trim());
                ps.setString(2, apartment.getSelectedItem().toString());
                ps.setDate(3, start);
                ps.setDate(4, end);
                ps.setBigDecimal(5, amount);
                ps.setInt(6, id);

                ps.executeUpdate();

                JOptionPane.showMessageDialog(this,
                    "Резервацията е редактирана!");

                showReservations();

            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                    "Грешка: " + e.getMessage());
            }
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            JPasswordField passwordField = new JPasswordField();

            int result = JOptionPane.showConfirmDialog(
                null,
                passwordField,
                "Парола за SQL Server",
                JOptionPane.OK_CANCEL_OPTION
            );

            if (result == JOptionPane.OK_OPTION) {

                String password =
                    new String(passwordField.getPassword());

                Futska app = new Futska(password);
                app.setVisible(true);
            }
        });
    }
}