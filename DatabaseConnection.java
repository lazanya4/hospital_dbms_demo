import java.sql.Connection;    // Veritabanı ile kodun arasındaki köprü. Kodun sorgu yollamasını ve veritabanından sonuç almasına izin verir.
import java.sql.DriverManager; // Projedeki connector dosyayı bulup, verilen şifre ve adresle MySQL'in kapısını çalan yöneticidir.
import java.sql.SQLException;  // SQL veya bağlantı tarafında bir hata çıkarsa programın çökmemesi için fırlatılan özel hata sınıfıdır.

public class DatabaseConnection {
    
    // XAMPP MySQL için varsayılan bağlantı bilgileri
    private static final String URL = "jdbc:mysql://localhost:3306/hastane_db?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = ""; // XAMPP'ta şifre varsayılan olarak boştur

    // Bağlantıyı (Connection) döndüren metot
    public static Connection getConnection() {
        Connection connection = null;
        try {
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("Harika! Veritabanı bağlantısı başarılı.");
        } catch (SQLException e) {
            System.out.println("Bağlantı hatası: " + e.getMessage());
        }
        return connection;
    }

    /* 
    // Sistemi test amaçlı main metodu
    public static void main(String[] args) {
        getConnection();
    }
    */
}