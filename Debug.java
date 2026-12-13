import java.sql.*;

public class Debug {

    public static void main(String[] args) {

        try {

            Connection con = DBConnection.getConnection();

            PreparedStatement ps =
                    con.prepareStatement(
                            "SELECT SUM(units_available) FROM blood_stock"
                    );

            ResultSet rs = ps.executeQuery();

            if(rs.next()) {

                System.out.println(
                        "TOTAL STOCK = " + rs.getInt(1)
                );
            }

            con.close();
        }

        catch(Exception e) {
            e.printStackTrace();
        }
    }
}