import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class pin extends JFrame implements ActionListener {
    JComboBox<String> c1;
    JTextField t1;
    JButton b;
    Font f = new Font("Segoe UI", Font.PLAIN, 16);

    pin() {
        setLayout(null);
        setTitle("Pincodes by Abhi");
        setResizable(false);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(315, 100);
        setLocationRelativeTo(null);
        setAlwaysOnTop(true);

        t1 = new JTextField();
        t1.setBounds(0, 0, 270, 30);
        t1.setFont(f);
        add(t1);

        b = new JButton("Go");
        b.setBounds(270, 0, 30, 30);
        b.addActionListener(this);
        add(b);

        c1 = new JComboBox<>();
        c1.setBounds(0, 30, 300, 30);
        c1.setBorder(null);
        c1.addItem("Select from Search Result");
        add(c1);

        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent ke) {
        if (ke.getSource() == b) {
            String query = t1.getText().trim() + "%";
            c1.removeAllItems();

            String sql = "SELECT pin, post, village, district FROM pincode " +
                         "WHERE pin LIKE ? OR post LIKE ? OR district LIKE ?";

            try (Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/pin", "root", "pin");
                 PreparedStatement pstmt = con.prepareStatement(sql)) {

                pstmt.setString(1, query);
                pstmt.setString(2, query);
                pstmt.setString(3, query);

                try (ResultSet rs = pstmt.executeQuery()) {
                    boolean found = false;
                    while (rs.next()) {
                        found = true;
                        String item = rs.getInt("pin") + " - " + rs.getString("post") + ", "
                                    + rs.getString("village") + ", " + rs.getString("district");
                        c1.addItem(item);
                    }
                    if (!found) {
                        c1.addItem("No results found");
                    }
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(pin::new);
    }
}
